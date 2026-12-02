package com.mathcandy.game.engine

import com.mathcandy.game.model.Direction
import com.mathcandy.game.model.LevelConfig
import kotlin.random.Random

/** نتیجهٔ یک تلاش برای کشیدن یک خانه. */
data class SwapOutcome(
    val valid: Boolean,
    /** چند «معادلهٔ زنجیره‌ای» پشت سر هم حل شد؛ برای امتیازدهی کامبو استفاده می‌شود. */
    val cascadeSteps: Int,
    val scoreGained: Int,
    val invalidPositions: List<Pos> = emptyList(),
)

/** امتیاز هر پنج‌تایی حل‌شده: پایه + جایزهٔ کامبو برای زنجیره‌های پیاپی. */
private fun scoreForCascade(matchedCells: Int, cascadeIndex: Int): Int {
    val equationsInThisStep = matchedCells / 5
    val comboBonus = (cascadeIndex - 1).coerceAtLeast(0) * 8
    return equationsInThisStep * (15 + comboBonus)
}

object GameEngine {

    /**
     * تلاش می‌کند خانهٔ [from] را در جهت [dir] جابه‌جا کند.
     * اگر این کار معادله‌ای بسازد، زنجیرهٔ ریزش را تا ته حل می‌کند و تخته را به‌روز می‌کند.
     * اگر معادله‌ای ساخته نشود، جابه‌جایی برگردانده می‌شود (نامعتبر).
     */
    fun attemptSwap(board: Board, from: Pos, dir: Direction, config: LevelConfig, random: Random = Random): SwapOutcome {
        val to = Pos(from.row + dir.dRow, from.col + dir.dCol)
        if (!board.inBounds(to)) return SwapOutcome(false, 0, 0, listOf(from))

        board.swap(from, to)
        var matches = board.findMatches()
        if (matches.isEmpty()) {
            board.swap(from, to) // برگردان
            return SwapOutcome(false, 0, 0, listOf(from, to))
        }

        var totalScore = 0
        var cascade = 0
        while (matches.isNotEmpty()) {
            cascade++
            totalScore += scoreForCascade(matches.size, cascade)
            board.clearGravityAndRefill(matches, config, random)
            matches = board.findMatches()
        }
        return SwapOutcome(true, cascade, totalScore)
    }

    /** اگر دیگر هیچ حرکت ممکنی روی تخته نیست، یک تختهٔ تازه برای همان سطح می‌سازد. */
    fun reshuffleIfStuck(board: Board, config: LevelConfig, random: Random = Random): Board {
        return if (board.hasAnyPossibleMove()) board else Board.generate(config, random)
    }
}
