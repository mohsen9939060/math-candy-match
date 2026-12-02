package com.mathcandy.game.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mathcandy.game.model.Cell
import com.mathcandy.game.ui.theme.CandyAmber
import com.mathcandy.game.ui.theme.CandyBad
import com.mathcandy.game.ui.theme.CandyPink
import com.mathcandy.game.ui.theme.CandyPurple
import com.mathcandy.game.ui.theme.CandyTeal

/** رنگ هر خانه بر اساس نوعش: اعداد زوج/فرد و عملگرها رنگ‌های متفاوتی دارند
 *  تا چشم بتواند الگوها را سریع‌تر تشخیص دهد (مثل رنگ‌های کندی‌کراش). */
private fun colorFor(cell: Cell): Color = when (cell) {
    is Cell.Number -> if (cell.value % 2 == 0) CandyTeal else CandyPink
    is Cell.Operator -> CandyAmber
    is Cell.Equals -> CandyPurple
}

private fun labelFor(cell: Cell): String = when (cell) {
    is Cell.Number -> toFarsiDigits(cell.value.toString())
    is Cell.Operator -> cell.symbol.symbol
    is Cell.Equals -> "="
}

fun toFarsiDigits(s: String): String {
    val fa = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return s.map { ch -> if (ch.isDigit()) fa[ch - '0'] else ch }.joinToString("")
}

@Composable
fun TileView(cell: Cell, isInvalid: Boolean, modifier: Modifier = Modifier) {
    val baseColor = colorFor(cell)
    val tint by animateColorAsState(if (isInvalid) CandyBad else baseColor, tween(160), label = "tileColor")
    val shape = if (cell is Cell.Operator || cell is Cell.Equals) RoundedCornerShape(28) else CircleShape

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tint, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = labelFor(cell),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
