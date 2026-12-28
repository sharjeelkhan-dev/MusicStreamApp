package com.musicstream.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [Artist] data model.
 *
 * Focus areas:
 * - Default values for optional fields
 * - Data class equality and copy behavior
 */
@DisplayName("Artist model unit tests")
class ArtistTest {

    private lateinit var artistWithDetails: Artist
    private lateinit var artistWithMinimalData: Artist

    @BeforeEach
    fun setup() {
        artistWithDetails = Artist(
            id = "1",
            name = "Test Artist",
            imageUrl = "https://example.com/artist.jpg",
            followerCount = "100000",
            songCount = 50
        )

        artistWithMinimalData = Artist(
            id = "2",
            name = "Minimal Artist"
        )
    }

    @Test
    @DisplayName("Artist should store provided values")
    fun `Artist stores provided values for imageUrl, followerCount, and songCount`() {
        // Assert
        assertEquals("https://example.com/artist.jpg", artistWithDetails.imageUrl)
        assertEquals("100000", artistWithDetails.followerCount)
        assertEquals(50, artistWithDetails.songCount)
    }

    @Test
    @DisplayName("Artist minimal constructor should use defaults")
    fun `Artist minimal data uses defaults`() {
        // Assert
        assertEquals("", artistWithMinimalData.imageUrl)
        assertEquals("0", artistWithMinimalData.followerCount)
        assertEquals(0, artistWithMinimalData.songCount)
    }

    @Test
    @DisplayName("Artist equality should be based on all properties")
    fun `Artist equality compares all fields`() {
        // Arrange
        val artist1 = Artist(id = "1", name = "Artist A")
        val artist2 = Artist(id = "1", name = "Artist A")
        val artist3 = Artist(id = "2", name = "Artist A")

        // Assert
        assertEquals(artist1, artist2)
        assertNotEquals(artist1, artist3)
    }

    @Test
    @DisplayName("Artist copy should preserve all properties")
    fun `Artist copy preserves properties`() {
        // Arrange
        val original = Artist(
            id = "1",
            name = "Original",
            imageUrl = "url",
            followerCount = "100",
            songCount = 5
        )

        // Act
        val copied = original.copy()

        // Assert
        assertEquals(original.id, copied.id)
        assertEquals(original.name, copied.name)
        assertEquals(original.imageUrl, copied.imageUrl)
        assertEquals(original.followerCount, copied.followerCount)
        assertEquals(original.songCount, copied.songCount)
    }
}