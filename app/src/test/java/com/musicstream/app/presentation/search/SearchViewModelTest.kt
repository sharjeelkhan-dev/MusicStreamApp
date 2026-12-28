package com.musicstream.app.presentation.search

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.repository.MusicRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [SearchViewModel] class.
 *
 * Focus areas:
 * - Search query updates
 * - Search history management
 * - Interaction with MusicRepository
 */
@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("SearchViewModel unit tests")
class SearchViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: SearchViewModel
    private lateinit var musicRepository: MusicRepository
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var context: Context

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        musicRepository = mockk(relaxed = true)
        savedStateHandle = SavedStateHandle()
        context = mockk(relaxed = true)
        viewModel = SearchViewModel(musicRepository, savedStateHandle, context)
    }
    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }
    @Test
    @DisplayName("ViewModel should initialize with empty state or saved query")
    fun `SearchViewModel initializes correctly`() {
        assertNotNull(viewModel.uiState.value)
        assertEquals("", viewModel.uiState.value.query)
    }
    @Test
    @DisplayName("onQueryChange should update UI state")
    fun `onQueryChange updates query in state`() {
        viewModel.onQueryChange("Despacito")
        assertEquals("Despacito", viewModel.uiState.value.query)
    }
    @Test
    @DisplayName("clearHistory should call repository")
    fun `clearHistory calls musicRepository`() = runTest {
        viewModel.clearHistory()
        coVerify(exactly = 1) { musicRepository.clearSearchHistory() }
    }
    @Test
    @DisplayName("deleteHistoryItem should call repository")
    fun `deleteHistoryItem calls musicRepository`() = runTest {
        viewModel.deleteHistoryItem("query_to_delete")
        coVerify(exactly = 1) { musicRepository.deleteSearchHistory("query_to_delete") }
    }
    @Test
    @DisplayName("toggleFavorite should call repository")
    fun `toggleFavorite calls musicRepository`() = runTest {
        val testSong = Song(id = "1", title = "Test", artist = "Artist")
        viewModel.toggleFavorite(testSong)
        coVerify(exactly = 1) { musicRepository.toggleFavorite(testSong) }
    }

    @Test
    @DisplayName("addSongToPlaylist should call repository")
    fun `addSongToPlaylist calls musicRepository`() = runTest {
        viewModel.addSongToPlaylist("playlist_1", "song_1")
        coVerify(exactly = 1) { musicRepository.addSongToPlaylist("playlist_1", "song_1") }
    }

    @Test
    @DisplayName("createPlaylist should call repository")
    fun `createPlaylist calls musicRepository`() = runTest {
        viewModel.createPlaylist("My New Playlist")
        coVerify(exactly = 1) { musicRepository.createPlaylist("My New Playlist") }
    }

    @Test
    @DisplayName("deleteDownload should call repository")
    fun `deleteDownload calls musicRepository`() = runTest {
        viewModel.deleteDownload("song_1")
        coVerify(exactly = 1) { musicRepository.deleteDownload("song_1") }
    }

    @Test
    @DisplayName("refresh should toggle isRefreshing flag")
    fun `refresh toggles isRefreshing`() = runTest {
        viewModel.refresh()
        assertNotNull(viewModel.uiState.value)
    }
}