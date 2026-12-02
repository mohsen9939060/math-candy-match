package com.mathcandy.game.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathcandy.game.audio.SoundManager
import com.mathcandy.game.data.ScoreStore
import com.mathcandy.game.engine.Board
import com.mathcandy.game.engine.GameEngine
import com.mathcandy.game.engine.Pos
import com.mathcandy.game.model.Cell
import com.mathcandy.game.model.Direction
import com.mathcandy.game.model.LevelConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class Screen { HOME, PLAYING, LEVEL_TRANSITION, GAME_OVER }

data class GameUiState(
    val screen: Screen = Screen.HOME,
    val cells: List<Pair<Pos, Cell>> = emptyList(),
    val gridRows: Int = 8,
    val gridCols: Int = 6,
    val score: Int = 0,
    val level: Int = 1,
    val scoreTarget: Int = 120,
    val timeLeftMs: Long = 0,
    val timeTotalMs: Long = 1,
    val comboFlash: String? = null,
    val invalidFlash: List<Pos> = emptyList(),
    val highScore: Int = 0,
    val soundOn: Boolean = true,
)

class GameViewModel(private val scoreStore: ScoreStore) : ViewModel() {

    private val sound = SoundManager().also { it.enabled = scoreStore.soundEnabled }
    private val random = Random(System.currentTimeMillis())

    private var board: Board = Board(8, 6)
    private var config: LevelConfig = LevelConfig.forLevel(1)
    private var timerJob: kotlinx.coroutines.Job? = null

    private val _state = MutableStateFlow(GameUiState(highScore = scoreStore.highScore, soundOn = scoreStore.soundEnabled))
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    fun startGame() {
        timerJob?.cancel()
        config = LevelConfig.forLevel(1)
        board = Board.generate(config, random)
        _state.update {
            it.copy(
                screen = Screen.PLAYING,
                cells = boardToCells(),
                gridRows = config.gridRows,
                gridCols = config.gridCols,
                score = 0,
                level = config.level,
                scoreTarget = config.scoreTarget,
                timeLeftMs = config.timeLimitMs,
                timeTotalMs = config.timeLimitMs,
                comboFlash = null,
                invalidFlash = emptyList(),
            )
        }
        runTimer()
    }

    fun goHome() {
        timerJob?.cancel()
        _state.update { it.copy(screen = Screen.HOME) }
    }

    fun toggleSound() {
        val newVal = !sound.enabled
        sound.enabled = newVal
        scoreStore.soundEnabled = newVal
        _state.update { it.copy(soundOn = newVal) }
    }

    /** وقتی کاربر خانه‌ای در [from] را به سمت [dir] می‌کشد، این تابع صدا زده می‌شود. */
    fun onSwipe(from: Pos, dir: Direction) {
        if (_state.value.screen != Screen.PLAYING) return
        val outcome = GameEngine.attemptSwap(board, from, dir, config, random)

        if (!outcome.valid) {
            sound.playInvalid()
            _state.update { it.copy(invalidFlash = outcome.invalidPositions, cells = boardToCells()) }
            viewModelScope.launch {
                delay(220)
                _state.update { it.copy(invalidFlash = emptyList()) }
            }
            return
        }

        sound.playMatch(outcome.cascadeSteps)
        board = GameEngine.reshuffleIfStuck(board, config, random)
        val newScore = _state.value.score + outcome.scoreGained
        val comboLabel = if (outcome.cascadeSteps >= 2) "🔥 ترکیب ×${outcome.cascadeSteps}" else null

        _state.update {
            it.copy(cells = boardToCells(), score = newScore, comboFlash = comboLabel)
        }
        if (comboLabel != null) {
            viewModelScope.launch {
                delay(600)
                _state.update { s -> if (s.comboFlash == comboLabel) s.copy(comboFlash = null) else s }
            }
        }

        if (newScore >= config.scoreTarget) advanceLevel(newScore)
    }

    private fun advanceLevel(scoreCarry: Int) {
        timerJob?.cancel()
        sound.playLevelUp()
        config = LevelConfig.forLevel(config.level + 1)
        board = Board.generate(config, random)
        if (config.level - 1 > scoreStore.bestLevel) scoreStore.bestLevel = config.level - 1

        _state.update {
            it.copy(
                screen = Screen.LEVEL_TRANSITION,
                level = config.level,
                scoreTarget = scoreCarry + config.scoreTarget, // سقف بعدی نسبت به امتیاز کل
                cells = boardToCells(),
                gridRows = config.gridRows,
                gridCols = config.gridCols,
                timeLeftMs = config.timeLimitMs,
                timeTotalMs = config.timeLimitMs,
            )
        }
        viewModelScope.launch {
            delay(1100)
            _state.update { it.copy(screen = Screen.PLAYING) }
            runTimer()
        }
    }

    private fun runTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val tickMs = 50L
            while (isActive) {
                delay(tickMs)
                val cur = _state.value
                if (cur.screen != Screen.PLAYING) continue
                val left = (cur.timeLeftMs - tickMs).coerceAtLeast(0)
                if (left <= 0L) {
                    onTimeUp()
                    break
                }
                _state.update { it.copy(timeLeftMs = left) }
            }
        }
    }

    private fun onTimeUp() {
        sound.playGameOver()
        if (_state.value.score > scoreStore.highScore) scoreStore.highScore = _state.value.score
        _state.update {
            it.copy(screen = Screen.GAME_OVER, timeLeftMs = 0, highScore = scoreStore.highScore)
        }
    }

    private fun boardToCells(): List<Pair<Pos, Cell>> {
        val list = mutableListOf<Pair<Pos, Cell>>()
        val snap = board.snapshot()
        for (r in snap.indices) for (c in snap[r].indices) {
            snap[r][c]?.let { list.add(Pos(r, c) to it) }
        }
        return list
    }

    override fun onCleared() {
        super.onCleared()
        sound.release()
    }
}
