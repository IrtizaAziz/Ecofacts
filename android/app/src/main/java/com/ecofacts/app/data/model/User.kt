package com.ecofacts.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * User entity representing a player in the Eco-Facts app.
 * Stores XP, level, streak, and points for gamification.
 * @author Irtiza Aziz
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val profilePictureUri: String = "",
    val level: Int = 1,
    val xp: Int = 0,
    val maxXp: Int = 1000,
    val streak: Int = 0,
    val lostStreak: Int = 0, // Tracks the streak value before it was broken (for rescue)
    val points: Int = 5000,
    val lastLoginDate: String = "",
    val lastQuizDate: String? = null,
    val createdAt: String = "",
    val history: List<Transaction> = emptyList()
)
