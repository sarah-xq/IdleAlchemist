package com.example.idlealchemist

import com.example.idlealchemist.model.MusicTrack
import kotlin.test.Test
import kotlin.test.assertEquals

/** Checks that the music moves up one track at each click threshold. */
class MusicTrackTest {

    @Test
    fun startsOnTheQuietestTrack() {
        assertEquals(MusicTrack.Harp, MusicTrack.forClicks(0))
        assertEquals(MusicTrack.Harp, MusicTrack.forClicks(999))
    }

    @Test
    fun eachThresholdRaisesTheTrack() {
        assertEquals(MusicTrack.Theme, MusicTrack.forClicks(1_000))
        assertEquals(MusicTrack.Theme, MusicTrack.forClicks(9_999))
        assertEquals(MusicTrack.Bou, MusicTrack.forClicks(10_000))
        assertEquals(MusicTrack.Bou, MusicTrack.forClicks(24_999))
        assertEquals(MusicTrack.BodBou, MusicTrack.forClicks(25_000))
        assertEquals(MusicTrack.BodBou, MusicTrack.forClicks(50_000))
    }

    @Test
    fun everyTrackReadsFromTheMusicFolder() {
        MusicTrack.entries.forEach { track ->
            assertEquals("files/music/${track.fileName}", track.resourcePath)
        }
    }
}
