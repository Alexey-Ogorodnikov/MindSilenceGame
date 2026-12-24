package com.mindsilence.game.feature.game // Session logic: timer, Thought, persist, effects.

import androidx.lifecycle.ViewModel // Training state survives config change.
import androidx.lifecycle.viewModelScope // Tick loop and Channel.send.
import kotlinx.coroutines.Job // Cancel the 1s tick when Thought or backgrounded.
import kotlinx.coroutines.channels.Channel // Haptic, keep-screen-on, navigation — not UiState.
import kotlinx.coroutines.delay // One-second tick, not Handler.postDelayed.
import kotlinx.coroutines.flow.Flow // Effects collected by GameRoute.
import kotlinx.coroutines.flow.MutableStateFlow // Private GameUiState.
import kotlinx.coroutines.flow.StateFlow // Screen reads phase/level/summary.
import kotlinx.coroutines.flow.asStateFlow // Hide mutation from Compose.
import kotlinx.coroutines.flow.receiveAsFlow // GameRoute collects once.
import kotlinx.coroutines.flow.update // Only allowed state mutation.
import kotlinx.coroutines.isActive // Stop the tick loop when the job is cancelled.
import kotlinx.coroutines.launch // Tick, haptic, keep-screen-on, navigate.

/**
 * Training session logic: Idle/Running, level timer, Thought end, progress write,
 * and effects (haptic, keep-screen-on, navigate). Composables do not tick or persist.
 */
