package com.musicstream.app.presentation.ai

import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.repository.AiRepository
import com.musicstream.app.domain.repository.MusicRepository
import io.mockk.coEvery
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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [AiAssistantViewModel] class.
 *
 * Focus areas:
 * - Sending messages to AI assistant
 * - Playlist generation from mood
 * - Repository interactions
 */
@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("AiAssistantViewModel unit tests")
class AiAssistantViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: AiAssistantViewModel
    private lateinit var aiRepository: AiRepository
    private lateinit var musicRepository: MusicRepository

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        aiRepository = mockk(relaxed = true)
        musicRepository = mockk(relaxed = true)
        viewModel = AiAssistantViewModel(aiRepository, musicRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("ViewModel should initialize with default UI state")
    fun `AiAssistantViewModel initializes correctly`() {
        assertNotNull(viewModel.uiState.value)
        assertNotNull(viewModel.uiState.value.messages)
    }

    @Test
    @DisplayName("sendMessage should add user message and call repository")
    fun `sendMessage adds user message and calls aiRepository`() = runTest {
        val testQuery = "recommend me some songs"

        viewModel.sendMessage(testQuery)

        coVerify(exactly = 1) { aiRepository.getAiAssistantResponse(testQuery) }
        assertTrue(viewModel.uiState.value.messages.any { it.isUser && it.text == testQuery })
    }

    @Test
    @DisplayName("sendMessage should handle blank query")
    fun `sendMessage handles blank query`() = runTest {
        viewModel.sendMessage("")

        assertTrue(viewModel.uiState.value.messages.isEmpty())
    }

    @Test
    @DisplayName("sendMessage with recommend query should generate playlist")
    fun `sendMessage with recommend query triggers playlist generation`() = runTest {
        val testQuery = "recommend songs for studying"
        coEvery { aiRepository.getAiAssistantResponse(testQuery) } returns "Test response"
        coEvery { aiRepository.generatePlaylist(testQuery) } returns listOf(
            Song(id = "1", title = "Song 1", artist = "Artist 1"),
            Song(id = "2", title = "Song 2", artist = "Artist 2")
        )

        viewModel.sendMessage(testQuery)

        coVerify(exactly = 1) { aiRepository.generatePlaylist(testQuery) }
        assertEquals(2, viewModel.uiState.value.recommendedSongs.size)
    }

    @Test
    @DisplayName("generatePlaylistFromMood should call repositories")
    fun `generatePlaylistFromMood calls aiRepository and updates state`() = runTest {
        val moodInput = "happy"
        coEvery { aiRepository.detectMood(moodInput) } returns "happy"
        coEvery { aiRepository.generatePlaylist(any()) } returns listOf(
            Song(id = "1", title = "Happy Song", artist = "Happy Artist")
        )

        viewModel.generatePlaylistFromMood(moodInput)

        coVerify(exactly = 1) { aiRepository.detectMood(moodInput) }
        coVerify(exactly = 1) {
            aiRepository.generatePlaylist(match { it.contains("happy", ignoreCase = true) })
        }
        assertEquals("happy", viewModel.uiState.value.detectedMood)
    }

    @Test
    @DisplayName("generatePlaylistFromMood should handle empty mood")
    fun `generatePlaylistFromMood handles empty mood input`() = runTest {
        viewModel.generatePlaylistFromMood("")

        assertNotNull(viewModel.uiState.value)
    }
}