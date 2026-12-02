package com.example.carrom.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% offline procedural PCM acoustic audio synthesizer + haptic engine for Carrom Pro.
 * Synthesizes realistic wooden carrom coin clacks, power-break cracks, hardwood rail thuds,
 * pocket net drops, Queen fanfares, wheel spin ticks, upgrade chimes, slow-mo whooshes,
 * and victory chords — with real-time master volume control and zero external asset bloat.
 */
class CarromSoundEngine(private val context: Context) {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastClackMs = 0L
    private var lastWallMs = 0L
    private var lastTickMs = 0L

    @Volatile
    var masterVolume: Float = 0.85f

    private val woodClackPcm: ShortArray by lazy { synthesizeWoodClack(baseHz = 1240.0, durationMs = 58, brightness = 0.42) }
    private val powerBreakPcm: ShortArray by lazy { synthesizePowerBreak() }
    private val railThudPcm: ShortArray by lazy { synthesizeWoodClack(baseHz = 390.0, durationMs = 74, brightness = 0.24) }
    private val pocketDropPcm: ShortArray by lazy { synthesizePocketDrop() }
    private val queenFanfarePcm: ShortArray by lazy { synthesizeChime(doubleArrayOf(659.3, 880.0, 1174.7, 1318.5), durationMs = 310) }
    private val foulBuzzPcm: ShortArray by lazy { synthesizeTone(freqHz = 165.0, durationMs = 190) }
    private val victoryChordPcm: ShortArray by lazy { synthesizeChime(doubleArrayOf(523.3, 659.3, 784.0, 1046.5, 1318.5), durationMs = 420) }
    private val spinTickPcm: ShortArray by lazy { synthesizeWoodClack(baseHz = 1820.0, durationMs = 24, brightness = 0.55) }
    private val upgradeChimePcm: ShortArray by lazy { synthesizeChime(doubleArrayOf(587.3, 784.0, 1046.5, 1568.0), durationMs = 340) }
    private val slowMoWhooshPcm: ShortArray by lazy { synthesizeSlowMoWhoosh() }

    fun playPieceCollision(
        intensity: Float,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        volume: Float = masterVolume,
    ) {
        val now = System.currentTimeMillis()
        if (now - lastClackMs < 36L) return
        lastClackMs = now

        val gain = (intensity * 0.78f * volume).coerceIn(0f, 1f)
        if (soundEnabled && gain > 0.02f) {
            val sample = if (intensity > 0.84f) powerBreakPcm else woodClackPcm
            playPcm(sample, gain)
        }
        if (hapticsEnabled && intensity > 0.36f) {
            val duration = (9 + (intensity * 18).toInt()).coerceIn(9, 28).toLong()
            val amp = (65 + (intensity * 180).toInt()).coerceIn(60, 255)
            vibrateEffect(duration, amp)
        }
    }

    fun playPowerBreak(soundEnabled: Boolean, hapticsEnabled: Boolean, volume: Float = masterVolume) {
        val gain = (0.95f * volume).coerceIn(0f, 1f)
        if (soundEnabled && gain > 0.02f) playPcm(powerBreakPcm, gain)
        if (hapticsEnabled) vibrateEffect(34L, 245)
    }

    fun playWallBounce(intensity: Float, soundEnabled: Boolean, volume: Float = masterVolume) {
        val now = System.currentTimeMillis()
        if (now - lastWallMs < 50L) return
        lastWallMs = now

        val gain = (intensity * 0.62f * volume).coerceIn(0f, 0.9f)
        if (soundEnabled && gain > 0.02f) {
            playPcm(railThudPcm, gain)
        }
    }

    fun playPocketDrop(
        isQueen: Boolean,
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        volume: Float = masterVolume,
    ) {
        val gain = (0.88f * volume).coerceIn(0f, 1f)
        if (soundEnabled && gain > 0.02f) {
            playPcm(if (isQueen) queenFanfarePcm else pocketDropPcm, gain)
        }
        if (hapticsEnabled) vibrateEffect(if (isQueen) 36L else 22L, if (isQueen) 235 else 160)
    }

    fun playFoul(soundEnabled: Boolean, hapticsEnabled: Boolean, volume: Float = masterVolume) {
        val gain = (0.78f * volume).coerceIn(0f, 1f)
        if (soundEnabled && gain > 0.02f) playPcm(foulBuzzPcm, gain)
        if (hapticsEnabled) vibrateEffect(46L, 210)
    }

    fun playVictory(soundEnabled: Boolean, hapticsEnabled: Boolean, volume: Float = masterVolume) {
        val gain = (0.92f * volume).coerceIn(0f, 1f)
        if (soundEnabled && gain > 0.02f) playPcm(victoryChordPcm, gain)
        if (hapticsEnabled) vibrateEffect(52L, 230)
    }

    fun playUpgradeOrJackpot(soundEnabled: Boolean, hapticsEnabled: Boolean, volume: Float = masterVolume) {
        val gain = (0.90f * volume).coerceIn(0f, 1f)
        if (soundEnabled && gain > 0.02f) playPcm(upgradeChimePcm, gain)
        if (hapticsEnabled) vibrateEffect(40L, 220)
    }

