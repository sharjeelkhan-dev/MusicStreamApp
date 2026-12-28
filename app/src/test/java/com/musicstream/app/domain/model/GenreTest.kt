package com.musicstream.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [Genre] data model.
 *
 * Focus areas:
 * - Default gradientKey derivation from name
 * - Required string property
 */
@DisplayName("Genre model unit tests")
class GenreTest {

    private lateinit var genreWithFullData: Genre
    private lateinit var genreWithMinimalData: Genre

    @BeforeEach
    fun setup() {
        genreWithFullData = Genre(
            id = "1",
            name = "Rock",
            string = "rock"
        )

        genreWithMinimalData = Genre(
            id = "2",
            name = "Jazz",
            string = "jazz"
        )

    }

    @Test
    @DisplayName("Genre should derive gradientKey from name lowercase")
    fun `Genre gradientKey defaults to name lowercase`() {
        // Assert
        assertEquals("rock", genreWithFullData.gradientKey)
    }

    @Test
    @DisplayName("Genre minimal data should derive gradientKey")
    fun `Genre minimal data derives gradientKey`() {
        // Assert
        assertEquals("jazz", genreWithMinimalData.gradientKey)
    }

    @Test
    @DisplayName("Genre required string property should be preserved")
    fun `Genre string property is preserved`() {
        // Assert
        assertEquals("rock", genreWithFullData.string)
        assertEquals("jazz", genreWithMinimalData.string)
    }
}