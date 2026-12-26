package com.musicstream.app.domain.model

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Unit tests for the [Notification] data model and [NotificationType] enum.
 *
 * Focus areas:
 * - Default NotificationType value
 * - All enum constants
 * - Notification field preservation
 */
@DisplayName("Notification model unit tests")
class NotificationTest {

    private val notificationWithType: Notification
    private val notificationGeneral: Notification

    @BeforeEach
    fun setup() {
        notificationWithType = Notification(
            id = "1",
            title = "New Release",
            message = "Your favorite artist released a new album!",
            time = "2024-01-15T10:30:00Z",
            type = NotificationType.NEW_RELEASE
        )

        notificationGeneral = Notification(
            id = "2",
            title = "Update",
            message = "App has been updated to version 2.0",
            time = "2024-01-14T08:00:00Z"
        )
    }

    @Test
    @DisplayName("Notification should default to GENERAL type")
    fun `Notification defaults to GENERAL type`() {
        // Assert
        assertEquals(NotificationType.GENERAL, notificationGeneral.type)
    }

    @Test
    @DisplayName("Notification should preserve NEW_RELEASE type")
    fun `Notification preserves NEW_RELEASE type`() {
        // Assert
        assertEquals(NotificationType.NEW_RELEASE, notificationWithType.type)
    }

    @Test
    @DisplayName("Notification should preserve all fields")
    fun `Notification preserves all fields`() {
        // Assert
        assertEquals("1", notificationWithType.id)
        assertEquals("New Release", notificationWithType.title)
        assertEquals("Your favorite artist released a new album!", notificationWithType.message)
        assertEquals("2024-01-15T10:30:00Z", notificationWithType.time)
    }

    @Test
    @DisplayName("NotificationType should have all constants")
    fun `NotificationType has all constants`() {
        // Assert
        assertTrue(NotificationType.values().contains(NotificationType.NEW_RELEASE))
        assertTrue(NotificationType.values().contains(NotificationType.PLAYLIST_UPDATE))
        assertTrue(NotificationType.values().contains(NotificationType.GENERAL))
        assertTrue(NotificationType.values().contains(NotificationType.PROMOTION))
        assertEquals(4, NotificationType.values().size)
    }
}