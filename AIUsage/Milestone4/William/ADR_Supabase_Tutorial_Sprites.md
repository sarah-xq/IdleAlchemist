# ADR Log: AI Session (Supabase, Tutorial Wizard, New Sprites)

**Author:** William Domingue-Fraser
**AI used:** Claude (Claude Code)
**Dates:** 2026-11-27 to 2026-12-14
**Full transcript:** [AI_Prompts_Supabase_Tutorial_Sprites.pdf](AI_Prompts_Supabase_Tutorial_Sprites.pdf)

This log records the decisions made from the prompts in the transcript, and who wrote the code for each one. Related prompts are grouped into one record. Supabase and the global leaderboard are AI level-ups, which count separately from the 50% AI limit.

| ADR | Prompt(s) (short) | Outcome | Code written by |
|-----|-------------------|---------|-----------------|
| 01 | Add Supabase so people have accounts and saved data; where do the files and keys go | Accepted, implemented | Claude, in the project |
| 02 | Are passwords encrypted; show/hide password; confirm password | Accepted, implemented | Claude, in the project |
| 03 | Confirming my email fails; remove confirm email | Done in the Supabase dashboard | No code |
| 04 | Why is the sign-in broken | Diagnosed (lost Wi-Fi); fix declined | No code |
| 05 | Global leaderboard in Achievements; the SQL for it | Accepted, implemented | Claude, in the project |
| 06 | Logging out of one account resets the other to 0 | Bug fixed | Claude, in the project |
| 07 | Unique usernames and private stats; the SQL for it | Accepted, implemented | Claude, in the project |
| 08 | Why is this CI check skipped | Diagnosed and fixed | Claude, in the project |
| 09 | Phone restart loses progress but stays logged in | Bug fixed | Claude, in the project |
| 10 | How is the server hosted 24/7; do I use Ktor | Explained | No code |
| 11 | Can there be SQL injection | Reviewed, no change needed | No code |
| 12 | Stop players from editing their sparks | Proposed (options only) | No code |
| 13 | Data resets after an update; even my account was wiped | Accepted, implemented | Claude, in the project |
| 14 | Add the tutorial wizard | Accepted, implemented | Claude, in the project |
| 15 | Nav bar icons as PNGs or SVGs that match the theme | Accepted, implemented | Claude, in the project |
| 16 | New sprites for the new upgrades and the bundle crown | Accepted, implemented | Claude, in the project |
| 17 | A different sprite for every potion | Accepted, implemented | Claude, in the project |

---

## ADR-01: Supabase accounts and cloud saves

**Prompts:** "I want to implement supabase so I can save data, that means we need proper accounts so that people can log back in and save their data", followed by "where do I add the supabase files", "where do I add it" and "where"

**Context**
- Progress only lived in memory, so it was lost when the app closed, and players had no way to come back to their alchemists on another device.
- The game runs on Android, desktop and web, so the solution had to work in shared Kotlin code on all three.

**Decision**
- Use **Supabase** (hosted Postgres plus Auth) through the `supabase-kt` library, with email and password accounts.
- One account holds all of its alchemists. The whole save (alchemists plus trail progress) is stored as JSON in a `player_saves` table, one row per account.
- **Row Level Security** (`supabase/player_saves.sql`) lets a player read and write only their own row.
- The Supabase URL and public key go in `local.properties`, which is gitignored, so keys never reach GitHub. The build generates a `SupabaseConfig` object from them. With blank keys the game runs offline.
- A sign-in screen (`AccountScreen.kt`) comes before the game. A gate loads the save after sign-in, then autosaves at most every 5 seconds, plus a final save on sign-out.
- The SQL runs in the Supabase SQL Editor, not in the app. The URL must not include `/rest/v1/`.

**Consequences**
- Players stay signed in between launches, and their progress follows their account to any device.
- New files: `Supabase.kt`, `AccountRepository.kt`, `CloudSaveRepository.kt`, `AccountScreen.kt`, the cloud gates and `player_saves.sql`, plus 5 save tests. All 24 desktop and 43 web tests passed.
- Each teammate needs their own copy of the keys in `local.properties`.

**AI involvement:** Claude wrote and tested this code in the project, and walked me through the Supabase dashboard setup. I created the Supabase project and added the keys to `local.properties` myself.

---

## ADR-02: Password safety, show/hide and confirm password

**Prompts:** "are passwords encrypted?", "for creation of password, have a view option where the user can see what they wrote", "create account should have a confirm password to ensure they type the correct thing"

**Context:** Players type passwords on small phone keyboards, where typos are easy, and I needed to know whether passwords were stored safely.

