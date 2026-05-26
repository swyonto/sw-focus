package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val priority: Int = 1, // 0 = Low, 1 = Medium, 2 = High
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startTime: Long,
    val endTime: Long,
    val durationMinutes: Int,
    val isCompleted: Boolean = true,
    val category: String = "Study"
)

@Entity(tableName = "streak_state")
data class StreakState(
    @PrimaryKey val id: Int = 1,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastActiveDate: String = "" // "YYYY-MM-DD"
)

@Entity(tableName = "timer_settings")
data class TimerSettings(
    @PrimaryKey val id: Int = 1,
    val focusDuration: Int = 25,
    val shortBreakDuration: Int = 5,
    val longBreakDuration: Int = 15,
    val selectedTheme: String = "Vibrant Palette", // "Vibrant Palette", "Dark Focus", "Ocean Blue", "AMOLED Black", "Forest Green", "Sunset Orange"
    val soundMuted: Boolean = false,
    val vibrateEnabled: Boolean = true,
    val focusGoalMinutes: Int = 100,
    val hasOnboardingCompleted: Boolean = false
)
