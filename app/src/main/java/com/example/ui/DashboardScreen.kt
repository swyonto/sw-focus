package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FocusSession
import com.example.data.Task
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppContent(viewModel: FocusViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("Timer") }
    var showSplash by remember { mutableStateOf(true) }

    // Splash Screen Transition
    LaunchedEffect(Unit) {
        delay(1800)
        showSplash = false
    }

    FocusFlowTheme(themeName = settings.selectedTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                showSplash -> {
                    SplashScreen()
                }
                !settings.hasOnboardingCompleted -> {
                    OnboardingScreen(
                        settings = settings,
                        onGoalSelected = { viewModel.updateGoal(it) },
                        onThemeSelected = { viewModel.updateTheme(it) },
                        onComplete = { viewModel.completeOnboarding() }
                    )
                }
                else -> {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp,
                                modifier = Modifier.testTag("bottom_navigation")
                            ) {
                                val tabs = listOf(
                                    Triple("Timer", Icons.Outlined.Timer, Icons.Filled.Timer),
                                    Triple("Tasks", Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
                                    Triple("Analytics", Icons.Outlined.BarChart, Icons.Filled.BarChart),
                                    Triple("Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
                                )
                                tabs.forEach { (tab, outlineIcon, filledIcon) ->
                                    val isSelected = activeTab == tab
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) filledIcon else outlineIcon,
                                                contentDescription = tab,
                                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { paddingValues ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(220)) togetherWith
                                            fadeOut(animationSpec = tween(180))
                                },
                                label = "TabTransition"
                            ) { targetTab ->
                                when (targetTab) {
                                    "Timer" -> TimerTab(viewModel = viewModel, streak = streak)
                                    "Tasks" -> TasksTab(viewModel = viewModel)
                                    "Analytics" -> AnalyticsTab(viewModel = viewModel)
                                    "Settings" -> SettingsTab(viewModel = viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// SPLASH SCREEN
// ============================================================================
@Composable
fun SplashScreen() {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "SplashFadeIn"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF020617))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF5252).copy(alpha = 0.15f))
                    .drawBehind {
                        drawCircle(
                            color = Color(0xFFFF5252),
                            radius = size.minDimension / 2.5f,
                            style = Stroke(width = 4.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = "FocusFlow Logo",
                    tint = Color(0xFFFF5252),
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "FocusFlow",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                color = Color.White,
                letterSpacing = 2.sp,
                modifier = Modifier.testTag("splash_title")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Stay productive, distraction-free.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ============================================================================
// ONBOARDING SCREEN
// ============================================================================
@Composable
fun OnboardingScreen(
    settings: com.example.data.TimerSettings,
    onGoalSelected: (Int) -> Unit,
    onThemeSelected: (String) -> Unit,
    onComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Progress / Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step $step of 3",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                if (step < 3) {
                    TextButton(onClick = { step = 3 }) {
                        Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Main Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        slideInHorizontally { width -> width / 2 } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width / 2 } + fadeOut()
                    },
                    label = "OnboardingSteps"
                ) { currentStep ->
                    when (currentStep) {
                        1 -> OnboardingStepWelcome()
                        2 -> OnboardingStepGoal(selectedGoal = settings.focusGoalMinutes, onGoalSelected = onGoalSelected)
                        3 -> OnboardingStepTheme(selectedTheme = settings.selectedTheme, onThemeSelected = onThemeSelected)
                    }
                }
            }

            // Navigation Row at Bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                Button(
                    onClick = {
                        if (step == 3) {
                            onComplete()
                        } else {
                            step += 1
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("onboarding_continue_btn")
                ) {
                    Text(if (step == 3) "Get Started" else "Next")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (step == 3) Icons.Filled.Check else Icons.Filled.ArrowForward,
                        contentDescription = "Next Icon"
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingStepWelcome() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.WavingHand,
            contentDescription = "Welcome Hello",
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Welcome to FocusFlow",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Our simple, scientifically proven Pomodoro method minimizes fatigue, eliminates distractions, and maximizes work consistency.",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

@Composable
fun OnboardingStepGoal(selectedGoal: Int, onGoalSelected: (Int) -> Unit) {
    val goals = listOf(
        30 to "Quick focus — 30 mins/day",
        60 to "Balanced routine — 1 hour/day",
        120 to "Deep workflow — 2 hours/day",
        240 to "Championship grind — 4 hours/day"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.TrackChanges,
            contentDescription = "Track Goals",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Select Daily Focus Goal",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Choose the total minutes you want to dedicate to focus each day.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            goals.forEach { (mins, subtitle) ->
                val isSelected = selectedGoal == mins
                Card(
                    onClick = { onGoalSelected(mins) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "$mins Minutes",
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { onGoalSelected(mins) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingStepTheme(selectedTheme: String, onThemeSelected: (String) -> Unit) {
    val themes = listOf(
        "Vibrant Palette" to Color(0xFF9C4300),
        "Dark Focus" to Color(0xFFFF5252),
        "Ocean Blue" to Color(0xFF38BDF8),
        "AMOLED Black" to Color(0xFFC6FF00),
        "Forest Green" to Color(0xFFFFB300),
        "Sunset Orange" to Color(0xFFFF7043)
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Palette,
            contentDescription = "Select palette Theme",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Pick Your Focus Theme",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Our calm and eye-protecting colors help you focus deep without cognitive fatigue.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            themes.forEach { (name, color) ->
                val isSelected = selectedTheme == name
                Card(
                    onClick = { onThemeSelected(name) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = name,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { onThemeSelected(name) }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// TIMER TAB & TIMER OPERATIONS
// ============================================================================
@Composable
fun TimerTab(viewModel: FocusViewModel, streak: com.example.data.StreakState) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val timerMode by viewModel.timerMode.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val secondsRemaining by viewModel.secondsRemaining.collectAsStateWithLifecycle()
    val completedSessionsCountThisRun by viewModel.completedSessionsCountThisRun.collectAsStateWithLifecycle()
    val selectedMusic by viewModel.selectedMusic.collectAsStateWithLifecycle()
    val isMusicPlaying by viewModel.isMusicPlaying.collectAsStateWithLifecycle()

    val haptic = LocalHapticFeedback.current

    val totalDurationSeconds = when (timerMode) {
        TimerMode.FOCUS -> settings.focusDuration
        TimerMode.SHORT_BREAK -> settings.shortBreakDuration
        TimerMode.LONG_BREAK -> settings.longBreakDuration
    } * 60

    val progress = if (totalDurationSeconds > 0) {
        secondsRemaining.toFloat() / totalDurationSeconds.toFloat()
    } else {
        1f
    }

    val quotes = listOf(
        "\"Focus on being productive instead of busy.\" — Tim Ferriss",
        "\"Deep work is the superpower of the 21st century.\" — Cal Newport",
        "\"One day or day one. You decide.\"",
        "\"Your focus determines your reality.\" — Qui-Gon Jinn",
        "\"The secret of getting ahead is getting started.\" — Mark Twain"
    )

    val randomQuote = remember { quotes[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.size] }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily Streak Title Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak Fire",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (streak.currentStreak > 0) "${streak.currentStreak}-Day Focus Streak!" else "Start a Streak Today!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (streak.currentStreak > 0) "Last active on ${streak.lastActiveDate}" else "Complete a focus session",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Best: ${streak.bestStreak}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Active Theme/Quote Panel
        item {
            Text(
                text = randomQuote,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
        }

        // Segmented Timer Mode Selector (Focus, Short, Long Break)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val modes = listOf(
                    TimerMode.FOCUS to "Focus Session",
                    TimerMode.SHORT_BREAK to "Short Break",
                    TimerMode.LONG_BREAK to "Long Break"
                )

                modes.forEach { (mode, name) ->
                    val isSelected = timerMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.setTimerMode(mode)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Main Circular Countdown Widget
        item {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background Track
                val outlineColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                val primaryColor = MaterialTheme.colorScheme.primary

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = outlineColor,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )

                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Inside Clock digits & Labels
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val currentMins = secondsRemaining / 60
                    val currentSecs = secondsRemaining % 60
                    val timeStr = String.format("%02d:%02d", currentMins, currentSecs)

                    Text(
                        text = timeStr,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("countdown_timer")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = when (timerMode) {
                            TimerMode.FOCUS -> "GET TO WORK"
                            TimerMode.SHORT_BREAK -> "TAKE A BREATH"
                            TimerMode.LONG_BREAK -> "MIND RELAX"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (completedSessionsCountThisRun > 0 && timerMode == TimerMode.FOCUS) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Sessions completed today: $completedSessionsCountThisRun",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Active Start/Pause/Cancel Control Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // If Running/Paused, show Reset
                if (timerState != TimerState.IDLE) {
                    FilledTonalIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.stopTimer()
                        },
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("reset_timer_btn"),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.2f),
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "Reset Session",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(36.dp))
                }

                // Play / Pause Circle
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.toggleTimer()
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("toggle_timer_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = CircleShape,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(
                        imageVector = if (timerState == TimerState.RUNNING) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Toggle TimerState",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Focus Music Simulated Engine widget
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selectedMusic == "None") Icons.Outlined.MusicOff else Icons.Filled.MusicNote,
                                    contentDescription = "Music Label",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (selectedMusic == "None") "Quiet Focus" else selectedMusic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (selectedMusic == "None") "No sound selected" else "Curated ambient sound",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Play pausing simulation
                        if (selectedMusic != "None") {
                            IconButton(onClick = { viewModel.toggleMusicPlayback() }) {
                                Icon(
                                    imageVector = if (isMusicPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                    contentDescription = "Music Switch",
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Simulated Soundwaves Animations
                    if (isMusicPlaying && selectedMusic != "None") {
                        Spacer(modifier = Modifier.height(16.dp))
                        SoundWaveVisualizer(color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Track picker chips
                    val tracks = listOf("None", "Rain Sounds", "White Noise", "Lo-Fi Beats", "Nature Sounds", "Cafe Ambience")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tracks.forEach { track ->
                            val isChosen = selectedMusic == track
                            FilterChip(
                                selected = isChosen,
                                onClick = { viewModel.selectMusic(track) },
                                label = { Text(track, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// Simulated Sound Wave anim
@Composable
fun SoundWaveVisualizer(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "WaveAnimTransition")
    val waveHeights = List(15) { index ->
        infiniteTransition.animateFloat(
            initialValue = 4f,
            targetValue = 28f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 400 + (index * 40), easing = FastOutLinearInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "SoundWaveBar$index"
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        waveHeights.forEach { heightVal ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(heightVal.value.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

// ============================================================================
// TASKS TAB - MUTABLE TODO LIST
// ============================================================================
@Composable
fun TasksTab(viewModel: FocusViewModel) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Focus Tasks",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${tasks.count { !it.isCompleted }} tasks remaining",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add Task")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Task")
                }
            }

            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Assignment,
                            contentDescription = "Empty List",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No focus tasks yet",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Add tasks to complete during study breaks.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tasks) { task ->
                        TaskItem(
                            task = task,
                            onToggle = { viewModel.toggleTaskCompletion(task) },
                            onEdit = { taskToEdit = task },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }

    // Modal dialogue for ADDING task
    if (showAddDialog) {
        TaskDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, priority ->
                viewModel.addTask(title, priority)
                showAddDialog = false
            }
        )
    }

    // Modal dialogue for EDITING task
    if (taskToEdit != null) {
        val editingVal = taskToEdit!!
        TaskDialog(
            title = editingVal.title,
            priority = editingVal.priority,
            onDismiss = { taskToEdit = null },
            onConfirm = { newTitle, newPriority ->
                viewModel.editTask(editingVal, newTitle, newPriority)
                taskToEdit = null
            }
        )
    }
}

@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val containerColor = if (task.isCompleted) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val priorityColor = when (task.priority) {
        2 -> Color(0xFFEF5350) // High = Red
        1 -> Color(0xFFFFCA28) // Medium = Amber
        else -> Color(0xFF42A5F5) // Low = Sky Blue
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}"),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        border = if (task.isCompleted) null else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isCompleted) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Priority Bar indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(priorityColor)
            )

            // Checkbox Completed Target
            IconButton(
                onClick = onToggle,
                modifier = Modifier.testTag("task_checkbox_toggle_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = "Toggle Complete",
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Task Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("task_title_${task.id}")
                )

                Text(
                    text = when (task.priority) {
                        2 -> "High priority"
                        1 -> "Medium priority"
                        else -> "Low priority"
                    },
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Row end: Edit / Delete actions
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Task description",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove task item",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun TaskDialog(
    title: String = "",
    priority: Int = 1,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var descText by remember { mutableStateOf(title) }
    var selectedPriority by remember { mutableIntStateOf(priority) } // 0=Low, 1=Medium, 2=High

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (title.isEmpty()) "Add New Focus Task" else "Modify Task") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextField(
                    value = descText,
                    onValueChange = { descText = it },
                    placeholder = { Text("Task description (e.g. Solve 5 problems)") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_text_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Priority", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val items = listOf("Low", "Medium", "High")
                        items.forEachIndexed { idx, label ->
                            val activeVal = selectedPriority == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (activeVal) {
                                            when (idx) {
                                                2 -> Color(0xFFEF5350)
                                                1 -> Color(0xFFFFCA28)
                                                else -> Color(0xFF42A5F5)
                                            }
                                        } else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { selectedPriority = idx }
                                    .border(
                                        1.dp,
                                        if (activeVal) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (activeVal) Color.Black else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = descText.isNotBlank(),
                onClick = { onConfirm(descText, selectedPriority) },
                modifier = Modifier.testTag("task_dialog_confirm_btn")
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

// ============================================================================
// ANALYTICS SCREEN - CHARTS AND STATS
// ============================================================================
@Composable
fun AnalyticsTab(viewModel: FocusViewModel) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val totalMins by viewModel.totalFocusMinutes.collectAsStateWithLifecycle()

    val completedTasksCount = tasks.count { it.isCompleted }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Productivity Insights",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Metrics Row grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    MetricCard(
                        title = "Focus Time",
                        value = if (totalMins >= 60) "${totalMins / 60}h ${totalMins % 60}m" else "${totalMins}m",
                        info = "Total tracked minutes",
                        icon = Icons.Filled.Timer,
                        tintColor = MaterialTheme.colorScheme.primary
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    MetricCard(
                        title = "Completed",
                        value = "${sessions.size}",
                        info = "Completed focus sessions",
                        icon = Icons.Filled.Check,
                        tintColor = GreenComplete
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    MetricCard(
                        title = "Assigned Tasks",
                        value = "$completedTasksCount/${tasks.size}",
                        info = "Checklists cleared today",
                        icon = Icons.Filled.AssignmentTurnedIn,
                        tintColor = BlueInfo
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    val averageDur = if (sessions.isNotEmpty()) totalMins / sessions.size else 0
                    MetricCard(
                        title = "Avg. Session",
                        value = "${averageDur}m",
                        info = "Minutes per focus streak",
                        icon = Icons.Filled.Timeline,
                        tintColor = YellowWarn
                    )
                }
            }
        }

        // Beautiful Graphical Bar Chart for Daily Statistics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Weekly Focus Minutes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Aggregated mins per day of week",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    WeeklyFocusBarChart(sessions = sessions, activeColor = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Recent Completed Sessions list
        item {
            Text(
                text = "Recent Target Sessions",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (sessions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No focus sessions recorded yet. Start focusing on the timer tab!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(sessions.take(6)) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Tick",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                              )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Focus Session Completed",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val fDate = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(session.startTime))
                            Text(
                                text = fDate,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+${session.durationMinutes}m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    info: String,
    icon: ImageVector,
    tintColor: Color
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = info,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Graphical Weekly Stats Custom Canvas Chart
@Composable
fun WeeklyFocusBarChart(sessions: List<FocusSession>, activeColor: Color) {
    // Collect stats per day of week (1 to 7 = Mon to Sun)
    val dayTotals = remember(sessions) {
        val arr = FloatArray(7) { 0f }
        val cal = Calendar.getInstance()
        sessions.forEach { sess ->
            cal.timeInMillis = sess.startTime
            // Calendar DAY_OF_WEEK gives 1 = Sun, 2 = Mon ... 7 = Sat
            val rawDay = cal.get(Calendar.DAY_OF_WEEK)
            val index = when (rawDay) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> 0
            }
            arr[index] += sess.durationMinutes.toFloat()
        }
        arr
    }

    val maxVal = remember(dayTotals) {
        val mx = dayTotals.maxOrNull() ?: 0f
        if (mx == 0f) 60f else mx
    }

    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        dayTotals.forEachIndexed { idx, value ->
            val fract = value / maxVal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                // If there's focus, show value
                if (value > 0) {
                    Text(
                        text = "${value.toInt()}m",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = activeColor,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                // Beautiful animating visual bar
                Box(
                    modifier = Modifier
                        .fillMaxHeight(fraction = fract.coerceIn(0.08f, 1f))
                        .width(16.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(activeColor, activeColor.copy(alpha = 0.4f))
                            )
                        )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = dayNames[idx],
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ============================================================================
// SETTINGS TAB
// ============================================================================
@Composable
fun SettingsTab(viewModel: FocusViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var focusSliderVal by remember(settings) { mutableFloatStateOf(settings.focusDuration.toFloat()) }
    var breakSliderVal by remember(settings) { mutableFloatStateOf(settings.shortBreakDuration.toFloat()) }
    var goalSliderVal by remember(settings) { mutableFloatStateOf(settings.focusGoalMinutes.toFloat()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Application Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Timer adjustments card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customize Focus Periods",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Set customizable Pomodoro work limits",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 1. Focus Slides
                    Text("Focus Duration: ${focusSliderVal.toInt()} mins", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = focusSliderVal,
                        onValueChange = { focusSliderVal = it },
                        valueRange = 5f..60f,
                        steps = 11,
                        modifier = Modifier.testTag("focus_duration_slider")
                    )

                    // 2. Break Slides
                    Text("Short Break Duration: ${breakSliderVal.toInt()} mins", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = breakSliderVal,
                        onValueChange = { breakSliderVal = it },
                        valueRange = 1f..30f,
                        steps = 29,
                        modifier = Modifier.testTag("break_duration_slider")
                    )

                    Button(
                        onClick = {
                            viewModel.updateDurations(
                                focusSliderVal.toInt(),
                                breakSliderVal.toInt(),
                                settings.longBreakDuration
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("save_durations_btn")
                    ) {
                        Text("Apply Changes")
                    }
                }
            }
        }

        // Daily goal card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Targeted Goal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Focus minutes you strive to hit today",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Daily Focus Goal: ${goalSliderVal.toInt()} mins", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = goalSliderVal,
                        onValueChange = { goalSliderVal = it },
                        valueRange = 15f..320f,
                        steps = 61,
                        modifier = Modifier.testTag("focus_goal_slider")
                    )

                    Button(
                        onClick = { viewModel.updateGoal(goalSliderVal.toInt()) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("save_goal_btn")
                    ) {
                        Text("Apply Daily Goal")
                    }
                }
            }
        }

        // Visual design theme picker
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Atmospheric Visual Themes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Customize distraction-free colors",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val pickerThemes = listOf(
                        Triple("Vibrant Palette", "Warm Peach & Sunset", Color(0xFF9C4300)),
                        Triple("Dark Focus", "Minimal Slate & Fire", Color(0xFFFF5252)),
                        Triple("Ocean Blue", "Calming Indigo Sky", Color(0xFF38BDF8)),
                        Triple("AMOLED Black", "Distraction-Free Neon", Color(0xFFC6FF00)),
                        Triple("Forest Green", "Restful Healing Sage", Color(0xFFFFB300)),
                        Triple("Sunset Orange", "Comforting Clay Dusk", Color(0xFFFF7043))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pickerThemes.forEach { (tName, tDesc, flagColor) ->
                            val isSelected = settings.selectedTheme == tName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
                                    .clickable { viewModel.updateTheme(tName) }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(flagColor)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(tName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(tDesc, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                RadioButton(selected = isSelected, onClick = { viewModel.updateTheme(tName) })
                            }
                        }
                    }
                }
            }
        }

        // Troubleshooting & developer resets
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "System Actions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Control onboarding and local cache",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { viewModel.resetOnboarding() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_onboarding_btn")
                    ) {
                        Text("Reset Welcome Onboarding")
                    }
                }
            }
        }
    }
}