class GameViewModel( // All session rules live here, not in GameScreen.
    private val progressRepository: GameProgressRepository = InMemoryGameProgressRepository(), // Tests default to memory; device uses prefs.
    private val fibonacciLevels: Boolean = false, // Which menu button opened this screen; lengths are shared.
) : ViewModel() { // Scoped to GameRoute; destroyed when highscores is shown.

    private val _state = MutableStateFlow(GameUiState(fibonacciLevels = fibonacciLevels)) // Idle, no summary.
    val state: StateFlow<GameUiState> = _state.asStateFlow() // GameScreen renders this snapshot.

    private val _effects = Channel<GameUiEffect>(Channel.BUFFERED) // Buffer so ticks and clicks are not dropped.
    val effects: Flow<GameUiEffect> = _effects.receiveAsFlow() // GameRoute applies window flags and nav.

    private var tickJob: Job? = null // Null when not ticking.
    private var wasRunningBeforeBackground = false // Resume tick only if we left while Running.

    fun onEvent(event: GameUiEvent) { // Single entry from GameRoute/GameScreen.
        when (event) { // Ignore illegal Start/Thought via the private handlers.
            GameUiEvent.Start -> startSession() // Idle → Running at level 1.
            GameUiEvent.Thought -> onThought() // End the attempt; ignore if Idle.
            GameUiEvent.Stop -> onThought() // Stop ends the same session as Thought.
            GameUiEvent.DismissSessionSummary -> dismissSessionSummary() // Close the dialog only.
            GameUiEvent.OpenHighScores -> openHighScores() // Close summary then navigate.
            GameUiEvent.LeaveTraining -> leaveTraining() // Back to menu.
            GameUiEvent.AppBackgrounded -> onAppBackgrounded() // ON_STOP: pause tick, keep phase Running.
            GameUiEvent.AppForegrounded -> onAppForegrounded() // ON_START: resume tick if it was Running.
        } // End when.
    } // End onEvent.

    private fun startSession() { // Start is ignored while already Running.
        if (_state.value.phase == GamePhase.Running) return // Second Start does nothing.

        _state.updateToRunning(level = 1, elapsedSecAtLevel = 0) // Fresh attempt always starts at level 1.
        emitKeepScreenOn(enabled = true) // Keep the screen awake while the timer runs.
        startTicking() // 1s loop.
    } // End startSession.

    private fun onThought() { // Thought in Idle is ignored.
        if (_state.value.phase != GamePhase.Running) return // No session to end.

        val levelReached = _state.value.level // Current level at Thought.
        val elapsedSecAtLevel = _state.value.elapsedSecAtLevel // Partial time on this level.
        val totalSeconds = totalSessionSeconds(levelReached, elapsedSecAtLevel, fibonacciLevels) // Sum of completed levels + elapsed.
        val bestToday = progressRepository.recordSession(levelReached, totalSeconds) // Persist today; returns today's best.

        stopTicking() // No more 1s updates.
        _state.update { // Idle + summary dialog; ring resets to empty.
            it.copy( // One snapshot for the end of the attempt.
                phase = GamePhase.Idle, // Waiting to Start again.
                level = 0, // Idle ring has no level.
                elapsedSecAtLevel = 0, // Clear the bar.
                sessionSummary = SessionSummary( // Dialog payload.
                    levelReached = levelReached, // This attempt.
                    bestToday = bestToday, // After recording.
                    totalSeconds = totalSeconds, // Silence length.
                ), // End SessionSummary.
            ) // End copy.
        } // End update.
        emitKeepScreenOn(enabled = false) // Session is over; allow sleep.
        viewModelScope.launch { // Effect cannot live in state.
            _effects.send(GameUiEffect.HapticOnThought) // GameRoute performs LongPress haptic.
        } // End haptic launch.
    } // End onThought.

    private fun dismissSessionSummary() { // Close dialog without navigating.
        _state.update { it.copy(sessionSummary = null) } // Stay on Idle training.
    } // End dismissSessionSummary.

    private fun openHighScores() { // Dialog Highscore button.
        _state.update { it.copy(sessionSummary = null) } // Clear before leaving so a new GameRoute starts clean.
        viewModelScope.launch { // Navigate after closing the summary.
            _effects.send(GameUiEffect.NavigateToHighScores) // AppRoute sets showHighScores; GameViewModel is destroyed.
        } // End navigate launch.
    } // End openHighScores.

    private fun leaveTraining() { // System Back on training.
        viewModelScope.launch { // Parent clears inTraining.
            _effects.send(GameUiEffect.NavigateBackToMenu) // AppUiEvent.LeaveTraining.
        } // End leave launch.
    } // End leaveTraining.

    private fun onAppBackgrounded() { // ON_STOP from GameRoute.
        if (_state.value.phase != GamePhase.Running) return // Idle: nothing to pause.

        wasRunningBeforeBackground = true // Remember to resume on ON_START.
        stopTicking() // Do not count time in the background.
        emitKeepScreenOn(enabled = false) // Drop FLAG_KEEP_SCREEN_ON while not visible.
    } // End onAppBackgrounded.

    private fun onAppForegrounded() { // ON_START from GameRoute.
        if (!wasRunningBeforeBackground || _state.value.phase != GamePhase.Running) { // Only resume a paused Running session.
            wasRunningBeforeBackground = false // Clear stale flag (e.g. Idle).
            return // Do not start a tick from Idle.
        } // End skip resume.

        wasRunningBeforeBackground = false // Consume the flag.
        emitKeepScreenOn(enabled = true) // Screen on only while ticking in the foreground.
        startTicking() // Continue the same Running phase (no Pause UI).
    } // End onAppForegrounded.

    private fun startTicking() { // One job at a time.
        if (tickJob?.isActive == true) return // Already ticking.

        tickJob = viewModelScope.launch { // Cancelled in stopTicking / onCleared.
            while (isActive) { // Until cancel.
                delay(TICK_INTERVAL_MS) // 1000 ms per handbook.
                advanceTick() // elapsed++ or level++.
            } // End while.
        } // End launch.
    } // End startTicking.

    private fun stopTicking() { // Thought, background, or VM cleared.
        tickJob?.cancel() // Stop the delay loop.
        tickJob = null // Allow startTicking to create a new job.
    } // End stopTicking.

    private fun advanceTick() { // One second of silence on the current level.
        _state.update { current -> // No-op if we are no longer Running.
            if (current.phase != GamePhase.Running) return@update current // Stale tick after Thought.

            val nextElapsed = current.elapsedSecAtLevel + 1 // Count this second.
            val required = current.requiredSecAtLevel // 5, 8, 13, 21, 34, … for this level.

            if (nextElapsed >= required) { // Level complete; no LevelComplete UI.
                current.copy( // Next level starts immediately.
                    level = current.level + 1, // Unbounded.
                    elapsedSecAtLevel = 0, // Fresh bar.
                ) // End level-up copy.
            } else { // Still on this level.
                current.copy(elapsedSecAtLevel = nextElapsed) // Advance the bar.
            } // End elapsed vs level-up.
        } // End update.
    } // End advanceTick.

    private fun emitKeepScreenOn(enabled: Boolean) { // GameRoute sets/clears the window flag.
        viewModelScope.launch { // Channel send.
            _effects.send(GameUiEffect.KeepScreenOn(enabled)) // True only while foreground tick.
        } // End launch.
    } // End emitKeepScreenOn.

    private fun MutableStateFlow<GameUiState>.updateToRunning( // Shared Idle → Running write.
        level: Int, // Always 1 from Start.
        elapsedSecAtLevel: Int, // Always 0 from Start.
    ) { // Start helper body.
        update { // One snapshot.
            it.copy( // Keep sessionSummary null for a fresh run.
                phase = GamePhase.Running, // Timer is live.
                level = level, // Current level number.
                elapsedSecAtLevel = elapsedSecAtLevel, // Seconds into this level.
            ) // End copy.
        } // End update.
    } // End updateToRunning.

    override fun onCleared() { // Highscores replaces GameRoute; stop the tick.
        stopTicking() // Do not leak the loop.
        super.onCleared() // ViewModel cleanup.
    } // End onCleared.

    private companion object { // Tick constant.
        const val TICK_INTERVAL_MS = 1_000L // One second per handbook.
    } // End companion.
} // End GameViewModel.
