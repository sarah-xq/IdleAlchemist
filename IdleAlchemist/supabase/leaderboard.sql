-- Idle Alchemist: global leaderboard.
-- Run this once in your Supabase project: Dashboard > SQL Editor > New query > paste > Run.
-- It is safe to run again; it only creates what is missing and resets the policies.

-- One public row per account with its showcase numbers. The game updates it on every cloud save.
-- Only these numbers and the furthest alchemist's alias are public; saves stay private.
create table if not exists public.leaderboard (
    user_id           uuid primary key references auth.users (id) on delete cascade,
    display_name      text        not null check (char_length(display_name) between 1 and 40),
    furthest_stage    integer     not null default 0 check (furthest_stage between 0 and 10000),
    best_stage_sparks bigint      not null default 0 check (best_stage_sparks >= 0),
    stages_completed  integer     not null default 0 check (stages_completed between 0 and 10000),
    essence_earned    bigint      not null default 0 check (essence_earned >= 0),
    total_taps        bigint      not null default 0 check (total_taps >= 0),
    updated_at        timestamptz not null default now()
);

-- Fast "top 50" for every category the game can sort by.
create index if not exists leaderboard_furthest_stage_idx    on public.leaderboard (furthest_stage desc);
create index if not exists leaderboard_best_stage_sparks_idx on public.leaderboard (best_stage_sparks desc);
create index if not exists leaderboard_stages_completed_idx  on public.leaderboard (stages_completed desc);
create index if not exists leaderboard_essence_earned_idx    on public.leaderboard (essence_earned desc);
create index if not exists leaderboard_total_taps_idx        on public.leaderboard (total_taps desc);

-- Keep updated_at current on every change.
create or replace function public.touch_leaderboard_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

drop trigger if exists leaderboard_touch_updated_at on public.leaderboard;
create trigger leaderboard_touch_updated_at
    before update on public.leaderboard
    for each row execute function public.touch_leaderboard_updated_at();

-- Row Level Security: anyone may read the leaderboard; a signed-in player may only write their own row.
alter table public.leaderboard enable row level security;

drop policy if exists "Anyone reads the leaderboard"       on public.leaderboard;
drop policy if exists "Players create their own entry"     on public.leaderboard;
drop policy if exists "Players update their own entry"     on public.leaderboard;
drop policy if exists "Players delete their own entry"     on public.leaderboard;

create policy "Anyone reads the leaderboard"
    on public.leaderboard for select
    to anon, authenticated
    using (true);

create policy "Players create their own entry"
    on public.leaderboard for insert
    to authenticated
    with check ((select auth.uid()) = user_id);

create policy "Players update their own entry"
    on public.leaderboard for update
    to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

create policy "Players delete their own entry"
    on public.leaderboard for delete
    to authenticated
    using ((select auth.uid()) = user_id);
