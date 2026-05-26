package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusRepository(private val focusDao: FocusDao) {
    val allTasks: Flow<List<Task>> = focusDao.getAllTasks()
    val allSessions: Flow<List<FocusSession>> = focusDao.getAllSessions()
    val totalFocusMinutes: Flow<Int> = focusDao.getTotalFocusMinutes().map { it ?: 0 }
    val streakState: Flow<StreakState?> = focusDao.getStreakState()
    val timerSettings: Flow<TimerSettings?> = focusDao.getTimerSettings()

    suspend fun insertTask(task: Task) = focusDao.insertTask(task)
    suspend fun updateTask(task: Task) = focusDao.updateTask(task)
    suspend fun deleteTask(task: Task) = focusDao.deleteTask(task)

    suspend fun insertSession(session: FocusSession) = focusDao.insertSession(session)
    suspend fun insertStreakState(streakState: StreakState) = focusDao.insertStreakState(streakState)
    suspend fun insertTimerSettings(settings: TimerSettings) = focusDao.insertTimerSettings(settings)
}
