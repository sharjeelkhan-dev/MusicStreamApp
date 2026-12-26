package com.musicstream.app.presentation.ai

import com.musicstream.app.domain.model.ChatMessage
import com.musicstream.app.domain.model.Song
import com.musicstream.app.domain.repository.AiRepository
import com.musicstream.app.domain.repository.MusicRepository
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

/**
 * Unit tests for the [AiAssistantViewModel] class.
 *
 * Focus areas:
 * - Sending messages to AI assistant
 * - Playlist generation from mood
 * - Repository interactions
 */
@DisplayName("AiAssistantViewModel unit tests")
class AiAssistantViewModelTest {

    private lateinit var viewModel: AiAssistantViewModel
    private val aiRepository: AiRepository = mockk(relaxed = true)
    private val musicRepository: MusicRepository = mockk(relaxed = true)

    @BeforeEach
    fun setup() {
        viewModel = AiAssistantViewModel(aiRepository, musicRepository)
    }

    @Test
    @DisplayName("ViewModel should initialize with default UI state")
    fun `AiAssistantViewModel initializes correctly`() {
        // Assert
        assertNotNull(viewModel.uiState.value)
        assertNotNull(viewModel.uiState.value.messages)
    }

    @Test
    @DisplayName("sendMessage should add user message and call repository")
    fun `sendMessage adds user message and calls aiRepository`() = runTest {
        // Arrange
        val testQuery = "recommend me some songs"

        // Act
        viewModel.sendMessage(testQuery)

        // Assert
        verify(exactly = 1) { aiRepository.getAiAssistantResponse(testQuery) }
        // User message should be added
        assertTrue(viewModel.uiState.value.messages.any { it.isUser && it.text == testQuery })
    }

    @Test
    @DisplayName("sendMessage should handle blank query")
    fun `sendMessage handles blank query`() {
        // Act
        viewModel.sendMessage("")

        // Assert
        // Should not crash or add messages
        assertTrue(viewModel.uiState.value.messages.isEmpty() || viewModel.uiState.value.messages.size == 0)
    }

    @Test
    @DisplayName("sendMessage with recommend query should generate playlist")
    fun `sendMessage with recommend query triggers playlist generation`() = runTest {
        // Arrange
        val testQuery = "recommend songs for studying"
        every { aiRepository.getAiAssistantResponse(testQuery) } returns "Test response"
        every { aiRepository.generatePlaylist(testQuery) } return listOf(
            Song(id = "1", title = "Song 1", artist = "Artist 1"),
            Song(id = "2", title = "Song 2", artist = "Artist 2")
        )

        // Act
        viewModel.sendMessage(testQuery)

        // Assert
        verify(exactly = 1) { aiRepository.generatePlaylist(testQuery) }
        // recommendedSongs should be populated
        assertEquals(2, viewModel.uiState.value.recommendedSongs.size)
    }

    @Test
    @DisplayName("generatePlaylistFromMood should call repositories")
    fun `generatePlaylistFromMood calls aiRepository and updates state`() = runTest {
        // Arrange
        val moodInput = "happy"
        every { aiRepository.detectMood(moodInput) } returns "happy"
        every { aiRepository.generatePlaylist("Songs for happy mood based on happy input") } return listOf(
            Song(id = "1", title = "Happy Song", artist = "Happy Artist")
        )

        // Act
        viewModel.generatePlaylistFromMood(moodInput)

        // Assert
        verify(exactly = 1) { aiRepository.detectMood(moodInput) }
        verify(exactly = 1) { aiRepository.generatePlaylist("Songs for happy mood based on happy input") }
        // detectedMood should be updated
        assertEquals("happy", viewModel.uiState.value.detectedMood)
    }

    @Test
    @DisplayName("generatePlaylistFromMood should handle empty mood")
    fun `generatePlaylistFromMood handles empty mood input`() = runTest {
        // Act
        viewModel.generatePlaylistFromMood("")

        // Assert
        // Should not crash
    }
}