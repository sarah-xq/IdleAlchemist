-- Idle Alchemist: unique usernames and leaderboard privacy.
-- Run AFTER leaderboard.sql: Dashboard > SQL Editor > New query > paste > Run.
-- It is safe to run again; it only creates what is missing and resets functions and policies.

-- One row per account: its public username and whether it appears on the global leaderboard.
create table if not exists public.accounts (
    user_id             uuid primary key references auth.users (id) on delete cascade,
    username            text        not null check (username ~ '^[A-Za-z0-9_]{3,20}$'),
    leaderboard_visible boolean     not null default true,
    created_at          timestamptz not null default now()
);

-- Usernames are unique ignoring case, so "Will" and "will" can't both exist.
create unique index if not exists accounts_username_unique on public.accounts (lower(username));

alter table public.accounts enable row level security;

drop policy if exists "Players read their own account"   on public.accounts;
drop policy if exists "Players create their own account" on public.accounts;
drop policy if exists "Players update their own account" on public.accounts;

create policy "Players read their own account"
    on public.accounts for select
    to authenticated
    using ((select auth.uid()) = user_id);

create policy "Players create their own account"
    on public.accounts for insert
    to authenticated
    with check ((select auth.uid()) = user_id);

create policy "Players update their own account"
    on public.accounts for update
    to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

-- Lets the app check a name is free without being able to list everyone's usernames.
-- The player's own current name counts as available to them.
create or replace function public.is_username_available(candidate text)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select not exists (
        select 1 from public.accounts
        where lower(username) = lower(candidate)
          and user_id is distinct from auth.uid()
    );
$$;

revoke all on function public.is_username_available(text) from public;
grant execute on function public.is_username_available(text) to anon, authenticated;

-- Leaderboard rows now take their name and visibility from the account, on the server,
-- so nobody can show up under someone else's name or appear after choosing to stay private.
alter table public.leaderboard add column if not exists visible boolean not null default false;

create or replace function public.leaderboard_use_account()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
    acct public.accounts%rowtype;
begin
    select * into acct from public.accounts where user_id = new.user_id;
    if not found then
        raise exception 'Choose a username before joining the leaderboard';
    end if;
    new.display_name = acct.username;
    new.visible = acct.leaderboard_visible;
    return new;
end;
$$;

drop trigger if exists leaderboard_use_account on public.leaderboard;
create trigger leaderboard_use_account
    before insert or update on public.leaderboard
    for each row execute function public.leaderboard_use_account();

-- Renaming or going private updates the leaderboard row straight away.
create or replace function public.accounts_sync_leaderboard()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    update public.leaderboard
       set display_name = new.username,
           visible = new.leaderboard_visible
     where user_id = new.user_id;
    return new;
end;
$$;

drop trigger if exists accounts_sync_leaderboard on public.accounts;
create trigger accounts_sync_leaderboard
    after insert or update on public.accounts
    for each row execute function public.accounts_sync_leaderboard();

-- Everyone sees public rows; players always see their own row, even when private.
drop policy if exists "Anyone reads the leaderboard" on public.leaderboard;
create policy "Anyone reads the leaderboard"
    on public.leaderboard for select
    to anon, authenticated
    using (visible or (select auth.uid()) = user_id);

-- Rows written before usernames existed stay hidden until their owner picks a username.
update public.leaderboard l
   set display_name = a.username, visible = a.leaderboard_visible
  from public.accounts a
 where a.user_id = l.user_id;
