/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.model

/** Shortest and longest usernames allowed (matches the check in `supabase/accounts.sql`). */
const val UsernameMinLength = 3
const val UsernameMaxLength = 20

/**
 * What's wrong with [name] as a username, or null when it's allowed.
 *
 * Usernames are 3-20 letters, digits or underscores, so they look the same everywhere and can't
 * pretend to be someone else with look-alike characters. Uniqueness is checked by the server.
 */
fun usernameProblem(name: String): String? = when {
    name.isBlank() -> "Choose a username."
    name.length < UsernameMinLength -> "At least $UsernameMinLength characters."
    name.length > UsernameMaxLength -> "At most $UsernameMaxLength characters."
    !name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '_' } ->
        "Only letters, numbers and underscores."
    else -> null
}
