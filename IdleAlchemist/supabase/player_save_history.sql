-- Idle Alchemist: history of cloud saves, so an overwritten save can always be brought back.
-- Main coding: William Domingue-Fraser / AI-generated code: ~90%
-- Run this once in your Supabase project, after player_saves.sql:
-- Dashboard > SQL Editor > New query > paste > Run. It is safe to run again.
--
-- The game autosaves every few seconds, so not every change is kept. Before a save is changed,
-- the version it replaces is copied here when:
--   * the change would lower the number of cleared stages (progress going backwards: always kept,
--     and never pruned), or
--   * the account's newest copy is more than an hour old (one copy per hour of play).
-- Up to 48 hourly copies are kept per account. Players can't read or change this table; only you
-- can, from the dashboard (the trigger runs with the table owner's rights).

create table if not exists public.player_save_history (
    id         bigint generated always as identity primary key,
    user_id    uuid        not null references auth.users (id) on delete cascade,
    save       jsonb       not null,
    saved_at   timestamptz not null,
    -- Stages cleared in that copy, so the biggest one is easy to spot.
    stages     integer     not null default 0,
    -- True when the save that replaced this copy had fewer cleared stages.
    lost_progress boolean  not null default false,
    replaced_at timestamptz not null default now()
);

create index if not exists player_save_history_user_idx
    on public.player_save_history (user_id, replaced_at desc);

-- Row Level Security on, with no policies: the app's public key can't reach this table at all.
alter table public.player_save_history enable row level security;

-- Counts the cleared real stages (below 900, the debug stages) across every alchemist in a save.
create or replace function public.save_cleared_stages(save jsonb)
returns integer
language sql
immutable
set search_path = ''
as $$
    select count(*)::integer
    from jsonb_each(coalesce(save -> 'progress', '{}'::jsonb)) as alchemist(id, progress),
         jsonb_each(coalesce(alchemist.progress -> 'levels', '{}'::jsonb)) as level(stage, data)
    where (level.data ->> 'completed')::boolean is true
      and level.stage ~ '^[0-9]+$'
      and level.stage::integer < 900;
$$;

create or replace function public.keep_player_save_history()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    old_stages integer;
    went_backwards boolean;
begin
    if old.save is not distinct from new.save then
        return new;
    end if;

    old_stages := public.save_cleared_stages(old.save);
    went_backwards := public.save_cleared_stages(new.save) < old_stages;

    if went_backwards or not exists (
        select 1 from public.player_save_history
        where user_id = old.user_id
          and replaced_at > now() - interval '1 hour'
    ) then
        insert into public.player_save_history (user_id, save, saved_at, stages, lost_progress)
        values (old.user_id, old.save, old.updated_at, old_stages, went_backwards);

        -- Prune the hourly copies only; copies saved from lost progress stay.
        delete from public.player_save_history
        where user_id = old.user_id
          and not lost_progress
          and id not in (
              select id from public.player_save_history
              where user_id = old.user_id and not lost_progress
              order by replaced_at desc
              limit 48
          );
    end if;
    return new;
end;
$$;

drop trigger if exists player_saves_keep_history on public.player_saves;
create trigger player_saves_keep_history
    before update on public.player_saves
    for each row execute function public.keep_player_save_history();

-- ---------------------------------------------------------------------------------------------
-- Restoring a player's save (run by hand in the SQL Editor; not part of the setup above).
--
-- 1. Find the account and see its current save and saved copies:
--      select id, email from auth.users where email = 'player@example.com';
--      select public.save_cleared_stages(save) as stages, updated_at
--        from public.player_saves where user_id = '<user id>';
--      select id, stages, lost_progress, saved_at, replaced_at
--        from public.player_save_history where user_id = '<user id>'
--        order by replaced_at desc;
--
-- 2. Put the chosen copy back (the player should close the game first):
--      update public.player_saves
--         set save = (select save from public.player_save_history where id = <history id>)
--       where user_id = '<user id>';
-- ---------------------------------------------------------------------------------------------
