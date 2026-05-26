package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class TimerMode {
    FOCUS, SHORT_BREAK, LONG_BREAK
}

enum class TimerState {
    IDLE, RUNNING, PAUSED
}

class FocusViewModel(private val repository: FocusRepository) : ViewModel() {

    // Timer Settings
    private val _settings = MutableStateFlow(TimerSettings())
    val settings = _settings.asStateFlow()

    // Streak State
    private val _streak = MutableStateFlow(StreakState())
    val streak = _streak.asStateFlow()

    // Active Timer Values
    private val _timerMode = MutableStateFlow(TimerMode.FOCUS)
    val timerMode = _timerMode.asStateFlow()

    private val _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState = _timerState.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(25 * 60)
    val secondsRemaining = _secondsRemaining.asStateFlow()

    private val _completedSessionsCountThisRun = MutableStateFlow(0)
    val completedSessionsCountThisRun = _completedSessionsCountThisRun.asStateFlow()

    // Focus Music ambient track
    private val _selectedMusic = MutableStateFlow("None")
    val selectedMusic = _selectedMusic.asStateFlow()

    private val _isMusicPlaying = MutableStateFlow(false)
    val isMusicPlaying = _isMusicPlaying.asStateFlow()

    // Tasks list
    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Completed Sessions
    val sessions: StateFlow<List<FocusSession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalFocusMinutes: StateFlow<Int> = repository.totalFocusMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private var timerJob: Job? = null

    init {
        // Load settings from DB
        viewModelScope.launch {
            repository.timerSettings.collect { dbSettings ->
                if (dbSettings != null) {
                    _settings.value = dbSettings
                    // If we're idle, sync timer with settings
                    if (_timerState.value == TimerState.IDLE) {
                        resetTimerWithSettings(dbSettings, _timerMode.value)
                    }
                } else {
                    // Create default in db
                    val defaultSettings = TimerSettings()
                    repository.insertTimerSettings(defaultSettings)
                    _settings.value = defaultSettings
                }
            }
        }

        // Load streak from DB
        viewModelScope.launch {
            repository.streakState.collect { dbStreak ->
                if (dbStreak != null) {
                    _streak.value = dbStreak
                } else {
                    val defaultStreak = StreakState()
                    repository.insertStreakState(defaultStreak)
                    _streak.value = defaultStreak
                }
            }
        }
    }

    private fun resetTimerWithSettings(set: TimerSettings, mode: TimerMode) {
        val mins = when (mode) {
            TimerMode.FOCUS -> set.focusDuration
            TimerMode.SHORT_BREAK -> set.shortBreakDuration
            TimerMode.LONG_BREAK -> set.longBreakDuration
        }
        _secondsRemaining.value = mins * 60
    }

    fun setTimerMode(mode: TimerMode) {
        stopTimer()
        _timerMode.value = mode
        resetTimerWithSettings(_settings.value, mode)
    }

    fun toggleTimer() {
        when (_timerState.value) {
            TimerState.IDLE, TimerState.PAUSED -> {
                startTimer()
            }
            TimerState.RUNNING -> {
                pauseTimer()
            }
        }
    }

