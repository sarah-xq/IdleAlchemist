package com.example.idlealchemist

import com.example.idlealchemist.data.SessionProfileRepository
import com.example.idlealchemist.model.ProfileDraft
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Renaming from the trail must change only the name, and never accept a blank one. */
class ProfileRenameTest {

    private fun draft(alias: String = "Rowan") = ProfileDraft(
        alias = alias,
        elementalAffinity = "Aether",
        motto = "Brews before breakfast.",
        avatarUrl = "https://example.com/sigil.png",
    )

    @Test
    fun renameKeepsTheSameAlchemist() {
        val repository = SessionProfileRepository()
        val created = repository.createProfile(draft())

        assertTrue(repository.renameProfile(created.id, "  Mira the Grey  "))

        val renamed = repository.profiles.value.single()
        assertEquals(created.id, renamed.id, "renaming must not create a new alchemist")
        assertEquals("Mira the Grey", renamed.alias, "the name is trimmed")
        assertEquals(created.elementalAffinity, renamed.elementalAffinity)
        assertEquals(created.motto, renamed.motto)
    }

    @Test
    fun renameRejectsNamesTheGameCannotShow() {
        val repository = SessionProfileRepository()
        val created = repository.createProfile(draft())

        assertFalse(repository.renameProfile(created.id, "   "))
        assertFalse(repository.renameProfile(created.id, "x".repeat(21)))
        assertEquals("Rowan", repository.profiles.value.single().alias)
    }

    @Test
    fun renameIgnoresAnUnknownAlchemist() {
        val repository = SessionProfileRepository()
        val created = repository.createProfile(draft())

        assertFalse(repository.renameProfile("alchemist-not-here", "Mira"))
        assertEquals(created.alias, repository.profiles.value.single().alias)
    }
}
