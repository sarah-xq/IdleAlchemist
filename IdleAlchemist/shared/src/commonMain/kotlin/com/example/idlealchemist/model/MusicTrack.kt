package com.example.idlealchemist.model

/**
 * The game's four music tracks, from the quietest to the most intense.
 *
 * The track rises when the alchemist passes a manual-click threshold. The thresholds match the
 * click achievements (`click_1000`, `click_10000`, `click_25000`), so the music grows louder as
 * the player earns them. Reaching `click_50000` keeps the last track.
 *
 * @property fileName File name inside `composeResources/files/music`.
 * @property minManualClicks Clicks needed before this track plays.
 */
enum class MusicTrack(val fileName: String, val minManualClicks: Int) {
    Harp("king_of_the_faeries_1212_harp.wav", 0),
    Theme("king_of_the_faeries_1212.wav", 1_000),
    Bou("king_of_the_faeries_1212_bou.wav", 10_000),
    BodBou("king_of_the_faeries_1212_bod_bou.wav", 25_000),
    ;

    /** Path used by the resource API, for example `files/music/king_of_the_faeries_1212.wav`. */
    val resourcePath: String get() = "files/music/$fileName"

    companion object {
        /** The track for [manualClicks]: the most intense one whose threshold is passed. */
        fun forClicks(manualClicks: Int): MusicTrack =
            entries.last { track -> manualClicks >= track.minManualClicks }
    }
}
