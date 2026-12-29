package com.musicstream.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [Song] data model.
 *
 * Focus areas:
 * - [durationFormatted] formatting logic
 * - Default values for optional fields
 */
@DisplayName("Song model unit tests")
class SongTest {

    // A song with a 180-second duration (3 minutes)
    private lateinit var songWith3Min: Song

    // A song with a 250-second duration (4 minutes 10 seconds)
    private lateinit var songWith4Min10s: Song

    // A song with a 0-second duration
    private lateinit var songWithZeroDuration: Song

    @BeforeEach
    fun setup() {
        songWith3Min = Song(
            id = "1",
            title = "Test Song",
            artist = "Test Artist",
            duration = 180000L // 3 minutes in ms
        )
        songWith4Min10s = Song(
            id = "2",
            title = "Longer Song",
            artist = "Test Artist",
            duration = 250000L // 4 min 10 sec in ms
        )
        songWithZeroDuration = Song(
            id = "3",
            title = "Silent Track",
            artist = "Test Artist",
            duration = 0L
        )
    }
    @Test
    @DisplayName("durationFormatted should return '3:00' for 180 seconds")
    fun `durationFormatted formats 3 minutes correctly`() {
        assertEquals("3:00", songWith3Min.durationFormatted)
    }
    @Test
    @DisplayName("durationFormatted should return '4:10' for 250 seconds")
    fun `durationFormatted formats 4 min 10 sec correctly`() {
        assertEquals("4:10", songWith4Min10s.durationFormatted)
    }
    @Test
    @DisplayName("durationFormatted should return '0:00' for zero duration")
    fun `durationFormatted returns 0_00 for zero duration`() {
        assertEquals("0:00", songWithZeroDuration.durationFormatted)
    }
    @Test
    @DisplayName("Song data class should have correct default values")
    fun `Song has correct default values for optional fields`() {
        assertEquals("", songWith3Min.album)
        assertEquals("", songWith3Min.coverUrl)
        assertEquals("", songWith3Min.streamUrl)
        assertNull(songWith3Min.localPath)
        assertEquals("", songWith3Min.albumId)
        assertNull(songWith3Min.isrc)
        assertEquals("320kbps", songWith3Min.quality)
        assertFalse(songWith3Min.isFavorite)
        assertFalse(songWith3Min.isExplicit)
        assertEquals(0L, songWith3Min.playCount)
        assertEquals(0, songWith3Min.gradientIndex)
        assertEquals(0L, songWith3Min.downloadedAt)
    }
}