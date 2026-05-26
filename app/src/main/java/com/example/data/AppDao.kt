package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {
    // Tasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, priority DESC, createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // Focus Sessions
    @Query("SELECT * FROM focus_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<FocusSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSession)

    @Query("SELECT SUM(durationMinutes) FROM focus_sessions WHERE isCompleted = 1")
    fun getTotalFocusMinutes(): Flow<Int?>

    // Streak State
    @Query("SELECT * FROM streak_state WHERE id = 1 LIMIT 1")
    fun getStreakState(): Flow<StreakState?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreakState(streakState: StreakState)

    // Timer Settings
    @Query("SELECT * FROM timer_settings WHERE id = 1 LIMIT 1")
    fun getTimerSettings(): Flow<TimerSettings?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimerSettings(settings: TimerSettings)
}
