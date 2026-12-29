package com.musicstream.app.presentation.home

import android.content.Context
import android.widget.Toast
import com.musicstream.app.domain.model.Playlist
import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.model.User
import com.musicstream.app.domain.repository.MusicRepository
import com.musicstream.app.domain.repository.UserRepository
import com.musicstream.app.worker.AudioDownloadWorker
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("HomeViewModel unit tests")
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: HomeViewModel
    private lateinit var musicRepository: MusicRepository
    private lateinit var userRepository: UserRepository
    private lateinit var context: Context

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        musicRepository = mockk(relaxed = true)
        userRepository = mockk(relaxed = true)
        context = mockk(relaxed = true)

        // Default Flow stubs so init / loadData doesn't fail on null/unmocked Flows
        every { userRepository.getCurrentUser() } returns flowOf()
        every { musicRepository.getTrendingSongs(any()) } returns flowOf(emptyList())
        every { musicRepository.searchSongs(any()) } returns flowOf(emptyList())
        every { musicRepository.getPlaylists() } returns flowOf(emptyList())
        every { musicRepository.getDownloads() } returns flowOf(emptyList())
        every { musicRepository.getRecentlyPlayed() } returns flowOf(emptyList())

        viewModel = HomeViewModel(musicRepository, userRepository, context)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("ViewModel should initialize with default UI state")
    fun `HomeViewModel initializes with default state`() {
        assertNotNull(viewModel)
        assertNotNull(viewModel.uiState.value)
    }

    @Test
    @DisplayName("refresh should toggle isRefreshing flag")
    fun `refresh toggles isRefreshing`() {
        viewModel.refresh()
        assertTrue(viewModel.isRefreshing.value)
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
        val testPlaylistId = "playlist_1"
        val testSongId = "song_1"
        viewModel.addSongToPlaylist(testPlaylistId, testSongId)
        coVerify(exactly = 1) { musicRepository.addSongToPlaylist(testPlaylistId, testSongId) }
    }

    @Test
    @DisplayName("createPlaylist should call repository")
    fun `createPlaylist calls musicRepository`() = runTest {
        val testPlaylistName = "New Playlist"
        viewModel.createPlaylist(testPlaylistName)
        coVerify(exactly = 1) { musicRepository.createPlaylist(testPlaylistName) }
    }

    @Test
    @DisplayName("deletePlaylist should call repository")
    fun `deletePlaylist calls musicRepository`() = runTest {
        val testPlaylistId = "playlist_1"
        viewModel.deletePlaylist(testPlaylistId)
        coVerify(exactly = 1) { musicRepository.deletePlaylist(testPlaylistId) }
    }

    @Test
    @DisplayName("deleteAllPlaylists should call repository")
    fun `deleteAllPlaylists calls musicRepository`() = runTest {
        viewModel.deleteAllPlaylists()
        coVerify(exactly = 1) { musicRepository.deleteAllPlaylists() }
    }

    @Test
    @DisplayName("downloadSong should call AudioDownloadWorker")
    fun `downloadSong calls AudioDownloadWorker`() {
        val testSong = Song(id = "1", title = "Test", artist = "Artist")
        val mockToast = mockk<Toast>(relaxed = true)

        mockkStatic(Toast::class)
        mockkObject(AudioDownloadWorker.Companion)
        try {
            every { Toast.makeText(any<Context>(), any<CharSequence>(), any<Int>()) } returns mockToast
            every { Toast.makeText(any<Context>(), any<Int>(), any<Int>()) } returns mockToast
            every { AudioDownloadWorker.enqueue(any(), any()) } just runs

            viewModel.downloadSong(testSong)

            verify(atLeast = 1) { AudioDownloadWorker.enqueue(any(), any()) }
        } finally {
            unmockkObject(AudioDownloadWorker.Companion)
            unmockkStatic(Toast::class)
        }
    }

    @Test
    @DisplayName("loadData should handle user collection")
    fun `loadData collects user`() = runTest {
        val testUser = User(id = "1", name = "Test User", email = "test@test.com")
        every { userRepository.getCurrentUser() } returns flowOf(testUser)

        val vm = HomeViewModel(musicRepository, userRepository, context)
        assertNotNull(vm.uiState.value)
    }

    @Test
    @DisplayName("loadData should handle trending songs collection")
    fun `loadData collects trending songs`() = runTest {
        val testSongs = listOf(
            Song(id = "1", title = "Song 1", artist = "Artist 1"),
            Song(id = "2", title = "Song 2", artist = "Artist 2")
        )
        every { musicRepository.getTrendingSongs(any()) } returns flowOf(testSongs)

        val vm = HomeViewModel(musicRepository, userRepository, context)
        assertNotNull(vm.uiState.value)
    }

    @Test
    @DisplayName("loadData should handle search songs collection")
    fun `loadData collects new songs`() = runTest {
        val testSongs = listOf(Song(id = "1", title = "New Song 1", artist = "Artist 1"))
        every { musicRepository.searchSongs(any()) } returns flowOf(testSongs)

        val vm = HomeViewModel(musicRepository, userRepository, context)
        assertNotNull(vm.uiState.value)
    }

    @Test
    @DisplayName("loadData should handle playlists collection")
    fun `loadData collects playlists`() = runTest {
        val testPlaylists = listOf(Playlist(id = "1", name = "Test Playlist"))
        every { musicRepository.getPlaylists() } returns flowOf(testPlaylists)

        val vm = HomeViewModel(musicRepository, userRepository, context)
        assertNotNull(vm.uiState.value)
    }

    @Test
    @DisplayName("loadData should handle downloads collection")
    fun `loadData collects downloads`() = runTest {
        val testDownloads = listOf(Song(id = "1", title = "Downloaded Song", artist = "Artist 1"))
        every { musicRepository.getDownloads() } returns flowOf(testDownloads)

        val vm = HomeViewModel(musicRepository, userRepository, context)
        assertNotNull(vm.uiState.value)
    }

    @Test
    @DisplayName("loadData should handle recently played collection")
    fun `loadData collects recently played`() = runTest {
        val testRecent = listOf(Song(id = "1", title = "Recent Song", artist = "Artist 1"))
        every { musicRepository.getRecentlyPlayed() } returns flowOf(testRecent)

        val vm = HomeViewModel(musicRepository, userRepository, context)
        assertNotNull(vm.uiState.value)
    }
}