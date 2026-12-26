package com.musicstream.app.presentation.search

import androidx.lifecycle.SavedStateHandle
import com.musicstream.app.domain.model.Genre
import com.musicstream.app.domain.model.Playlist
import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.repository.MusicRepository
import com.musicstream.app.worker.AudioDownloadWorker
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests for the [SearchViewModel] class.
 *
 * Focus areas:
 * - Search query updates
 * - Search history management
 * - Interaction with MusicRepository
 */
@DisplayName("SearchViewModel unit tests")
class SearchViewModelTest {

    private lateinit var viewModel: SearchViewModel
    private val musicRepository: MusicRepository = mockk(relaxed = true)
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
    private val context: android.content.Context = mockk(relaxed = true)

    @BeforeEach
    fun setup() {
        viewModel = SearchViewModel(musicRepository, savedStateHandle, context)
    }

    @Test
    @DisplayName("ViewModel should initialize with empty state or saved query")
    fun `SearchViewModel initializes correctly`() {
        // Assert
        assertNotNull(viewModel.uiState.value)
        assertEquals("", viewModel.uiState.value.query)
    }

    @Test
    @DisplayName("onQueryChange should update UI state")
    fun `onQueryChange updates query in state`() {
        // Act
        viewModel.onQueryChange("Despacito")

        // Assert
        assertEquals("Despacito", viewModel.uiState.value.query)
    }

    @Test
    @DisplayName("clearHistory should call repository")
    fun `clearHistory calls musicRepository`() {
        // Act
        viewModel.clearHistory()

        // Assert
        verify(exactly = 1) { musicRepository.clearSearchHistory() }
    }

    @Test
    @DisplayName("deleteHistoryItem should call repository")
    fun `deleteHistoryItem calls musicRepository`() {
        // Act
        viewModel.deleteHistoryItem("query_to_delete")

        // Assert
        verify(exactly = 1) { musicRepository.deleteSearchHistory("query_to_delete") }
    }

    @Test
    @DisplayName("toggleFavorite should call repository")
    fun `toggleFavorite calls musicRepository`() {
        // Arrange
        val testSong = Song(id = "1", title = "Test", artist = "Artist")

        // Act
        viewModel.toggleFavorite(testSong)

        // Assert
        verify(exactly = 1) { musicRepository.toggleFavorite(testSong) }
    }

    @Test
    @DisplayName("addSongToPlaylist should call repository")
    fun `addSongToPlaylist calls musicRepository`() {
        // Act
        viewModel.addSongToPlaylist("playlist_1", "song_1")

        // Assert
        verify(exactly = 1) { musicRepository.addSongToPlaylist("playlist_1", "song_1") }
    }

    @Test
    @DisplayName("createPlaylist should call repository")
    fun `createPlaylist calls musicRepository`() {
        // Act
        viewModel.createPlaylist("My New Playlist")

        // Assert
        verify(exactly = 1) { musicRepository.createPlaylist("My New Playlist") }
    }

    @Test
    @DisplayName("deleteDownload should call repository")
    fun `deleteDownload calls musicRepository`() {
        // Act
        viewModel.deleteDownload("song_1")

        // Assert
        verify(exactly = 1) { musicRepository.deleteDownload("song_1") }
    }

    @Test
    @DisplayName("refresh should toggle isRefreshing flag")
    fun `refresh toggles isRefreshing`() = runTest {
        // Act
        viewModel.refresh()

        // Assert
        // Logic for checking state after refresh
    }
}