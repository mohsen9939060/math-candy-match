package com.mathcandy.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * تولید‌کنندهٔ صداهای بازی به‌صورت کاملاً برنامه‌ای (موج سینوسی ساده با envelope نرم)،
 * دقیقاً مثل نسخهٔ وب که از Web Audio API استفاده می‌کرد. به این ترتیب پروژه به
 * هیچ فایل صوتی خارجی (mp3/wav) نیاز ندارد و حجم APK هم خیلی کوچک می‌ماند.
 *
 * هر صدا روی یک ترد اختصاصیِ تک‌نفره پخش می‌شود تا رابط کاربری هرگز معطل آن نشود.
 */
class SoundManager {
    private val sampleRate = 44100
    private val player = Executors.newSingleThreadExecutor()
    var enabled: Boolean = true

    private fun playTones(vararg tones: Tone) {
        if (!enabled) return
        player.submit {
            tones.forEach { playSingleTone(it) }
        }
    }

    private data class Tone(val freqHz: Double, val durationMs: Int, val volume: Double = 0.5, val delayMs: Int = 0)

    private fun playSingleTone(tone: Tone) {
        if (tone.delayMs > 0) Thread.sleep(tone.delayMs.toLong())
        val numSamples = (sampleRate * tone.durationMs / 1000.0).toInt()
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // envelope نرم: شروع و پایانِ ملایم تا صدا تیز/خراش‌دار نشود.
            val fadeIn = (t / 0.015).coerceAtMost(1.0)
            val fadeOut = exp(-4.0 * i / numSamples)
            val sample = sin(2.0 * PI * tone.freqHz * t) * tone.volume * fadeIn * fadeOut
            samples[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(tone.durationMs.toLong() + 20)
        track.release()
    }

    /** صدای ملایم و شاد برای حل‌شدن یک معادله. */
    fun playMatch(cascadeIndex: Int) {
        val pitchBoost = 1.0 + (cascadeIndex - 1) * 0.12 // کامبوی بالاتر = زنگ کمی زیرتر و شادتر
        playTones(
            Tone(523.25 * pitchBoost, 150, 0.35),
            Tone(783.99 * pitchBoost, 180, 0.3, delayMs = 70),
        )
    }

    /** صدای نرم و غیرآزاردهنده برای یک کشیدن نامعتبر (بدون معادله). */
    fun playInvalid() {
        playTones(Tone(180.0, 140, 0.18))
    }

    /** آرپژ کوتاه و پیروزمندانه برای رفتن به مرحلهٔ بعد. */
    fun playLevelUp() {
        playTones(
            Tone(392.0, 120, 0.3),
            Tone(523.25, 120, 0.3, delayMs = 110),
            Tone(659.25, 220, 0.32, delayMs = 220),
        )
    }

    /** صدای آرام و غمگینِ پایان بازی (نه تیز، نه آزاردهنده). */
    fun playGameOver() {
        playTones(
            Tone(392.0, 220, 0.28),
            Tone(329.63, 260, 0.25, delayMs = 180),
            Tone(261.63, 380, 0.22, delayMs = 360),
        )
    }

    fun release() {
        player.shutdown()
    }
}
