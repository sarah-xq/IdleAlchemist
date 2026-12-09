/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

/** A part of the screen a tutorial step can point at. */
enum class TutorialTarget {
    TrailHeader,
    NavAchievements,
    NavShop,
    NavWardrobe,
    StageGoals,
    SparksCounter,
    Cauldron,
    Upgrades,
}

/**
 * One card of a guided tour.
 *
 * @property title Short heading.
 * @property text What to know about this part of the screen.
 * @property target The part of the screen it spotlights, or null for a centred card.
 */
data class TutorialStep(val title: String, val text: String, val target: TutorialTarget? = null)

/**
 * A guided tour shown the first time a player reaches a screen.
 *
 * @property id Saved once the tour is finished or skipped, so it shows only once.
 * @property steps The cards, in order.
 */
data class Tutorial(val id: String, val steps: List<TutorialStep>)

/** Every guided tour in the game. */
object Tutorials {
    val Trail = Tutorial(
        id = "trail",
        steps = listOf(
            TutorialStep(
                "Welcome, alchemist!",
                "This is the Crucible Trail. Each glowing node is a stage: clear one to unlock the next and earn Essence.",
            ),
            TutorialStep(
                "Your Essence and maps",
                "Essence from cleared stages shows here, along with the map picker. Tap a stage on the map to read its goals and start it.",
                TutorialTarget.TrailHeader,
            ),
            TutorialStep(
                "Achievements",
                "Track your achievements here, and see how you rank on the global leaderboard.",
                TutorialTarget.NavAchievements,
            ),
            TutorialStep(
                "The shop",
                "Spend Essence on permanent upgrades that help in every stage, or pick up potions for a boost.",
                TutorialTarget.NavShop,
            ),
            TutorialStep(
                "The wardrobe",
                "Dress your wizard in hats, robes, staffs and relics bought with Essence.",
                TutorialTarget.NavWardrobe,
            ),
            TutorialStep(
                "Ready to brew?",
                "Tap the first stage to begin. You can replay this tour any time from the ••• menu.",
            ),
        ),
    )

    val Stage = Tutorial(
        id = "stage",
        steps = listOf(
            TutorialStep(
                "Your goals",
                "Finish every goal to clear the stage. Tap this card to fold it away or open it again.",
                TutorialTarget.StageGoals,
            ),
            TutorialStep(
                "Sparks",
                "Sparks are this stage's own currency. They start from zero in every stage.",
                TutorialTarget.SparksCounter,
            ),
            TutorialStep(
                "Brew!",
                "Tap the cauldron to brew sparks. Time limits only start on your first tap, so read the goals first.",
                TutorialTarget.Cauldron,
            ),
            TutorialStep(
                "Upgrades",
                "Spend sparks on upgrades to brew faster. Some stages require certain upgrades, and later stages unlock new ones.",
                TutorialTarget.Upgrades,
            ),
        ),
    )

    val all: List<Tutorial> = listOf(Trail, Stage)
}

/**
 * The tours this alchemist has finished or skipped. Old saves and brand-new alchemists have no
 * record yet: anyone who has already cleared a stage knows the game, so they count as having seen
 * every tour, while a new player sees them all.
 */
fun ProfileProgress.seenTutorials(): Set<String> =
    tutorialsSeen ?: if (levels.values.any { it.completed }) Tutorials.all.map { it.id }.toSet() else emptySet()

/** Whether [tutorial] should be shown to this alchemist. */
fun ProfileProgress.shouldShow(tutorial: Tutorial): Boolean = tutorial.id !in seenTutorials()
