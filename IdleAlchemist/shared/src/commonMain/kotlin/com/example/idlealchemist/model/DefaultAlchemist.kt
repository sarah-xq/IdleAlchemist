/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

/**
 * Avatar address for the automatic alchemist. The `.invalid` domain never resolves, so the
 * avatar always shows the alchemist's initial instead of a picture.
 */
private const val InitialOnlyAvatarUrl = "https://avatar.invalid/initial.png"

/**
 * The alchemist every account plays as. There is no creation screen: the game makes this one
 * automatically, the first time an account has no alchemist.
 *
 * @param alias Name shown for the alchemist, normally the account's unique username.
 */
fun defaultAlchemistDraft(alias: String): ProfileDraft = ProfileDraft(
    alias = alias,
    elementalAffinity = "Aether",
    motto = "Every master alchemist began with a single brew.",
    avatarUrl = InitialOnlyAvatarUrl,
)
