package com.musicstream.app.presentation.artists

import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.repository.MusicRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [ArtistsViewModel] class.
 *
 * Focus areas:
 * - Loading artists and favorite songs data
 * - Toggling liked songs filter
 * - Toggling favorite songs
 */
@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("ArtistsViewModel unit tests")
class ArtistsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: ArtistsViewModel
    private lateinit var musicRepository: MusicRepository

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        musicRepository = mockk(relaxed = true)
        every { musicRepository.getFavorites() } returns flowOf(emptyList())
        viewModel = ArtistsViewModel(musicRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("ViewModel should initialize with default UI state")
    fun `ArtistsViewModel initializes correctly`() {
        assertNotNull(viewModel.uiState.value)
        assertNotNull(viewModel.uiState.value.artists)
        assertNotNull(viewModel.uiState.value.favoriteSongs)
    }
    @Test
    @DisplayName("loadData should collect favorites")
    fun `loadData collects favorites`() = runTest {
        val testFavorites = listOf(
            Song(id = "1", title = "Song 1", artist = "Artist 1"),
            Song(id = "2", title = "Song 2", artist = "Artist 2")
        )
        every { musicRepository.getFavorites() } returns flowOf(testFavorites)

        val vmWithFavorites = ArtistsViewModel(musicRepository)

        assertEquals(2, vmWithFavorites.uiState.value.favoriteSongs.size)
    }
    @Test
    @DisplayName("toggleShowingLikedSongs should update UI state")
    fun `toggleShowingLikedSongs updates isShowingLikedSongs`() {
        val initial = viewModel.uiState.value.isShowingLikedSongs

        viewModel.toggleShowingLikedSongs()

        assertTrue(viewModel.uiState.value.isShowingLikedSongs == !initial)
    }

    @Test
    @DisplayName("toggleFavorite should call repository")
    fun `toggleFavorite calls musicRepository`() = runTest {
        val testSong = Song(id = "1", title = "Test", artist = "Artist 1")

        viewModel.toggleFavorite(testSong)

        coVerify(exactly = 1) { musicRepository.toggleFavorite(testSong) }
    }

    @Test
    @DisplayName("setFilter should update UI state")
    fun `setFilter updates selectedFilter`() {
        viewModel.setFilter("Favorite")

        assertEquals("Favorite", viewModel.uiState.value.selectedFilter)
    }
}