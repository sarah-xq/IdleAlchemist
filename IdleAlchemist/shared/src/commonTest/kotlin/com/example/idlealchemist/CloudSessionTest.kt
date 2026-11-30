/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist

import com.example.idlealchemist.cloud.CloudSessionNotReadyException
import com.example.idlealchemist.cloud.friendlySaveMessage
import kotlin.test.Test
import kotlin.test.assertTrue

/** Loading a save without a live session must fail loudly, never look like an empty save. */
class CloudSessionTest {

    @Test
    fun notReadySessionExplainsItIsReconnecting() {
        val message = friendlySaveMessage(CloudSessionNotReadyException())

        assertTrue("reconnecting" in message.lowercase(), message)
    }
}
