/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist

import com.example.idlealchemist.cloud.accountFormError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Checks the sign-in / create-account form rules before anything is sent to Supabase. */
class AccountFormTest {

    @Test
    fun matchingPasswordsCanCreateAnAccount() {
        assertNull(accountFormError("player@example.com", "Cauldron42", "Cauldron42", creatingAccount = true))
    }

    @Test
    fun mismatchedPasswordsAreRejectedWhenCreatingAnAccount() {
        assertEquals(
            "Passwords don't match. Type the same password in both boxes.",
            accountFormError("player@example.com", "Cauldron42", "Cauldron24", creatingAccount = true),
        )
    }

    @Test
    fun emptyConfirmationIsRejectedWhenCreatingAnAccount() {
        assertEquals(
            "Passwords don't match. Type the same password in both boxes.",
            accountFormError("player@example.com", "Cauldron42", "", creatingAccount = true),
        )
    }

    @Test
    fun signingInDoesNotNeedAConfirmation() {
        assertNull(accountFormError("player@example.com", "Cauldron42", "", creatingAccount = false))
    }

    @Test
    fun shortPasswordIsRejected() {
        assertEquals(
            "Use a password with at least 6 characters.",
            accountFormError("player@example.com", "abc", "abc", creatingAccount = true),
        )
    }

    @Test
    fun invalidEmailIsRejected() {
        assertEquals(
            "Enter a valid email address.",
            accountFormError("player-at-example", "Cauldron42", "Cauldron42", creatingAccount = true),
        )
    }
}
