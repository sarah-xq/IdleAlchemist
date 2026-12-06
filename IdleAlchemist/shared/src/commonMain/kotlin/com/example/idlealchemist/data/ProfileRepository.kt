package com.example.idlealchemist.data

import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.ProfileDraft
import com.example.idlealchemist.model.alchemistNameProblem
import com.example.idlealchemist.model.validateProfileDraft
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Provides the session's shared alchemist collection.
 *
 * Operations are synchronous and must be called from the UI thread.
 * Implementations may permit repeated aliases; IDs identify profiles.
 */
interface ProfileRepository {
    /** Observable, read-only collection shared by the application screens. */
    val profiles: StateFlow<List<AlchemistProfile>>

    /**
     * Validates, normalizes, and stores a new profile.
     *
     * @param draft Input entered on the registration screen.
     * @return The exact profile added to the shared collection.
     * @throws IllegalArgumentException If a required value is invalid.
     */
    fun createProfile(draft: ProfileDraft): AlchemistProfile

    /**
     * Renames an existing profile, keeping its ID, progress and wardrobe.
     *
     * @param profileId Stable identifier of the profile to rename.
     * @param alias New name, trimmed before use.
     * @return Whether the profile was found and the name was allowed.
     */
    fun renameProfile(profileId: String, alias: String): Boolean

    /**
     * Removes a profile from the shared collection.
     *
     * @param profileId Stable identifier of the profile to remove.
     */
    fun removeProfile(profileId: String)

    /**
     * Replaces the whole collection, e.g. with an account's cloud save after signing in.
     *
     * @param profiles Profiles to publish; IDs must be unique.
     */
    fun replaceAll(profiles: List<AlchemistProfile>)
}

/**
 * Keeps profiles in memory for the current application session.
 *
 * The application provider saves a small snapshot for supported
 * saved-state restoration. This implementation does not write to disk.
 *
 * @param initialProfiles Profiles reconstructed from a saved snapshot.
 */
class SessionProfileRepository(
    initialProfiles: List<AlchemistProfile> = emptyList(),
) : ProfileRepository {

    private val mutableProfiles =
        MutableStateFlow(initialProfiles.toList())

    override val profiles: StateFlow<List<AlchemistProfile>> =
        mutableProfiles.asStateFlow()

    init {
        require(
            initialProfiles.map { profile -> profile.id }.distinct().size ==
                    initialProfiles.size
        ) {
            "Restored profile IDs must be unique."
        }
    }

    /**
     * Adds one validated profile and publishes the updated collection.
     *
     * @param draft Editable registration input.
     * @return The newly stored profile.
     * @throws IllegalArgumentException If the draft is invalid.
     */
    override fun createProfile(draft: ProfileDraft): AlchemistProfile {
        val normalized = draft.normalized()

        require(validateProfileDraft(normalized).isValid) {
            "Complete all required profile fields with valid values."
        }

        val profile = AlchemistProfile(
            id = createUniqueId(),
            alias = normalized.alias,
            elementalAffinity = normalized.elementalAffinity,
            motto = normalized.motto,
            avatarUrl = normalized.avatarUrl,
        )

        mutableProfiles.value = mutableProfiles.value + profile
        return profile
    }

    /**
     * Publishes a collection without the requested profile.
     *
     * An unknown identifier leaves the collection unchanged.
     *
     * @param profileId Identifier selected for removal.
     */
    override fun removeProfile(profileId: String) {
        mutableProfiles.value = mutableProfiles.value.filterNot { profile ->
            profile.id == profileId
        }
    }

    /**
     * Renames one profile in place. Names are validated with [alchemistNameProblem], so a blank
     * or over-long name leaves the collection untouched.
     *
     * @param profileId Identifier of the profile to rename.
     * @param alias New name exactly as typed.
     * @return Whether a profile with that ID was renamed.
     */
    override fun renameProfile(profileId: String, alias: String): Boolean {
        val normalized = alias.trim()
        if (alchemistNameProblem(normalized) != null) return false

        var renamed = false
        mutableProfiles.value = mutableProfiles.value.map { profile ->
            if (profile.id == profileId) {
                renamed = true
                profile.copy(alias = normalized)
            } else {
                profile
            }
        }
        return renamed
    }

    override fun replaceAll(profiles: List<AlchemistProfile>) {
        require(profiles.map { profile -> profile.id }.distinct().size == profiles.size) {
            "Profile IDs must be unique."
        }
        mutableProfiles.value = profiles.toList()
    }

    /**
     * Generates an identifier absent from the current collection.
     *
     * @return A unique identifier within this repository.
     */
    private fun createUniqueId(): String {
        var candidate: String

        do {
            candidate = "alchemist-" +
                    Random.nextLong().toString(16) +
                    "-" +
                    Random.nextLong().toString(16)
        } while (
            mutableProfiles.value.any { profile -> profile.id == candidate }
        )

        return candidate
    }
}