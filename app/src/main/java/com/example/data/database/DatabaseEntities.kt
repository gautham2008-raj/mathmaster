package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val expression: String,
    val result: String,
    val steps: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val expressionOrFormula: String,
    val description: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1, // Single active user configuration
    val name: String = "Math Student",
    val email: String = "student@example.com",
    val passwordHash: String = "password123",
    val profilePic: String = "",
    val isLoggedIn: Boolean = false,
    val theme: String = "system", // "light", "dark", "contrast", "system"
    val isLargeText: Boolean = false,
    val precision: Int = 4,
    val outputFormat: String = "decimal", // "decimal", "fraction", "scientific"
    val autoSave: Boolean = true
)
