package com.mathcandy.game.model

import kotlin.random.Random

/**
 * یک خانهٔ تختهٔ بازی. هر خانه یا یک عدد است، یا یک عملگر، یا علامت مساوی.
 * هر خانه یک شناسهٔ پایدار [id] دارد تا در Compose بتوانیم افتادن/جابه‌جایی آن را
 * با انیمیشن نرم دنبال کنیم، حتی وقتی محتوای خانه (مقدار/نوع) عوض می‌شود.
 */
sealed class Cell(val id: Long) {
    class Number(val value: Int, id: Long = nextId()) : Cell(id)
    class Operator(val symbol: Op, id: Long = nextId()) : Cell(id)
    class Equals(id: Long = nextId()) : Cell(id)

    companion object {
        private var counter = 0L
        fun nextId(): Long = counter++
    }
}

enum class Op(val symbol: String) {
    ADD("+"), SUB("−"), MUL("×"), DIV("÷");

    /** دو عملوند را طبق این عملگر حساب می‌کند؛ اگر تقسیم غیرصحیح یا بر صفر باشد null برمی‌گرداند. */
    fun apply(a: Int, b: Int): Int? = when (this) {
        ADD -> a + b
        SUB -> a - b
        MUL -> a * b
        DIV -> if (b != 0 && a % b == 0) a / b else null
    }
}

/** نوع انتزاعی یک خانه، برای تطبیق الگوی «عدد، عملگر، عدد، مساوی، عدد». */
enum class CellKind { NUMBER, OPERATOR, EQUALS }

fun Cell.kind(): CellKind = when (this) {
    is Cell.Number -> CellKind.NUMBER
    is Cell.Operator -> CellKind.OPERATOR
    is Cell.Equals -> CellKind.EQUALS
}

/**
 * یک خانهٔ تصادفیِ معتبر برای سطح فعلی می‌سازد، با توجه به عملگرهای باز‌شده
 * و بیشینهٔ بازهٔ عددی آن سطح.
 */
fun randomCell(unlockedOps: List<Op>, maxNumber: Int, random: Random = Random): Cell {
    // نسبت‌ها طوری تنظیم شده‌اند که تخته نه خیلی پر از عدد باشد نه خیلی پر از نماد،
    // و احتمال شکل‌گیری معادله در طول بازی معقول بماند.
    val roll = random.nextInt(100)
    return when {
        roll < 55 -> Cell.Number(random.nextInt(1, maxNumber + 1))
        roll < 85 -> Cell.Operator(unlockedOps[random.nextInt(unlockedOps.size)])
        else -> Cell.Equals()
    }
}
