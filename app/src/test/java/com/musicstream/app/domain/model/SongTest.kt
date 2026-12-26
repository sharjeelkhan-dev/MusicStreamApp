package com.musicstream.app.domain.model

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Duration

import static org.junit.jupiter.api.Assertions.assertEquals

/**
 * Unit tests for the [Song] data model.
 *
 * Focus areas:
 * - [durationFormatted] formatting logic
 * - Default values for optional fields
 * - Parcelable serialization
 */
@DisplayName("Song model unit tests")
class SongTest {

    // A song with a 180-second duration (3 minutes)
    private val songWith3Min: Song
    // A song with a 250-second duration (4 minutes 10 seconds)
    private val songWith4Min10s: Song
    // A song with a 0-second duration
    private val songWithZeroDuration: Song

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
        // Assert
        assertEquals("3:00", songWith3Min.durationFormatted)
    }

    @Test
    @DisplayName("durationFormatted should return '4:10' for 250 seconds")
    fun `durationFormatted formats 4 min 10 sec correctly`() {
        // Assert
        assertEquals("4:10", songWith4Min10s.durationFormatted)
    }

    @Test
    @DisplayName("durationFormatted should return '0:00' for zero duration")
    fun `durationFormatted returns 0:00 for zero duration`() {
        // Assert
        assertEquals("0:00", songWithZeroDuration.durationFormatted)
    }

    @Test
    @DisplayName("Song data class should have correct default values")
    fun `Song has correct default values for optional fields`() {
        // Assert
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

    @Test
    @DisplayName("Song should be Parcelable and preserve duration")
    fun `Song preserves duration after parcelable roundtrip`() {
        // Arrange
        val original = Song(
            id = "test-id",
            title = "Parcelable Test",
            artist = "Artist",
            duration = 300000L // 5 minutes
        )

        // Act & Assert
        // Using Kotlin's default parcelable mechanism
        val parcel = android.os.Parcel.obtain()
        original.writeToParcel(parcel, 0)
        parcel.setDataPosition(0)
        val recreated = Song.CREATOR.createFromParcel(parcel)

        assertEquals(original.id, recreated.id)
        assertEquals(original.title, recreated.title)
        assertEquals(original.artist, recreated.artist)
        assertEquals(original.duration, recreated.duration)
        assertEquals(original.durationFormatted, recreated.durationFormatted)
    }
}