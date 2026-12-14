# Idle Alchemist

An alchemy-themed clicker game with levels, for Android, desktop and the web. It's built with Kotlin Multiplatform and Compose Multiplatform, and uses Supabase for accounts, cloud saves and the global leaderboard.

## Goal (What am I?)

Idle Alchemist mixes an incremental clicker game with level-based progression. You play an apprentice alchemist climbing the **Crucible Trail**: 150 stages on one continuous path through five regions (Pinewoods, Frostpine Heights, Emberdeep Caverns, Skyreach Spires and the Astral Sanctum).

Each stage is its own small clicker game with a goal to meet. Some stages add a twist, such as a tap limit, a time limit, no apprentices, no potions, or a combo to keep going. Bosses guard every tenth stage, and a big boss ends each region.

Inside a stage you tap the cauldron to brew sparks, then spend them on upgrades: stronger taps, apprentices who brew for you, and extra hands. Clearing stages earns **Essence**, which buys permanent upgrades for every stage and clothing for your wizard. Potions give short boosts, and achievements reward milestones, some with free potions.

## Goal (What for?)

This is a boredom killer and a dopamine inducer: a small, fun distraction from the real world, in short sessions with a clear goal every time.
It's aimed at people who enjoy steadily completing goals with minimal effort. Accounts keep progress safe on any device, and the global leaderboard adds some friendly competition.

## Features

- **150 stages, 5 regions** on one scrolling trail, with a banner naming each region as you reach it.
- **Accounts and cloud saves:** sign in with email and password on any platform, and pick up where you left off.
- **Global leaderboard** with unique usernames and an option to keep your stats private.
- **Tutorial wizard:** a spotlight tour the first time on the trail and in a stage.
- **Essence upgrades** whose limits rise each time you beat a region boss.
- **Potion bag and shop:** buy potions and drink them when you want, plus a one-time starter bundle (payments are simulated).
- **Wizard wardrobe:** dress your wizard in hats, robes, staffs and relics.
- **Achievements:** 51 in total, some giving free potions.
- **Background music** that grows more intense as you tap, with a volume slider.

## Quick-start

How to install and launch the application:

- Clone the repository from GitHub and open the `IdleAlchemist` folder in Android Studio.
- **Optional: connect Supabase.** In `IdleAlchemist/local.properties` (not committed), fill in `supabase.url` and `supabase.anonKey` from your Supabase project. Then run the scripts in `IdleAlchemist/supabase/` in its SQL Editor, in this order: `player_saves.sql`, `leaderboard.sql`, `accounts.sql`, `player_save_history.sql`. With the keys left blank, the game runs offline without accounts.
- **Android:** sync Gradle and run the `androidApp` configuration on an emulator or device (minimum SDK 24, target SDK 37).
- **Desktop:** `./gradlew :desktopApp:run`
- **Web:** `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
- **Tests:** `./gradlew :shared:jvmTest` (desktop) and `./gradlew :shared:wasmJsBrowserTest` (web).

## Screen mockups

Mockups of every main screen in the current build (0.3.1-alpha), drawn from the game's own code at phone size. The Create Alchemist page and the Grimoire from earlier builds have been removed: every account now gets one alchemist automatically, and the Wizard Wardrobe replaces the Grimoire.

| Sign in / create account | Crucible Trail | Tutorial wizard |
|:---:|:---:|:---:|
| <img src="Assets/mockups/01-sign-in.png" width="240" alt="Create account screen with email, password and confirm password"> | <img src="Assets/mockups/02-trail.png" width="240" alt="Continuous trail entering the Emberdeep Caverns region"> | <img src="Assets/mockups/03-tutorial.png" width="240" alt="Tutorial wizard spotlight on the trail"> |
| Email and password accounts with Supabase cloud saves. New players are warned to sign in if they've played before. | One continuous trail of 150 stages across 5 regions. A banner names each region, and region colours blend into each other. | A spotlight tour the first time on the trail and in a stage. It can be replayed from the ⋮ menu. |

| Stage (clicker) | Stage complete | Shop: potions |
|:---:|:---:|:---:|
| <img src="Assets/mockups/04-stage.png" width="240" alt="Stage screen with goals, sparks, the cauldron and upgrades"> | <img src="Assets/mockups/05-stage-complete.png" width="240" alt="Stage complete pop-up with the New in the shop notice"> | <img src="Assets/mockups/06-shop-potions.png" width="240" alt="Shop with the Royal Alchemist Bundle, potion bag and potions"> |
| Each stage is its own clicker game: tap the cauldron, buy upgrades and meet the goals. The goal card folds away. | Shows the Essence reward and announces anything new in the shop. | The one-time Royal Alchemist Bundle, the potion bag (drink potions when you want), and a sprite for every potion. |

| Shop: Essence upgrades | Achievements | Global leaderboard |
|:---:|:---:|:---:|
| <img src="Assets/mockups/07-shop-essence.png" width="240" alt="Essence upgrades with level caps"> | <img src="Assets/mockups/08-achievements.png" width="240" alt="Achievements list with search, filters and rewards"> | <img src="Assets/mockups/09-leaderboard.png" width="240" alt="Leaderboard rows with the player's own row highlighted"> |
| Permanent upgrades for every stage. Their level caps rise each time a region boss is beaten. | 51 achievements with search and filters. Some give free potions. | Unique usernames and an option to keep your stats private. (The names in this mockup are made up.) |

| Wizard wardrobe | Menu and music | Academy Codex | Contact us |
|:---:|:---:|:---:|:---:|
| <img src="Assets/mockups/10-wardrobe.png" width="200" alt="Wizard wardrobe with the Crown of Fortune"> | <img src="Assets/mockups/11-menu-music.png" width="200" alt="Overflow menu with the music volume slider"> | <img src="Assets/mockups/12-codex.png" width="200" alt="Academy Codex guide"> | <img src="Assets/mockups/13-contact.png" width="200" alt="Contact form"> |
| Spend Essence on hats, robes, staffs and relics, and preview them on your wizard. | Information, Contact, Show tutorial, the music volume slider, and Sign out. | How to play, brewing theory, and credits. | Send feedback, with an optional screenshot link. |

## Team members

- William D Fraser
- Sarah Soucy

Music by Ian Clement.
