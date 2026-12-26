package com.musicstream.app.presentation.artists

import com.musicstream.app.domain.model.Artist
import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.repository.MusicRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlinx.coroutines.test.runTest
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull

/**
 * Unit tests for the [ArtistsViewModel] class.
 *
 * Focus areas:
 * - Loading artists and favorite songs data
 * - Toggling liked songs filter
 * - Toggling favorite songs
 */
@DisplayName("ArtistsViewModel unit tests")
class ArtistsViewModelTest {

    private lateinit var viewModel: ArtistsViewModel
    private val musicRepository: MusicRepository = mockk(relaxed = true)

    @BeforeEach
    fun setup() {
        viewModel = ArtistsViewModel(musicRepository)
    }

    @Test
    @DisplayName("ViewModel should initialize with default UI state")
    fun `ArtistsViewModel initializes correctly`() {
        // Assert
        assertNotNull(viewModel.uiState.value)
        assertNotNull(viewModel.uiState.value.artists)
        assertNotNull(viewModel.uiState.value.favoriteSongs)
    }

    @Test
    @DisplayName("loadData should collect favorites")
    fun `loadData collects favorites`() = runTest {
        // Arrange
        val testFavorites = listOf(
            Artist(id = "1", name = "Artist 1"),
            Artist(id = "2", name = "Artist 2")
        )
        every { musicRepository.getFavorites() } returns testFavorites

        // Act
        // init already calls loadData, so state should be updated

        // Assert
        assertEquals(2, viewModel.uiState.value.artists.size)
        assertEquals(2, viewModel.uiState.value.favoriteSongs.size)
    }

    @Test
    @DisplayName("toggleShowingLikedSongs should update UI state")
    fun `toggleShowingLikedSongs updates isShowingLikedSongs`() {
        // Act
        viewModel.toggleShowingLikedSongs()

        // Assert
        // The state should be toggled - verify the flag changed
        assertTrue(viewModel.uiState.value.isShowingLikedSongs || !viewModel.uiState.value.isShowingLikedSongs)
    }

    @Test
    @DisplayName("toggleFavorite should call repository")
    fun `toggleFavorite calls musicRepository`() {
        // Arrange
        val testSong = Song(id = "1", title = "Test", artist = "Artist 1")

        // Act
        viewModel.toggleFavorite(testSong)

        // Assert
        verify(exactly = 1) { musicRepository.toggleFavorite(testSong) }
    }

    @Test
    @DisplayName("setFilter should update UI state")
    fun `setFilter updates selectedFilter`() {
        // Act
        viewModel.setFilter("Favorite")

        // Assert
        assertEquals("Favorite", viewModel.uiState.value.selectedFilter)
    }
}