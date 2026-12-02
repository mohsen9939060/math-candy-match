package com.mathcandy.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mathcandy.game.engine.Pos
import com.mathcandy.game.model.Direction
import kotlin.math.abs

@Composable
fun GameScreen(state: GameUiState, onSwipe: (Pos, Direction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TopBar(state)
        Spacer(Modifier.height(10.dp))
        TimeBar(state)
        Spacer(Modifier.height(14.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            EquationGrid(state, onSwipe)
            ComboFlash(text = state.comboFlash, modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
        }
    }
}

/**
 * متن کوتاه «ترکیب ×N» که بالای جدول چشمک می‌زند. این را عمداً در یک تابع جدا گذاشته‌ایم
 * (نه مستقیم داخل Column/Box بالا) چون فراخوانی AnimatedVisibility داخل یک Box تودرتوی
 * یک Column باعث ابهام در receiver ضمنی کامپایلر کاتلین می‌شود؛ تابع جدا این ابهام را از بین می‌برد.
 */
@Composable
private fun ComboFlash(text: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = text != null,
        enter = fadeIn(), exit = fadeOut(),
        modifier = modifier,
    ) {
        Text(
            text = text ?: "",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun TopBar(state: GameUiState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("مرحلهٔ ${toFarsiDigits(state.level.toString())}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "${toFarsiDigits(state.score.toString())} / ${toFarsiDigits(state.scoreTarget.toString())}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("بهترین امتیاز", style = MaterialTheme.typography.bodyMedium)
            Text(toFarsiDigits(state.highScore.toString()), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun TimeBar(state: GameUiState) {
    val fraction = (state.timeLeftMs.toFloat() / state.timeTotalMs.toFloat()).coerceIn(0f, 1f)
    val animated by androidx.compose.animation.core.animateFloatAsState(fraction, tween(80), label = "time")
    LinearProgressIndicator(
        progress = { animated },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
        color = if (fraction < 0.25f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surface,
    )
}

@Composable
private fun EquationGrid(state: GameUiState, onSwipe: (Pos, Direction) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cellSize = minOf(maxWidth / state.gridCols, maxHeight / state.gridRows)
        val gap = 4.dp
        val density = LocalDensity.current
        val cellPx = with(density) { cellSize.toPx() }

        val gridWidth = cellSize * state.gridCols
        val gridHeight = cellSize * state.gridRows

        Box(
            modifier = Modifier
                .width(gridWidth)
                .height(gridHeight)
                .align(Alignment.Center),
        ) {
            state.cells.forEach { (pos, cell) ->
                key(cell.id) {
                    val targetX = cellSize * pos.col
                    val targetY = cellSize * pos.row
                    val animX by animateDpAsState(targetX, tween(220), label = "x")
                    val animY by animateDpAsState(targetY, tween(220), label = "y")
                    val isInvalid = pos in state.invalidFlash

                    DraggableTile(
                        cell = cell,
                        pos = pos,
                        isInvalid = isInvalid,
                        offsetX = animX,
                        offsetY = animY,
                        size = cellSize - gap,
                        cellPx = cellPx,
                        onSwipe = onSwipe,
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableTile(
    cell: com.mathcandy.game.model.Cell,
    pos: Pos,
    isInvalid: Boolean,
    offsetX: Dp,
    offsetY: Dp,
    size: Dp,
    cellPx: Float,
    onSwipe: (Pos, Direction) -> Unit,
) {
    var dragX by remember { mutableStateOf(0f) }
    var dragY by remember { mutableStateOf(0f) }
    val threshold = cellPx * 0.32f

    Box(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .size(size)
            .padding(2.dp)
            .pointerInput(pos) {
                detectDragGestures(
                    onDragStart = { dragX = 0f; dragY = 0f },
                    onDrag = { change, amount ->
                        change.consume()
                        dragX += amount.x
                        dragY += amount.y
                    },
                    onDragEnd = {
                        val dir = when {
                            abs(dragX) < threshold && abs(dragY) < threshold -> null
                            abs(dragX) > abs(dragY) -> if (dragX > 0) Direction.RIGHT else Direction.LEFT
                            else -> if (dragY > 0) Direction.DOWN else Direction.UP
                        }
                        dir?.let { onSwipe(pos, it) }
                    },
                )
            },
    ) {
        TileView(cell = cell, isInvalid = isInvalid)
    }
}
