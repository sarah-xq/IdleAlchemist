/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

/**
 * The app's single Supabase connection.
 *
 * The URL and anon key come from `local.properties` (see [SupabaseConfig]). When they are blank
 * the game runs offline: no sign-in screen and nothing is saved to the cloud.
 */
internal object Supabase {

    /** Whether a Supabase project has been configured for this build. */
    val isConfigured: Boolean =
        SupabaseConfig.URL.isNotBlank() && SupabaseConfig.ANON_KEY.isNotBlank()

    /** Created on first use, so an offline build never touches the network. */
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SupabaseConfig.URL,
            supabaseKey = SupabaseConfig.ANON_KEY,
        ) {
            // Tolerates fields added by newer versions of the game in older saves, and the reverse.
            defaultSerializer = KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                }
            )
            // Auth remembers the session on the device, so players stay signed in between launches.
            install(Auth)
            install(Postgrest)
        }
    }
}
