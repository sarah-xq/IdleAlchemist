/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.data.TrailProgressRepository
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.Tutorials
import com.example.idlealchemist.model.shouldShow
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** When the guided tours show, and that they show only once. */
class TutorialTest {

    private val stage = TrailStage(number = 1, title = "One", element = "Fire", objective = "", reward = "", goal = StageGoal.Taps(1))

    private fun repo() = TrailProgressRepository(listOf(stage)) { 0L }

    private fun profile(repo: TrailProgressRepository) = repo.progress.value["a"] ?: ProfileProgress()

    @Test
    fun newPlayersSeeEveryTour() {
        assertTrue(ProfileProgress().shouldShow(Tutorials.Trail))
        assertTrue(ProfileProgress().shouldShow(Tutorials.Stage))
    }

    @Test
    fun playersWhoAlreadyClearedAStageAreNotInterrupted() {
        // Saves from before the tours existed have no record of them.
        val veteran = ProfileProgress(levels = mapOf(1 to LevelProgress(completed = true)))

        assertFalse(veteran.shouldShow(Tutorials.Trail))
        assertFalse(veteran.shouldShow(Tutorials.Stage))
    }

    @Test
    fun aFinishedTourIsNotShownAgain() {
        val repo = repo()

        repo.markTutorialSeen("a", Tutorials.Trail.id)

        assertFalse(profile(repo).shouldShow(Tutorials.Trail))
        assertTrue(profile(repo).shouldShow(Tutorials.Stage), "the other tour is still to come")
    }

    @Test
    fun showTutorialReplaysEveryTourEvenForVeterans() {
        val repo = repo()
        repo.tap("a", 1) // clears the stage, so this alchemist counts as a veteran

        repo.replayTutorials("a")

        assertTrue(profile(repo).shouldShow(Tutorials.Trail))
        assertTrue(profile(repo).shouldShow(Tutorials.Stage))
    }

    @Test
    fun everyTourHasSteps() {
        Tutorials.all.forEach { assertTrue(it.steps.isNotEmpty(), "${it.id} has no steps") }
    }
}
