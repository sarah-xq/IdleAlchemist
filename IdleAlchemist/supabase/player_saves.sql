-- Idle Alchemist: cloud saves.
-- Run this once in your Supabase project: Dashboard > SQL Editor > New query > paste > Run.
-- It is safe to run again; it only creates what is missing and resets the policies.

-- One row per account. `save` holds the account's alchemists and their trail progress as JSON
-- (the app's SaveGame class).
create table if not exists public.player_saves (
    user_id    uuid primary key references auth.users (id) on delete cascade,
    save       jsonb       not null default '{}'::jsonb,
    updated_at timestamptz not null default now()
);

-- Keep updated_at current on every save.
create or replace function public.touch_player_saves_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

drop trigger if exists player_saves_touch_updated_at on public.player_saves;
create trigger player_saves_touch_updated_at
    before update on public.player_saves
    for each row execute function public.touch_player_saves_updated_at();

-- Row Level Security: a signed-in player can only see and change their own save.
-- Without these rules, anyone with the app's public key could read every save.
alter table public.player_saves enable row level security;

drop policy if exists "Players read their own save"   on public.player_saves;
drop policy if exists "Players create their own save" on public.player_saves;
drop policy if exists "Players update their own save" on public.player_saves;
drop policy if exists "Players delete their own save" on public.player_saves;

create policy "Players read their own save"
    on public.player_saves for select
    to authenticated
    using ((select auth.uid()) = user_id);

create policy "Players create their own save"
    on public.player_saves for insert
    to authenticated
    with check ((select auth.uid()) = user_id);

create policy "Players update their own save"
    on public.player_saves for update
    to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

create policy "Players delete their own save"
    on public.player_saves for delete
    to authenticated
    using ((select auth.uid()) = user_id);