**Decision**
- Passwords are never stored by the app. They go to Supabase over HTTPS, and Supabase keeps only a one-way **bcrypt hash**. The `player_saves` table holds no passwords.
- A **Show / Hide** button sits in the password field, on both Sign in and Create account. It resets to hidden when switching screens.
- **Create account** gets a **Confirm password** box with a live "Passwords don't match" check. Sign-up is blocked until both match. The check is in a small function, `accountFormError`.
- Neither the password nor the show/hide setting is written to the device.

**Consequences**
- 6 new tests in `AccountFormTest.kt`. All 30 desktop and 49 web tests passed.
- The sign-in session token is stored on the device to keep players signed in. Anyone with full access to an unlocked phone could use it, but not learn the password. Sign out invalidates it.

**AI involvement:** Claude explained how Supabase stores passwords, then wrote and tested the form changes in the project.

---

## ADR-03: Turn off email confirmation for testing

**Prompts:** "i tried confirming my email and this is what I get", "remove confirm email for now"

**Context:** The confirmation link failed with "Email link is invalid or has expired" and then landed on a broken `localhost:3000` page.

**Decision**
- Turn off **Confirm email** in the Supabase dashboard (Authentication → Sign In / Providers → Email). No code changes were needed, because the app already handles both cases.
- Confirm my existing account by hand with one SQL `update`, or delete it and sign up again.

**Consequences**
- New accounts sign in straight away while testing.
- Before real release, Confirm email should be turned back on, with the **Site URL** set to a real page.

**AI involvement:** Claude explained the error and gave the dashboard steps and SQL. No code was written.

---

## ADR-04: Sign-in error with no internet

**Prompts:** "why is the sign in broken", then "nvm it was the wifi" and "Leave it"

**Context:** The sign-in screen showed an error. It turned out the Wi-Fi was down.

**Decision:** No change. Claude noticed that on desktop a lost connection showed the generic "Something went wrong" instead of the "Can't reach the server" message, and offered to fix it. I chose to leave it.

**Consequences:** The offline message on desktop is still the generic one.

**AI involvement:** Diagnosis only. No code was written.

---

## ADR-05: Global leaderboard

**Prompts:** "In achievements I want a separate part that is a global leaderboard to showcase accounts, I want furthest level accomplished, most sparks in a level etc", followed by "give me the sql command to create the table" and "done"

**Context:** Players had no way to compare their progress with others.

**Decision**
- Achievements gets two tabs: **Achievements** and **Leaderboard**.
- A `leaderboard` table holds one row per account. Its categories are furthest stage, most sparks in a stage, Essence earned and total taps.
- The top 50 are shown, with gold, silver and bronze for #1–#3, the player's own row highlighted, and a "Your best" card so players see their own number even outside the top 50.
- The row updates on every cloud autosave and on sign-in. Debug-map stages don't count.
- Everyone can read the leaderboard, but each account can only write its own row. The table rejects impossible values, such as negative numbers or names over 40 characters.

**Consequences**
- New files: `Leaderboard.kt`, `LeaderboardRepository.kt`, the leaderboard UI and `supabase/leaderboard.sql`. All 68 desktop and 87 web tests passed.
- The SQL had to be run once in the Supabase SQL Editor.

**AI involvement:** Claude wrote and tested this code and the SQL in the project. I ran the SQL in Supabase.

---

## ADR-06: Signing out could overwrite the save

**Prompt:** "when I log out of the other account it resets to 0 when Im in a different account"

**Context:** On sign-out, the game cleared progress on screen before sign-out had finished. Autosave was still running, so it sometimes saved that empty state over the account being left.

**Decision:** Change the order of sign-out: pause autosave, make one final save of the real progress, sign out, and only then clear the screen. If sign-out fails, nothing is cleared.

**Consequences**
- Switching accounts no longer wipes the account being left.
- Saves already overwritten by the bug could not be recovered, because the free Supabase plan has no point-in-time restore.

**AI involvement:** Claude found the cause and wrote the fix in the project.

---

## ADR-07: Unique usernames and private stats

**Prompts:** "be careful to make sure that usernames can't be duplicated, check to see if it's available, also have accounts with the option to keep their stats private and not be on a global leaderboard", followed by "sql commands plz"

**Context:** The leaderboard showed alchemist names, which anyone could pick, so two players could appear with the same name.

**Decision**
- Each account picks a **unique username** on a "Choose a username" screen after sign-in. Availability is checked while typing, ignoring case.
- Usernames are 3–20 letters, numbers or underscores. This also blocks look-alike letters.
- The database enforces uniqueness with a unique index, and a database function answers only "available or not", so the app can't list everyone's usernames.
- The server fills in the leaderboard name from the account, so nobody can post under someone else's name.
- A **"Show me on the global leaderboard"** switch, on the username screen and in the Leaderboard tab, lets players hide their row from others.

