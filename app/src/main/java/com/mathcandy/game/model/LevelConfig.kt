package com.mathcandy.game.model

/**
 * تنظیمات یک مرحله. بازی مراحل بی‌نهایت دارد: با افزایش شمارهٔ مرحله،
 * این مقادیر طبق فرمول‌های [forLevel] سخت‌تر می‌شوند، اما هرگز به‌طور ناگهانی
 * غیرقابل‌بازی نمی‌شوند (هر پارامتر یک سقف/کف منطقی دارد).
 */
data class LevelConfig(
    val level: Int,
    val scoreTarget: Int,
    val timeLimitMs: Long,
    val maxNumber: Int,
    val unlockedOps: List<Op>,
    val gridCols: Int,
    val gridRows: Int,
) {
    companion object {
        fun forLevel(level: Int): LevelConfig {
            // عملگرها یکی‌یکی باز می‌شوند تا بازیکن تازه‌کار غرق نشود.
            val ops = buildList {
                add(Op.ADD)
                if (level >= 2) add(Op.SUB)
                if (level >= 4) add(Op.MUL)
                if (level >= 6) add(Op.DIV)
            }

            // بازهٔ عددی: کم‌کم زیاد می‌شود اما بالای ۲۴ نمی‌رود تا خانه‌ها خوانا بمانند.
            val maxNumber = (6 + level * 2).coerceAtMost(24)

            // زمان هر مرحله: کم‌کم کوتاه‌تر می‌شود اما هیچ‌وقت از ۱۴ ثانیه کمتر نمی‌شود.
            val timeLimitMs = (32_000L - level * 900L).coerceAtLeast(14_000L)

            // امتیاز هدف: همیشه، حتی بعد از سقف بقیهٔ پارامترها، بالاتر می‌رود؛
            // همین است که مراحل را واقعاً «بی‌نهایت سخت‌تر» نگه می‌دارد.
            val scoreTarget = 120 + level * 55

            return LevelConfig(
                level = level,
                scoreTarget = scoreTarget,
                timeLimitMs = timeLimitMs,
                maxNumber = maxNumber,
                unlockedOps = ops,
                gridCols = 6,
                gridRows = 8,
            )
        }
    }
}
