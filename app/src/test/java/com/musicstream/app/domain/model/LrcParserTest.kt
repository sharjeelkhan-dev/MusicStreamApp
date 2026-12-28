package com.musicstream.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [LrcParser] object.
 *
 * Focus areas:
 * - [com.musicstream.app.domain.model.LrcParser.cleanTitle] stripping of parentheses and tags
 * - [com.musicstream.app.domain.model.LrcParser.cleanArtist] first artist extraction
 * - [com.musicstream.app.domain.model.LrcParser.parse] timestamp-based lyric parsing
 * - [com.musicstream.app.domain.model.LrcParser.parsePlainToTimed] fallback parsing
 */
@DisplayName("LrcParser unit tests")
class LrcParserTest {

    @BeforeEach
    fun setup() {
        // Nothing needed before each test
    }

    @Test
    @DisplayName("cleanTitle should remove parenthetical tags")
    fun `cleanTitle removes parenthetical tags`() {
        // Act
        val result = LrcParser.cleanTitle("Song Title (from album)")

        // Assert
        assertEquals("Song Title", result)
    }

    @Test
    @DisplayName("cleanTitle should remove official tags")
    fun `cleanTitle removes official tags`() {
        // Act
        val result = LrcParser.cleanTitle("Song Title (official video)")

        // Assert
        assertEquals("Song Title", result)
    }

    @Test
    @DisplayName("cleanTitle should remove feat tags")
    fun `cleanTitle removes feat tags`() {
        // Act
        val result = LrcParser.cleanTitle("Song Title (feat Artist)")

        // Assert
        assertEquals("Song Title", result)
    }

    @Test
    @DisplayName("cleanTitle should remove brackets")
    fun `cleanTitle removes brackets`() {
        // Act
        val result = LrcParser.cleanTitle("[Intro] Song Title")

        // Assert
        assertEquals("Song Title", result)
    }

    @Test
    @DisplayName("cleanTitle should remove quality tags")
    fun `cleanTitle removes quality tags`() {
        // Act
        val result = LrcParser.cleanTitle("Song Title 320kbps")

        // Assert
        assertEquals("Song Title", result)
    }

    @Test
    @DisplayName("cleanArtist should return first artist")
    fun `cleanArtist returns first artist`() {
        // Act
        val result = LrcParser.cleanArtist("Artist A, Artist B, Artist C")

        // Assert
        assertEquals("Artist A", result)
    }

    @Test
    @DisplayName("cleanArtist should handle single artist")
    fun `cleanArtist handles single artist`() {
        // Act
        val result = LrcParser.cleanArtist("Solo Artist")

        // Assert
        assertEquals("Solo Artist", result)
    }

    @Test
    @DisplayName("parse should handle empty LRC content")
    fun `parse handles empty LRC content`() {
        // Act
        val result = LrcParser.parse("")

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    @DisplayName("parse should handle null LRC content")
    fun `parse handles null LRC content`() {
        // Act
        val result = LrcParser.parse(null)

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    @DisplayName("parse should extract timestamped lines")
    fun `parse extracts timestamped lines`() {
        // Act
        val lrc = "[00:10.00]Hello\n[00:20.50]World"
        val result = LrcParser.parse(lrc, 180000L)

        // Assert
        assertEquals(2, result.size)
        assertEquals("Hello", result[0].text)
        assertEquals("World", result[1].text)
        assertEquals(10000L, result[0].timeMs)
        assertEquals(20500L, result[1].timeMs)
    }

    @Test
    @DisplayName("parse should sort lines by timeMs")
    fun `parse sorts lines by timeMs`() {
        // Act
        val lrc = "[00:20.50]World\n[00:10.00]Hello"
        val result = LrcParser.parse(lrc, 180000L)

        // Assert
        assertEquals(2, result.size)
        assertEquals("Hello", result[0].text) // should be first (earlier time)
        assertEquals("World", result[1].text) // should be second (later time)
    }

    @Test
    @DisplayName("parsePlainToTimed should handle empty content")
    fun `parsePlainToTimed handles empty content`() {
        // Act
        val result = LrcParser.parsePlainToTimed("")

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    @DisplayName("parsePlainToTimed should handle null content")
    fun `parsePlainToTimed handles null content`() {
        // Act
        val result = LrcParser.parsePlainToTimed(null)

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    @DisplayName("LyricLine data class should preserve time and text")
    fun `LyricLine preserves time and text`() {
        // Arrange
        val line = LyricLine(timeMs = 15000L, text = "Test line")

        // Assert
        assertEquals(15000L, line.timeMs)
        assertEquals("Test line", line.text)
    }
}