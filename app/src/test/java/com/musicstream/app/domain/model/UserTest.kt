package com.musicstream.app.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for the [User] data model.
 *
 * Focus areas:
 * - Default values for premium status and counts
 * - Equality behavior
 */
@DisplayName("User model unit tests")
class UserTest {

    private lateinit var userWithFullData: User
    private lateinit var userMinimal: User

    @BeforeEach
    fun setup() {
        userWithFullData = User(
            id = "1",
            name = "Test User",
            email = "test@example.com",
            isPremium = false
        )
        userMinimal = User(
            id = "2",
            name = "Minimal User",
            email = "minimal@example.com"
        )
    }

    @Test
    @DisplayName("User should have default premium status")
    fun `User default isPremium is true`() {
        // Assert
        assertTrue(userMinimal.isPremium)
        assertFalse(userWithFullData.isPremium)
    }

    @Test
    @DisplayName("User should have default counts")
    fun `User default counts`() {
        // Assert
        assertEquals(247, userMinimal.songCount)
        assertEquals(12, userMinimal.playlistCount)
        assertEquals(89, userMinimal.followingCount)
        assertEquals(142, userMinimal.followersCount)
    }

    @Test
    @DisplayName("User email should be preserved")
    fun `User email is preserved`() {
        // Assert
        assertEquals("test@example.com", userWithFullData.email)
    }

    @Test
    @DisplayName("User equality should be based on all properties")
    fun `User equality compares all fields`() {
        // Arrange
        val user1 = User(id = "1", name = "User A", email = "a@test.com")
        val user2 = User(id = "1", name = "User A", email = "a@test.com")
        val user3 = User(id = "2", name = "User A", email = "a@test.com")

        // Assert
        assertEquals(user1, user2)
        assertNotEquals(user1, user3)
    }

    @Test
    @DisplayName("User copy should preserve all properties")
    fun `User copy preserves all properties`() {
        // Arrange
        val original = User(id = "1", name = "Original", email = "orig@test.com", isPremium = false)

        // Act
        val copied = original.copy()

        // Assert
        assertEquals(original.id, copied.id)
        assertEquals(original.name, copied.name)
        assertEquals(original.email, copied.email)
        assertEquals(original.isPremium, copied.isPremium)
        assertEquals(original.songCount, copied.songCount)
        assertEquals(original.playlistCount, copied.playlistCount)
        assertEquals(original.followingCount, copied.followingCount)
        assertEquals(original.followersCount, copied.followersCount)
    }
}