    private fun startTimer() {
        _timerState.value = TimerState.RUNNING
        if (_selectedMusic.value != "None") {
            _isMusicPlaying.value = true
        }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_secondsRemaining.value > 0) {
                delay(1000)
                _secondsRemaining.value -= 1
            }
            onTimerComplete()
        }
    }

    private fun pauseTimer() {
        _timerState.value = TimerState.PAUSED
        _isMusicPlaying.value = false
        timerJob?.cancel()
    }

    fun stopTimer() {
        timerJob?.cancel()
        _timerState.value = TimerState.IDLE
        _isMusicPlaying.value = false
        resetTimerWithSettings(_settings.value, _timerMode.value)
    }

    private fun onTimerComplete() {
        _timerState.value = TimerState.IDLE
        _isMusicPlaying.value = false
        timerJob?.cancel()

        viewModelScope.launch {
            val modeVal = _timerMode.value
            val currentSettingsVal = _settings.value

            if (modeVal == TimerMode.FOCUS) {
                // Focus session complete! Save to db
                val focusMins = currentSettingsVal.focusDuration
                val session = FocusSession(
                    startTime = System.currentTimeMillis() - (focusMins * 60 * 1000),
                    endTime = System.currentTimeMillis(),
                    durationMinutes = focusMins,
                    isCompleted = true,
                    category = "Study"
                )
                repository.insertSession(session)
                _completedSessionsCountThisRun.value += 1

                // Update Streak
                updateStreakOnSessionComplete()

                // Auto switch to break
                setTimerMode(TimerMode.SHORT_BREAK)
            } else {
                // Break session complete, switch back to focus
                setTimerMode(TimerMode.FOCUS)
            }
        }
    }

    private suspend fun updateStreakOnSessionComplete() {
        val today = getTodayDateString()
        val yesterday = getYesterdayDateString()
        val currentStreakVal = _streak.value

        var streakCount = currentStreakVal.currentStreak
        var bestStreakCount = currentStreakVal.bestStreak

        if (currentStreakVal.lastActiveDate == today) {
            // Already active today, streak is good
        } else if (currentStreakVal.lastActiveDate == yesterday) {
            // Active yesterday, count increments
            streakCount += 1
            if (streakCount > bestStreakCount) {
                bestStreakCount = streakCount
            }
        } else {
            // Streak broken or brand new
            streakCount = 1
            if (streakCount > bestStreakCount) {
                bestStreakCount = streakCount
            }
        }

        val updated = StreakState(
            currentStreak = streakCount,
            bestStreak = bestStreakCount,
            lastActiveDate = today
        )
        repository.insertStreakState(updated)
        _streak.value = updated
    }

    // Settings Updates
    fun updateDurations(focusMins: Int, shortMins: Int, longMins: Int) {
        val updated = _settings.value.copy(
            focusDuration = focusMins,
            shortBreakDuration = shortMins,
            longBreakDuration = longMins
        )
        viewModelScope.launch {
            repository.insertTimerSettings(updated)
            if (_timerState.value == TimerState.IDLE) {
                resetTimerWithSettings(updated, _timerMode.value)
            }
        }
    }

    fun updateTheme(themeName: String) {
        val updated = _settings.value.copy(selectedTheme = themeName)
        viewModelScope.launch {
            repository.insertTimerSettings(updated)
        }
    }

    fun updateGoal(goalMins: Int) {
        val updated = _settings.value.copy(focusGoalMinutes = goalMins)
        viewModelScope.launch {
            repository.insertTimerSettings(updated)
        }
    }

    fun completeOnboarding() {
        val updated = _settings.value.copy(hasOnboardingCompleted = true)
        viewModelScope.launch {
            repository.insertTimerSettings(updated)
            _settings.value = updated
        }
    }

    fun resetOnboarding() {
        val updated = _settings.value.copy(hasOnboardingCompleted = false)
        viewModelScope.launch {
            repository.insertTimerSettings(updated)
            _settings.value = updated
        }
    }

    // Music Operations
    fun selectMusic(trackName: String) {
        _selectedMusic.value = trackName
        if (trackName == "None") {
            _isMusicPlaying.value = false
        } else if (_timerState.value == TimerState.RUNNING) {
            _isMusicPlaying.value = true
        }
    }

    fun toggleMusicPlayback() {
        if (_selectedMusic.value != "None") {
            _isMusicPlaying.value = !_isMusicPlaying.value
        }
    }

    // Task Actions
    fun addTask(title: String, priority: Int) {
        viewModelScope.launch {
            repository.insertTask(Task(title = title, priority = priority))
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(
                isCompleted = !task.isCompleted,
                completedAt = if (!task.isCompleted) System.currentTimeMillis() else null
            )
            repository.updateTask(updated)
        }
    }

    fun editTask(task: Task, newTitle: String, newPriority: Int) {
        viewModelScope.launch {
            val updated = task.copy(title = newTitle, priority = newPriority)
            repository.updateTask(updated)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Date Utilities
    private fun getTodayDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(Calendar.getInstance().time)
    }

    private fun getYesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(cal.time)
    }
}

class FocusViewModelFactory(private val repository: FocusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FocusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FocusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
