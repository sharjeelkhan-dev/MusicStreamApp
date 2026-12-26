package com.musicstream.app.domain.model

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue
import java.util.Collections

/**
 * Unit tests for the [Playlist] data model.
 *
 * Focus areas:
 * - Default empty song list
 * - Default coverUrl and gradientIndex
 * - Adding songs to playlist
 */
@DisplayName("Playlist model unit tests")
class PlaylistTest {

    private val playlistWithSongs: Playlist
    private val playlistEmpty: Playlist

    @BeforeEach
    fun setup() {
        playlistWithSongs = Playlist(
            id = "1",
            name = "My Favorites",
            songCount = 10,
            songs = listOf(
                Song(id = "1", title = "Song 1", artist = "Artist 1"),
                Song(id = "2", title = "Song 2", artist = "Artist 2")
            )
        )

        playlistEmpty = Playlist(
            id = "2",
            name = "Empty Playlist"
        )
    }

    @Test
    @DisplayName("Playlist should have default empty songs list")
    fun `Playlist default songs is empty`() {
        // Assert
        assertTrue(playlistEmpty.songs.isEmpty())
    }

    @Test
    @DisplayName("Playlist should have default coverUrl and gradientIndex")
    fun `Playlist default coverUrl and gradientIndex`() {
        // Assert
        assertEquals("", playlistEmpty.coverUrl)
        assertEquals(0, playlistEmpty.gradientIndex)
    }

    @Test
    @DisplayName("Playlist should preserve songCount")
    fun `Playlist preserves songCount`() {
        // Assert
        assertEquals(10, playlistWithSongs.songCount)
    }

    @Test
    @DisplayName("Playlist should allow adding songs")
    fun `Playlist can add songs`() {
        // Act
        val playlistWithAddedSong = playlistEmpty.copy(songs = listOf(Song(id = "1", title = "New Song", artist = "Artist")))

        // Assert
        assertEquals(1, playlistWithAddedSong.songs.size)
        assertTrue(playlistWithAddedSong.songs.first().title.contains("New Song"))
    }

    @Test
    @DisplayName("Playlist copy should preserve all properties")
    fun `Playlist copy preserves all properties`() {
        // Arrange
        val original = Playlist(id = "1", name = "Test", songCount = 5)

        // Act
        val copied = original.copy()

        // Assert
        assertEquals(original.id, copied.id)
        assertEquals(original.name, copied.name)
        assertEquals(original.songCount, copied.songCount)
        assertTrue(copied.songs.isEmpty())
    }
}