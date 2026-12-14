/* Main coding: William Domingue-Fraser / AI-generated code: ~90% */
package com.example.idlealchemist.model

/**
 * How far one alchemist has got: the number of real (non-debug) stages they have cleared.
 *
 * Cleared stages never go back to uncleared in normal play (a retry keeps a stage cleared), so
 * this number only grows. That makes it a safe yardstick for "which save has more progress".
 */
fun ProfileProgress?.clearedStageCount(): Int =
    this?.levels.orEmpty().count { (stage, level) -> stage < FirstDebugStageNumber && level.completed }

/**
 * The alchemist the game opens: the one with the most cleared stages.
 *
 * Older versions let a player create several alchemists. Opening simply the newest one could show
 * an empty alchemist and hide all the player's progress, so the furthest one wins. On a tie the
 * newest wins, which is also the only one on accounts made since alchemists became automatic.
 *
 * @param profiles The account's alchemists, in creation order.
 * @param progress Trail progress keyed by alchemist ID.
 * @return The main alchemist, or null when the account has none yet.
 */
fun mainAlchemistOf(
    profiles: List<AlchemistProfile>,
    progress: Map<String, ProfileProgress>,
): AlchemistProfile? =
    profiles.withIndex()
        .maxWithOrNull(compareBy({ progress[it.value.id].clearedStageCount() }, { it.index }))
        ?.value
