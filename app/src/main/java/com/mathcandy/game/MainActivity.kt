package com.mathcandy.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mathcandy.game.data.ScoreStore
import com.mathcandy.game.ui.GameOverScreen
import com.mathcandy.game.ui.GameScreen
import com.mathcandy.game.ui.GameViewModel
import com.mathcandy.game.ui.HomeScreen
import com.mathcandy.game.ui.Screen
import com.mathcandy.game.ui.theme.CandyGradient
import com.mathcandy.game.ui.theme.MathCandyTheme
import com.mathcandy.game.ui.toFarsiDigits

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val scoreStore = ScoreStore(applicationContext)

        setContent {
            MathCandyTheme {
                val viewModel: GameViewModel = viewModel(factory = factoryFor(scoreStore))
                val state by viewModel.state.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(CandyGradient.top, CandyGradient.bottom)),
                            ),
                    ) {
                        when (state.screen) {
                            Screen.HOME -> HomeScreen(
                                highScore = state.highScore,
                                bestLevel = scoreStore.bestLevel,
                                soundOn = state.soundOn,
                                onStart = viewModel::startGame,
                                onToggleSound = viewModel::toggleSound,
                            )
                            Screen.PLAYING -> GameScreen(state = state, onSwipe = viewModel::onSwipe)
                            Screen.LEVEL_TRANSITION -> LevelTransitionOverlay(state.level)
                            Screen.GAME_OVER -> GameOverScreen(
                                score = state.score,
                                level = state.level,
                                highScore = state.highScore,
                                onRetry = viewModel::startGame,
                                onHome = viewModel::goHome,
                            )
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun LevelTransitionOverlay(level: Int) {
    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "مرحلهٔ ${toFarsiDigits(level.toString())} 🎉",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun factoryFor(scoreStore: ScoreStore): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(scoreStore) as T
        }
    }
