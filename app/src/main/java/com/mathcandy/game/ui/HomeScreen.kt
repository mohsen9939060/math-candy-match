package com.mathcandy.game.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    highScore: Int,
    bestLevel: Int,
    soundOn: Boolean,
    onStart: () -> Unit,
    onToggleSound: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "شیرین‌حساب 🍬",
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "خانه‌ها را بکش تا معادله‌های درست بسازی — قبل از تمام‌شدن زمان!",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        Spacer(Modifier.height(36.dp))
        Button(
            onClick = onStart,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(0.7f).height(56.dp),
        ) {
            Text("شروع بازی", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            StatChip(label = "بهترین امتیاز", value = toFarsiDigits(highScore.toString()))
            StatChip(label = "بهترین مرحله", value = toFarsiDigits(bestLevel.toString()))
        }

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onToggleSound, shape = RoundedCornerShape(16.dp)) {
            Text(if (soundOn) "🔊 صدا روشن است" else "🔇 صدا خاموش است")
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
