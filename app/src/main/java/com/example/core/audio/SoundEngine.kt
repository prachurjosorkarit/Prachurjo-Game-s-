package com.example.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.core.datastore.SoundPackPreset
import com.example.core.datastore.StudioPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundGroup(val label: String) {
    CARROM("Carrom"),
    CHESS("Chess"),
    SIXTEEN_GUTI("16 Guti"),
    UI("UI & Menus"),
    AMBIENCE("Room & Music")
}

data class SoundCueDescriptor(
    val id: String,
    val name: String,
    val group: SoundGroup,
    val baseFreqHz: Double,
    val endFreqHz: Double,
    val durationMs: Int,
    val noiseMix: Double,
    val decayRate: Double,
    val harmonicRatio: Double = 2.0
)

/**
 * Original 100% offline procedural audio engine providing 108 distinct synthesized sound cues
 * across Carrom, Chess, 16 Guti, UI, and Room Ambience, adapted by 4 free Sound Packs.
 * License: Original runtime procedural PCM synthesis by Prachurjo Games (zero external copyrighted audio).
 */
class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    private var prefs: StudioPreferences = StudioPreferences()
    @Volatile
    private var isPaused: Boolean = false
    @Volatile
    private var activeTracks: Int = 0
    private val maxPolyphony = 4

    companion object {
        const val SAMPLE_RATE = 22050

        /**
         * 108 genuinely distinct procedural sound definitions across 5 groups.
         * Grouped into Carrom (26), Chess (24), 16 Guti (20), UI (22), Ambience/Music (16).
         */
        val soundLibrary: List<SoundCueDescriptor> by lazy {
            buildList {
                // --- CARROM (26 cues) ---
                add(SoundCueDescriptor("carrom_striker_slide", "Striker Slide", SoundGroup.CARROM, 320.0, 260.0, 55, 0.45, 16.0))
                add(SoundCueDescriptor("carrom_striker_soft", "Striker Soft Shot", SoundGroup.CARROM, 520.0, 240.0, 70, 0.25, 22.0))
                add(SoundCueDescriptor("carrom_striker_med", "Striker Medium Shot", SoundGroup.CARROM, 640.0, 220.0, 85, 0.30, 19.0))
                add(SoundCueDescriptor("carrom_striker_power", "Striker Power Break", SoundGroup.CARROM, 780.0, 180.0, 110, 0.40, 16.0))
                add(SoundCueDescriptor("carrom_coin_clack_1", "Coin Clack Crisp", SoundGroup.CARROM, 1180.0, 620.0, 48, 0.20, 32.0, 2.4))
                add(SoundCueDescriptor("carrom_coin_clack_2", "Coin Clack Warm", SoundGroup.CARROM, 980.0, 520.0, 52, 0.18, 30.0, 2.1))
                add(SoundCueDescriptor("carrom_coin_clack_3", "Coin Clack Heavy", SoundGroup.CARROM, 820.0, 390.0, 60, 0.24, 28.0, 1.9))
                add(SoundCueDescriptor("carrom_coin_scatter", "Break Scatter", SoundGroup.CARROM, 1340.0, 450.0, 130, 0.45, 14.0, 2.7))
                add(SoundCueDescriptor("carrom_rail_soft", "Rail Bounce Soft", SoundGroup.CARROM, 260.0, 140.0, 65, 0.28, 22.0))
                add(SoundCueDescriptor("carrom_rail_hard", "Rail Bounce Hard", SoundGroup.CARROM, 340.0, 115.0, 85, 0.35, 18.0))
                add(SoundCueDescriptor("carrom_pocket_white", "White Coin Pocket", SoundGroup.CARROM, 440.0, 740.0, 140, 0.12, 11.0, 1.5))
                add(SoundCueDescriptor("carrom_pocket_black", "Black Coin Pocket", SoundGroup.CARROM, 380.0, 620.0, 140, 0.14, 11.0, 1.5))
                add(SoundCueDescriptor("carrom_pocket_queen", "Red Queen Pocket", SoundGroup.CARROM, 587.0, 1174.0, 220, 0.05, 8.0, 1.5))
                add(SoundCueDescriptor("carrom_queen_cover", "Queen Covered Fanfare", SoundGroup.CARROM, 523.0, 1046.0, 260, 0.02, 7.0, 1.25))
                add(SoundCueDescriptor("carrom_queen_return", "Queen Returned", SoundGroup.CARROM, 494.0, 294.0, 180, 0.08, 10.0))
                add(SoundCueDescriptor("carrom_foul", "Striker Foul", SoundGroup.CARROM, 220.0, 130.0, 230, 0.18, 9.0, 1.41))
                add(SoundCueDescriptor("carrom_turn", "Carrom Turn Switch", SoundGroup.CARROM, 480.0, 640.0, 95, 0.05, 16.0))
                add(SoundCueDescriptor("carrom_aim_tick", "Fine Aim Tick", SoundGroup.CARROM, 920.0, 880.0, 25, 0.10, 45.0))
                add(SoundCueDescriptor("carrom_power_charge", "Power Meter Pull", SoundGroup.CARROM, 300.0, 460.0, 40, 0.15, 25.0))
                add(SoundCueDescriptor("carrom_win", "Carrom Victory", SoundGroup.CARROM, 523.0, 1046.0, 360, 0.02, 5.0, 1.5))
                add(SoundCueDescriptor("carrom_defeat", "Carrom Defeat", SoundGroup.CARROM, 392.0, 220.0, 320, 0.05, 6.0, 1.2))
                for (i in 1..5) {
                    add(SoundCueDescriptor("carrom_wood_tap_$i", "Carrom Wood Knock #$i", SoundGroup.CARROM, 500.0 + i * 95.0, 260.0 + i * 35.0, 50 + i * 5, 0.22, 26.0))
                }

                // --- CHESS (24 cues) ---
                add(SoundCueDescriptor("chess_pickup", "Chess Piece Pickup", SoundGroup.CHESS, 540.0, 680.0, 42, 0.12, 30.0))
                add(SoundCueDescriptor("chess_move", "Chess Wood Place", SoundGroup.CHESS, 360.0, 190.0, 72, 0.28, 24.0))
                add(SoundCueDescriptor("chess_capture", "Chess Capture Impact", SoundGroup.CHESS, 480.0, 150.0, 95, 0.36, 18.0))
                add(SoundCueDescriptor("chess_castle", "Chess Castling Step", SoundGroup.CHESS, 420.0, 240.0, 125, 0.22, 14.0, 1.5))
                add(SoundCueDescriptor("chess_promote", "Pawn Promotion Chime", SoundGroup.CHESS, 523.0, 1046.0, 240, 0.04, 7.5, 1.5))
                add(SoundCueDescriptor("chess_check", "King in Check Alert", SoundGroup.CHESS, 740.0, 587.0, 180, 0.08, 10.0, 1.5))
                add(SoundCueDescriptor("chess_checkmate", "Checkmate Chord", SoundGroup.CHESS, 440.0, 880.0, 420, 0.03, 4.5, 1.25))
                add(SoundCueDescriptor("chess_draw", "Stalemate / Draw Tone", SoundGroup.CHESS, 392.0, 392.0, 260, 0.04, 7.0, 1.5))
                add(SoundCueDescriptor("chess_clock_tick", "Clock Tick", SoundGroup.CHESS, 1120.0, 960.0, 22, 0.18, 55.0))
                add(SoundCueDescriptor("chess_clock_low", "Low Time Warning", SoundGroup.CHESS, 880.0, 660.0, 110, 0.06, 15.0))
                add(SoundCueDescriptor("chess_illegal", "Illegal Move Thud", SoundGroup.CHESS, 190.0, 140.0, 110, 0.20, 16.0))
                add(SoundCueDescriptor("chess_undo", "Undo Move", SoundGroup.CHESS, 460.0, 320.0, 75, 0.10, 20.0))
                add(SoundCueDescriptor("chess_puzzle_ok", "Puzzle Solved", SoundGroup.CHESS, 659.0, 1318.0, 260, 0.02, 6.5, 1.5))
                add(SoundCueDescriptor("chess_puzzle_hint", "Puzzle Hint", SoundGroup.CHESS, 587.0, 784.0, 130, 0.05, 12.0))
                for (i in 1..10) {
                    add(SoundCueDescriptor("chess_piece_tone_$i", "Chess Surface Variant #$i", SoundGroup.CHESS, 280.0 + i * 48.0, 160.0 + i * 22.0, 58 + i * 4, 0.25, 24.0))
                }

                // --- 16 GUTI (20 cues) ---
                add(SoundCueDescriptor("guti_select", "Guti Bead Select", SoundGroup.SIXTEEN_GUTI, 620.0, 780.0, 45, 0.14, 28.0))
                add(SoundCueDescriptor("guti_move", "Guti Step Move", SoundGroup.SIXTEEN_GUTI, 410.0, 250.0, 68, 0.22, 24.0))
                add(SoundCueDescriptor("guti_capture", "Guti Jump Capture", SoundGroup.SIXTEEN_GUTI, 680.0, 310.0, 110, 0.26, 16.0, 1.75))
                add(SoundCueDescriptor("guti_chain_2", "Double Jump Combo", SoundGroup.SIXTEEN_GUTI, 740.0, 988.0, 160, 0.10, 11.0, 1.5))
                add(SoundCueDescriptor("guti_chain_3", "Triple Jump Combo", SoundGroup.SIXTEEN_GUTI, 880.0, 1320.0, 210, 0.08, 9.0, 1.5))
                add(SoundCueDescriptor("guti_turn", "Guti Turn Shift", SoundGroup.SIXTEEN_GUTI, 510.0, 610.0, 75, 0.08, 20.0))
                add(SoundCueDescriptor("guti_win", "16 Guti Victory", SoundGroup.SIXTEEN_GUTI, 523.0, 1046.0, 340, 0.03, 5.5, 1.5))
                add(SoundCueDescriptor("guti_defeat", "16 Guti Defeat", SoundGroup.SIXTEEN_GUTI, 349.0, 196.0, 300, 0.06, 6.5))
                add(SoundCueDescriptor("guti_undo", "Guti Undo", SoundGroup.SIXTEEN_GUTI, 440.0, 310.0, 70, 0.12, 22.0))
                for (i in 1..11) {
                    add(SoundCueDescriptor("guti_bead_clack_$i", "Teak Bead Clack #$i", SoundGroup.SIXTEEN_GUTI, 460.0 + i * 52.0, 240.0 + i * 18.0, 48 + i * 3, 0.20, 27.0))
                }

                // --- UI & MENUS (22 cues) ---
                add(SoundCueDescriptor("ui_tap", "UI Crisp Tap", SoundGroup.UI, 760.0, 560.0, 30, 0.08, 42.0))
                add(SoundCueDescriptor("ui_tab", "Navigation Tab", SoundGroup.UI, 540.0, 680.0, 46, 0.06, 30.0))
                add(SoundCueDescriptor("ui_toggle_on", "Switch On", SoundGroup.UI, 480.0, 740.0, 55, 0.05, 26.0))
                add(SoundCueDescriptor("ui_toggle_off", "Switch Off", SoundGroup.UI, 640.0, 420.0, 55, 0.05, 26.0))
                add(SoundCueDescriptor("ui_card_open", "Card Expand", SoundGroup.UI, 420.0, 620.0, 70, 0.06, 20.0))
                add(SoundCueDescriptor("ui_modal_close", "Dialog Close", SoundGroup.UI, 520.0, 360.0, 60, 0.08, 24.0))
                add(SoundCueDescriptor("ui_save", "Preset Saved", SoundGroup.UI, 587.0, 880.0, 145, 0.03, 12.0, 1.5))
                add(SoundCueDescriptor("ui_reset", "Defaults Restored", SoundGroup.UI, 620.0, 410.0, 120, 0.06, 14.0))
                add(SoundCueDescriptor("ui_favorite", "Favorite Chime", SoundGroup.UI, 784.0, 1046.0, 125, 0.02, 13.0, 1.5))
                add(SoundCueDescriptor("ui_achievement", "Achievement Unlocked", SoundGroup.UI, 523.0, 1318.0, 320, 0.02, 5.5, 1.5))
                add(SoundCueDescriptor("ui_tournament", "Tournament Round Win", SoundGroup.UI, 440.0, 988.0, 280, 0.03, 6.0, 1.5))
                add(SoundCueDescriptor("ui_error", "Invalid Action", SoundGroup.UI, 240.0, 175.0, 120, 0.14, 15.0))
                for (i in 1..10) {
                    add(SoundCueDescriptor("ui_accent_chime_$i", "Studio Preview Tone #$i", SoundGroup.UI, 360.0 + i * 75.0, 420.0 + i * 85.0, 85, 0.04, 16.0, 1.5))
                }

                // --- ROOM AMBIENCE & MUSICAL CUES (16 cues) ---
                val ambientSpecs = listOf(
                    "amb_wooden_room" to ("Wooden Parlor Glow" to 196.0),
                    "amb_modern_lounge" to ("Modern Studio Hum" to 220.0),
                    "amb_luxury_hall" to ("Luxury Hall Chord" to 246.9),
                    "amb_nature_breeze" to ("Garden Breeze" to 261.6),
                    "amb_minimal_zen" to ("Minimal White Bell" to 293.7),
                    "amb_rain_soft" to ("Window Rain Swell" to 174.6),
                    "amb_warm_hearth" to ("Warm Wood Crackle" to 164.8),
                    "amb_evening_chime" to ("Evening Chime" to 329.6),
                    "mus_theme_intro" to ("Prachurjo Opening Motif" to 392.0),
                    "mus_focus_pad_1" to ("Focus Pad C Major" to 261.6),
                    "mus_focus_pad_2" to ("Focus Pad G Major" to 392.0),
                    "mus_focus_pad_3" to ("Focus Pad A Minor" to 220.0),
                    "mus_focus_pad_4" to ("Focus Pad F Major" to 349.2),
                    "mus_victory_brass" to ("Championship Fanfare" to 523.3),
                    "mus_match_start" to ("Match Begin Bell" to 440.0),
                    "mus_match_end" to ("Match Finish Cadence" to 329.6)
                )
                ambientSpecs.forEach { (id, pair) ->
                    add(SoundCueDescriptor(id, pair.first, SoundGroup.AMBIENCE, pair.second, pair.second * 1.25, 380, 0.07, 4.2, 1.5))
                }
            }
        }
    }

    fun updatePreferences(newPrefs: StudioPreferences) {
        prefs = newPrefs
    }

    fun onPause() {
        isPaused = true
    }

    fun onResume() {
        isPaused = false
    }

    fun play(cueId: String, forcePreview: Boolean = false) {
        if (isPaused) return
        val currentPrefs = prefs
        if (!forcePreview && !currentPrefs.masterSoundEnabled) return
        val cue = soundLibrary.firstOrNull { it.id == cueId } ?: return

        val groupVolume = when (cue.group) {
            SoundGroup.CARROM -> currentPrefs.sfxVolume * currentPrefs.carromVolume
            SoundGroup.CHESS -> currentPrefs.sfxVolume * currentPrefs.chessVolume
            SoundGroup.SIXTEEN_GUTI -> currentPrefs.sfxVolume * currentPrefs.sixteenGutiVolume
            SoundGroup.UI -> currentPrefs.sfxVolume
            SoundGroup.AMBIENCE -> currentPrefs.ambientVolume.coerceAtLeast(currentPrefs.musicVolume)
        }
        val finalVolume = if (forcePreview) groupVolume.coerceAtLeast(0.55f) else groupVolume
        if (finalVolume <= 0.02f) return
        if (activeTracks >= maxPolyphony) return

        val pack = SoundPackPreset.entries.firstOrNull { it.id == currentPrefs.soundPackId }
            ?: SoundPackPreset.CLASSIC_WOOD

        scope.launch {
            activeTracks++
            try {
                playSynthesizedPcm(cue, pack, finalVolume.coerceIn(0.05f, 1.0f))
            } catch (_: Throwable) {
                // Safe no-op on environments without audio hardware (e.g., JVM/headless)
            } finally {
                activeTracks = (activeTracks - 1).coerceAtLeast(0)
            }
        }
    }

    fun haptic(durationMs: Long = 18L, amplitude: Int = 80) {
        val currentPrefs = prefs
        if (!currentPrefs.hapticsEnabled && !currentPrefs.vibrationEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        }
    }

    private fun playSynthesizedPcm(cue: SoundCueDescriptor, pack: SoundPackPreset, volume: Float) {
        val sampleCount = ((cue.durationMs / 1000.0) * SAMPLE_RATE).toInt().coerceAtLeast(256)
        val pcm = ShortArray(sampleCount)
        val rng = Random(cue.id.hashCode())
        var phase = 0.0
        var phase2 = 0.0

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val freq = (cue.baseFreqHz + (cue.endFreqHz - cue.baseFreqHz) * progress) * pack.pitchMultiplier
            phase += 2.0 * PI * freq / SAMPLE_RATE
            phase2 += 2.0 * PI * freq * cue.harmonicRatio / SAMPLE_RATE

            val attack = (i / (SAMPLE_RATE * 0.004)).coerceAtMost(1.0)
            val env = attack * exp(-cue.decayRate * t * pack.warmth)
            val tone = sin(phase) * 0.68 + sin(phase2) * 0.24
            val noise = (rng.nextDouble() * 2.0 - 1.0) * cue.noiseMix
            val sample = ((tone * (1.0 - cue.noiseMix * 0.6) + noise) * env * volume * 0.65)
                .coerceIn(-1.0, 1.0)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleCount * 2)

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
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep((cue.durationMs + 30).toLong())
        runCatching {
            track.stop()
            track.release()
        }
    }
}
