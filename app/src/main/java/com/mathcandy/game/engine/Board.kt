package com.mathcandy.game.engine

import com.mathcandy.game.model.Cell
import com.mathcandy.game.model.CellKind
import com.mathcandy.game.model.LevelConfig
import com.mathcandy.game.model.Op
import com.mathcandy.game.model.kind
import com.mathcandy.game.model.randomCell
import kotlin.random.Random

/** مختصات یک خانه در تخته: سطر صفر بالاترین سطر است. */
data class Pos(val row: Int, val col: Int)

/**
 * تختهٔ بازی: یک آرایهٔ دوبعدی از خانه‌ها. این کلاس تغییرپذیر (mutable) است چون
 * موتور بازی آن را در جا به‌روزرسانی می‌کند؛ لایهٔ UI با snapshot/کپی از آن کار می‌کند.
 */
class Board(val rows: Int, val cols: Int) {
    private val grid: Array<Array<Cell?>> = Array(rows) { arrayOfNulls(cols) }

    operator fun get(p: Pos): Cell? = grid[p.row][p.col]
    operator fun set(p: Pos, cell: Cell?) { grid[p.row][p.col] = cell }

    fun inBounds(p: Pos) = p.row in 0 until rows && p.col in 0 until cols

    fun snapshot(): List<List<Cell?>> = grid.map { it.toList() }

    /** چهار همسایهٔ یک خانه (بالا، پایین، چپ، راست) که داخل تخته باشند. */
    fun neighbors(p: Pos): List<Pos> = listOf(
        Pos(p.row - 1, p.col), Pos(p.row + 1, p.col),
        Pos(p.row, p.col - 1), Pos(p.row, p.col + 1),
    ).filter { inBounds(it) }

    fun swap(a: Pos, b: Pos) {
        val tmp = this[a]
        this[a] = this[b]
        this[b] = tmp
    }

    /**
     * همهٔ پنجره‌های ۵تایی معتبر را به شکل «عدد، عملگر، عدد، مساوی، عدد» پیدا می‌کند
     * (هم به‌صورت افقی در سطرها، هم عمودی در ستون‌ها) که از نظر ریاضی هم درست باشند.
     * خروجی، مجموعهٔ تمام خانه‌های درگیر در هر معادلهٔ برنده است.
     */
    fun findMatches(): Set<Pos> {
        val matched = mutableSetOf<Pos>()

        fun checkWindow(cells: List<Pos>) {
            val values = cells.map { this[it] }
            if (values.any { it == null }) return
            val k = values.map { it!!.kind() }
            if (k != listOf(CellKind.NUMBER, CellKind.OPERATOR, CellKind.NUMBER, CellKind.EQUALS, CellKind.NUMBER)) return
            val a = (values[0] as Cell.Number).value
            val op = (values[1] as Cell.Operator).symbol
            val b = (values[2] as Cell.Number).value
            val c = (values[4] as Cell.Number).value
            if (op.apply(a, b) == c) matched.addAll(cells)
        }

        // سطرها (افقی)
        for (r in 0 until rows) {
            for (c in 0..cols - 5) {
                checkWindow((0 until 5).map { Pos(r, c + it) })
            }
        }
        // ستون‌ها (عمودی)
        for (c in 0 until cols) {
            for (r in 0..rows - 5) {
                checkWindow((0 until 5).map { Pos(r + it, c) })
            }
        }
        return matched
    }

    /** خانه‌های داده‌شده را خالی می‌کند، بقیهٔ هر ستون را به سمت پایین می‌لغزاند،
     * و خانه‌های خالیِ بالای هر ستون را با خانه‌های تصادفی جدید پر می‌کند. */
    fun clearGravityAndRefill(positions: Set<Pos>, config: LevelConfig, random: Random) {
        positions.forEach { this[it] = null }
        for (c in 0 until cols) {
            val remaining = (0 until rows).mapNotNull { r -> this[Pos(r, c)] }
            var writeRow = rows - 1
            for (cell in remaining.asReversed()) {
                this[Pos(writeRow, c)] = cell
                writeRow--
            }
            while (writeRow >= 0) {
                this[Pos(writeRow, c)] = randomCell(config.unlockedOps, config.maxNumber, random)
                writeRow--
            }
        }
    }

    /** آیا حداقل یک جابه‌جاییِ ممکن (بین دو همسایه) هست که معادله‌ای بسازد؟ */
    fun hasAnyPossibleMove(): Boolean {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p = Pos(r, c)
                for (n in neighbors(p)) {
                    if (n.row < p.row || (n.row == p.row && n.col < p.col)) continue // هر جفت را یک‌بار بررسی کن
                    swap(p, n)
                    val found = findMatches().isNotEmpty()
                    swap(p, n) // برگرداندن
                    if (found) return true
                }
            }
        }
        return false
    }

    companion object {
        /**
         * یک تختهٔ شروع می‌سازد که از قبل معادلهٔ آماده ندارد (تا بازیکن غافلگیر نشود)
         * اما حتماً حداقل یک حرکت ممکن در آن وجود دارد.
         */
        fun generate(config: LevelConfig, random: Random = Random): Board {
            repeat(40) { // چند بار تلاش کن؛ در عمل معمولاً بار اول موفق می‌شود
                val board = Board(config.gridRows, config.gridCols)
                for (r in 0 until config.gridRows) {
                    for (c in 0 until config.gridCols) {
                        board[Pos(r, c)] = randomCell(config.unlockedOps, config.maxNumber, random)
                    }
                }
                // اگر همان ابتدا معادله‌ای روی تخته هست، آن را پاک و جایگزین کن
                var guard = 0
                while (board.findMatches().isNotEmpty() && guard < 20) {
                    board.clearGravityAndRefill(board.findMatches(), config, random)
                    guard++
                }
                if (board.hasAnyPossibleMove()) return board
            }
            // اگر خیلی بدشانس بودیم، همان آخرین تخته را برمی‌گردانیم؛ عملاً تقریباً هرگز اینجا نمی‌رسیم.
            return Board(config.gridRows, config.gridCols).also { b ->
                for (r in 0 until config.gridRows) for (c in 0 until config.gridCols) {
                    b[Pos(r, c)] = randomCell(config.unlockedOps, config.maxNumber, random)
                }
            }
        }
    }
}