**Consequences**
- New `supabase/accounts.sql`, run after `leaderboard.sql`. All 72 desktop and 91 web tests passed.
- Existing accounts are asked for a username the next time they sign in.

**AI involvement:** Claude wrote and tested this code and the SQL in the project. I ran the SQL in Supabase.

---

## ADR-08: CI tests skipped because the build failed

**Prompt:** "why is this check skipped"

**Context:** On GitHub, the `unit_tests` job was skipped because the `build` job failed at the web `kotlinWasmStoreYarnLock` check.

**Decision:** Remove the stale entry from `kotlin-js-store/wasm/yarn.lock`. It passed locally only because the old package was still cached.

**Consequences:** `build` passes after the change is pushed, so `unit_tests` runs again. Two deprecation warnings in the workflow were noted but not changed.

**AI involvement:** Claude found the cause and fixed the lock file.

---

## ADR-09: Progress lost after a phone restart

**Prompt:** "I found a bug that when a cell phone shuts off and then turned on it loses its progress and starts at creating an alchemist but stays logged in"

**Context:** After a restart, the saved session had expired and the phone had no internet yet. The game loaded the save without a valid session, Supabase's security rules hid the row, and the game treated the account as brand new. Autosave could then overwrite the real save.

**Decision**
- When the session can't be renewed, show a **Reconnecting** screen ("Your progress is safe in the cloud") with Try again and Sign out.
- Loading and saving refuse to run without a live session for that account.
- If the connection drops mid-game, play continues, and saves wait and retry.

**Consequences:** A restart no longer shows an empty account. Accounts overwritten before the fix could not be recovered.

**AI involvement:** Claude found the cause and wrote the fix in the project.

---

## ADR-10: Hosting (Supabase instead of our own server)

**Prompts:** "how is the server hosted 24/7", "do I use ktor to host"

**Decision**
- No server of our own. Supabase hosts the database, accounts and data API around the clock. The server-side rules live in our SQL files.
- Ktor stays only as the HTTP **client** that `supabase-kt` uses. A Ktor server would only be needed for custom server logic, such as checking scores, and Supabase Edge Functions would be simpler for that.

**Consequences**
- Free Supabase projects pause after about a week with no activity and must be restored from the dashboard.
- The web version would need a static host, such as GitHub Pages, to be public.

**AI involvement:** Explanation only. No code was written.

---

## ADR-11: SQL injection review

**Prompt:** "does the app do direct read/writes can there be sql injection"

**Decision:** No change needed. The app never writes SQL. Every call goes through Supabase's data API as parameterized queries, the only column name sent comes from a fixed list in the code, and the SQL functions never build queries from text.

**Consequences:** The real weakness is cheating, not injection: a player could send fake numbers for their own account outside the app. That led to ADR-12.

**AI involvement:** Claude reviewed every database call in the app. No code was written.

---

## ADR-12: Anti-cheat options

**Prompt:** "how do we make it so players cant modify their sparks or etc to make it fair for everyone"

**Decision (proposed, not implemented)**
- Recommended: server-side checks in Supabase (rate limits between saves, consistency between stages and Essence, and leaderboard numbers worked out from the save itself).
- Also possible: automatically flag and hide suspicious accounts.
- Rejected: running the whole game on the server, which was far too much work for the deadline.

**Consequences:** Nothing changed yet. The game still trusts the numbers the app sends, within the limits of the security rules.

**AI involvement:** Options only. No code was written.

---

## ADR-13: Protecting saves after updates

**Prompts:** "some people are having their data reset after getting an update, why is that and how do we prevent it", "Yes, add them", "even for me when I logged into my account everything was wiped"

**Context**
- Testers reported progress resets after updating to 0.3.0, and my own account looked wiped after signing in.
- Likely causes: since early December the game opened the **last** alchemist on an account, so an empty newer alchemist could hide the real progress; testers who had to reinstall and signed up again got a new, empty account; an older copy of the game could save over a newer save.

**Decision**
- Open the alchemist with the **most cleared stages** (`MainAlchemist.kt`), matching how the leaderboard picks an account's best alchemist.
- Before each autosave, re-read the cloud save and refuse to overwrite it if a newer version of the game made it, or if it has more cleared stages (`SaveSafety.kt`). Each save now records the build number (`AppVersion.CODE`).
- Keep a copy of the save on the device (`LocalSaveBackup.kt`). If it has more cleared stages than the cloud, it is loaded and uploaded again.
- The sign-up screen warns: "Played before? Sign in with the same email instead."
- `supabase/player_save_history.sql` keeps one copy of each save per hour of play, plus every copy where progress went down, so overwritten saves can be restored from the dashboard.