    fun playSpinTick(soundEnabled: Boolean, hapticsEnabled: Boolean, volume: Float = masterVolume) {
        val now = System.currentTimeMillis()
        if (now - lastTickMs < 42L) return
        lastTickMs = now
        val gain = (0.52f * volume).coerceIn(0f, 0.8f)
        if (soundEnabled && gain > 0.02f) playPcm(spinTickPcm, gain)
        if (hapticsEnabled) vibrateEffect(8L, 110)
    }

    fun playSlowMoWhoosh(soundEnabled: Boolean, volume: Float = masterVolume) {
        val gain = (0.65f * volume).coerceIn(0f, 0.85f)
        if (soundEnabled && gain > 0.02f) playPcm(slowMoWhooshPcm, gain)
    }

    fun playUiTick(hapticsEnabled: Boolean) {
        if (hapticsEnabled) vibrateEffect(8L, 95)
    }

    fun release() {
        scope.cancel()
    }

    private fun playPcm(samples: ShortArray, volume: Float) {
        scope.launch {
            runCatching {
                val scaled = ShortArray(samples.size) { i ->
                    (samples[i] * volume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(scaled.size * 2)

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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(scaled, 0, scaled.size)
                track.play()
                val sleepMs = ((scaled.size * 1000L) / sampleRate) + 40L
                delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun vibrateEffect(ms: Long, amplitude: Int) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val safeAmp = if (vibrator.hasAmplitudeControl()) {
                        amplitude.coerceIn(1, 255)
                    } else {
                        VibrationEffect.DEFAULT_AMPLITUDE
                    }
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, safeAmp))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
            }
        }
    }

    private fun synthesizeWoodClack(baseHz: Double, durationMs: Int, brightness: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val rand = Random(42)
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 88.0)
            val body = sin(2.0 * PI * baseHz * t) * 0.50 +
                sin(2.0 * PI * (baseHz * 2.14) * t) * 0.28 +
                sin(2.0 * PI * (baseHz * 3.41) * t) * (0.14 * brightness)
            val transientNoise = (rand.nextDouble() * 2.0 - 1.0) * exp(-t * 230.0) * brightness
            ((body + transientNoise) * env * 27000.0).toInt().coerceIn(-32000, 32000).toShort()
        }
    }

    private fun synthesizePowerBreak(): ShortArray {
        val count = (sampleRate * 115) / 1000
        val rand = Random(108)
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val punch = sin(2.0 * PI * 210.0 * t) * exp(-t * 44.0) * 0.55
            val clack1 = sin(2.0 * PI * 1380.0 * t) * exp(-t * 95.0) * 0.42
            val scatter = if (t > 0.018) {
                sin(2.0 * PI * 1720.0 * (t - 0.018)) * exp(-(t - 0.018) * 70.0) * 0.30
            } else 0.0
            val crackNoise = (rand.nextDouble() * 2.0 - 1.0) * exp(-t * 145.0) * 0.46
            ((punch + clack1 + scatter + crackNoise) * 29000.0).toInt().coerceIn(-32000, 32000).toShort()
        }
    }

    private fun synthesizePocketDrop(): ShortArray {
        val count = (sampleRate * 185) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            // Wooden pocket rim rattle + bright rewarding chime
            val rim = sin(2.0 * PI * 540.0 * t) * exp(-t * 68.0) * 0.45
            val chimeA = if (t > 0.025) sin(2.0 * PI * 659.3 * (t - 0.025)) * exp(-(t - 0.025) * 14.0) * 0.48 else 0.0
            val chimeB = if (t > 0.075) sin(2.0 * PI * 987.8 * (t - 0.075)) * exp(-(t - 0.075) * 13.0) * 0.46 else 0.0
            ((rim + chimeA + chimeB) * 24000.0).toInt().coerceIn(-32000, 32000).toShort()
        }
    }

    private fun synthesizeSlowMoWhoosh(): ShortArray {
        val count = (sampleRate * 240) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val freq = 260.0 - (t * 650.0).coerceAtMost(170.0)
            val env = sin(PI * (i.toDouble() / count.toDouble())) * exp(-t * 3.5)
            val wave = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * (freq * 0.5) * t) * 0.28
            (wave * env * 22000.0).toInt().coerceIn(-32000, 32000).toShort()
        }
    }

    private fun synthesizeChime(freqs: DoubleArray, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val stepLen = (count / freqs.size.coerceAtLeast(1)).coerceAtLeast(1)
        return ShortArray(count) { i ->
            val noteIdx = (i / stepLen).coerceAtMost(freqs.lastIndex)
            val localT = (i - noteIdx * stepLen).toDouble() / sampleRate
            val env = exp(-localT * 10.5)
            val f = freqs[noteIdx]
            val wave = sin(2.0 * PI * f * localT) * 0.65 + sin(2.0 * PI * f * 2.0 * localT) * 0.22
            (wave * env * 22000.0).toInt().coerceIn(-32000, 32000).toShort()
        }
    }

    private fun synthesizeTone(freqHz: Double, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 14.0)
            val wave = sin(2.0 * PI * freqHz * t) * 0.7 + sin(2.0 * PI * (freqHz * 0.75) * t) * 0.3
            (wave * env * 22000.0).toInt().coerceIn(-32000, 32000).toShort()
        }
    }
}
