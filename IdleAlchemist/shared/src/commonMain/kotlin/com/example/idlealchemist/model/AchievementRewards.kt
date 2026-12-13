/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

/** Potion handed out in place of a reward potion the alchemist hasn't unlocked yet. */
private const val LockedRewardStandIn = "mega_tap"

/**
 * Puts the free potions of every owned achievement whose reward hasn't been given yet into the
 * potion bag, and adds the reward to the "achievement unlocked" message.
 *
 * Each reward is given once ([ProfileProgress.rewardsClaimed]), so deleting an achievement and
 * earning it again doesn't pay out twice. A reward potion that isn't sold yet (its upgrade is
 * still locked) becomes a Mega Tap instead, so the bag never holds a potion the shop hides.
 */
fun ProfileProgress.withAchievementRewards(): ProfileProgress {
    val due = Achievements.all.filter { a ->
        a.reward.isNotEmpty() && a.id in achievements.owned && a.id !in rewardsClaimed
    }
    if (due.isEmpty()) return this

    val regions = levels.regionsCleared()
    var bag = potionBag
    for (achievement in due) {
        for ((id, count) in achievement.reward) {
            val potion = id.takeIf { Potions.byId(it)?.isUnlocked(regions) == true } ?: LockedRewardStandIn
            bag = bag + (potion to (bag[potion] ?: 0) + count)
        }
    }

    // Name the reward in the unlock message when it belongs to the achievement just shown.
    val notice = achievements.notice
    val shown = due.firstOrNull { it.title == notice?.title }
    val noticeWithReward = if (notice != null && shown != null) {
        notice.copy(title = "${notice.title} · +${shown.rewardText()}")
    } else {
        notice
    }

    return copy(
        potionBag = bag,
        rewardsClaimed = rewardsClaimed + due.map { it.id },
        achievements = achievements.copy(notice = noticeWithReward),
    )
}