**Consequences**
- 9 new tests in `SaveSafetyTest.kt`. All 325 tests passed.
- Testers still on 0.3.0 don't get the protection until they update. Saves overwritten before the SQL is run can't be recovered.
- The history SQL still has to be run in Supabase.

**AI involvement:** Claude investigated the cause, wrote the code, tests and SQL in the project, and explained the signing steps for release builds.

---

## ADR-14: Tutorial wizard

**Prompts:** "lets add the tutorial wizard" (paused in favour of other fixes), then "lets do tutorial wizard"

**Context:** New testers didn't know where to tap first or what the shop, achievements and wardrobe tabs were for.

**Decision**
- A **spotlight tour**: the screen dims except one highlighted part, and a wizard card explains it, with Skip, Next and a step counter ("TOUR · 2 / 6").
- **Trail tour** (6 steps) the first time on the map: welcome, the map header, Achievements, Shop, Wardrobe, and "tap the first stage".
- **Stage tour** (4 steps) the first time in a stage: the goal card, sparks, the cauldron, and the upgrades.
- Each tour shows once per alchemist, saved with the alchemist's progress so it carries across devices. Players who had already cleared a stage aren't interrupted.
- **"Show tutorial"** in the ⋮ menu replays both tours.
- Code is split one composable per file: `Tutorial.kt` (the steps and rules), `TutorialOverlay.kt`, `TutorialCard.kt` and `TutorialTargets.kt`.

**Consequences**
- The tutorial is about 2% of the game's code (about 350 lines including the hooks in other screens), plus `TutorialTest.kt`.
- All 126 desktop and 141 web tests passed.

**AI involvement:** Claude wrote and tested this code in the project and checked the steps at phone size.

---

## ADR-15: Pixel-art nav bar icons

**Prompt:** "can we make icons in the nav bar into pngs or svgs that match the theme"

**Decision**
- Draw each nav icon as 16×16 **pixel art** in the game's palette, matching the cauldron and upgrade icons: Create, Trail, Achievements, Shop, Grimoire and the ⋮ menu.
- Store them as **vector drawables** (`nav_*.xml`), so they stay sharp at any size and are tiny.
- Show them in full colour, faded to 35% when a tab is disabled.

**Consequences**
- Found and fixed a web bug: an XML comment before `<vector>` made the icons draw as blank space on web.
- The generator script stayed outside the repo, so changing a pixel means regenerating the icon.
- Some of these tabs (Create, Grimoire) were later removed from the game.

**AI involvement:** Claude drew the icons with a generator script and wired them into the bar.

---

## ADR-16: Sprites for the new upgrades and the bundle crown

**Prompts:** "make these only seeable after they get unlocked / make new sprites for these instead of just the potion sprite / make all the upgrades scalable…", and "whats been the issue with the crown, why is it taking so long to make"

**Context:** The new upgrades and the bundle reused the generic potion sprite, so they all looked the same in the shop.

**Decision**
- New 16×16 pixel-art sprites in the same style: a purple crystal (Essence Infusion), an alembic still (Master Alembics), and a crown with $ signs (Royal Bundle). New upgrades stay hidden until they unlock, and upgrade limits rise with each region boss.
- The crown hat drawn in the wardrobe was made with larger $ signs.

**Consequences**
- The crown wasn't slow to make. The delay came from the screenshot step, which waited forever for the endlessly animated wardrobe screen to stop moving. It was switched to capturing a single frame.
- All 135 desktop and 150 web tests passed.

**AI involvement:** Claude drew the sprites with a generator script and added them to the project. The crown was added to the wardrobe files, which my teammate Sarah wrote, so she needs to know about the change.

---

## ADR-17: A different sprite for every potion

**Prompt:** "make all potions be added to an inventory than instantly actived / make all these potions have different sprites / make the upgrades that are not unlocked also have the potions associated with them NOT be shown…"

**Decision**
- Every potion gets its own sprite: Double Tap (a tall cyan vial), Haste (a green potion with wings), Mega Tap (a big magenta flask with a star), Alembic Overdrive (a red potion with a lightning bolt) and Philosopher's Brew (a gold potion with a red stone).
- The same sprites are used in the new potion bag, where bought potions wait until the player drinks them.

**Consequences**
- Potions are easy to tell apart in the shop and the bag.
- All 137 desktop and 152 web tests passed.

**AI involvement:** Claude drew the sprites with a generator script and added them to the project.
