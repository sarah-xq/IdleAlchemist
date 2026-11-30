/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist

import com.example.idlealchemist.model.usernameProblem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Username format rules (uniqueness is enforced by the server). */
class UsernameTest {

    @Test
    fun lettersNumbersAndUnderscoresAreAllowed() {
        assertNull(usernameProblem("Will_2007"))
        assertNull(usernameProblem("abc"))
        assertNull(usernameProblem("a".repeat(20)))
    }

    @Test
    fun blankNamesAreRejected() {
        assertEquals("Choose a username.", usernameProblem("   "))
    }

    @Test
    fun tooShortOrTooLongIsRejected() {
        assertEquals("At least 3 characters.", usernameProblem("ab"))
        assertEquals("At most 20 characters.", usernameProblem("a".repeat(21)))
    }

    @Test
    fun spacesSymbolsAndLookAlikeLettersAreRejected() {
        assertNotNull(usernameProblem("The Will"))
        assertNotNull(usernameProblem("will!"))
        assertNotNull(usernameProblem("wіll")) // Cyrillic "і" posing as "i"
    }
}
