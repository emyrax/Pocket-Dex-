package com.example.domain.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.domain.model.AudioConfig
import com.example.domain.model.SynthMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCueType(val label: String) {
    BUY_BLIP("Buy Blip"),
    SELL_CHIME("Sell Chime"),
    DIAL_TICK("Dial Tick"),
    SIZE_STEP("Size Step"),
    WIN_FANFARE("Win Fanfare"),
    ALERT_BUZZ("Slippage Alert")
}

class SoundCueManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22_050

    @Volatile
    private var currentConfig: AudioConfig = AudioConfig()

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun updateConfig(config: AudioConfig) {
        currentConfig = config
    }

    fun playCue(cue: SoundCueType, overrideConfig: AudioConfig = currentConfig) {
        if (overrideConfig.hapticsEnabled) {
            triggerHaptic(cue)
        }
        if (!overrideConfig.masterEnabled) return

        val categoryVolume = when (cue) {
            SoundCueType.BUY_BLIP, SoundCueType.SELL_CHIME -> overrideConfig.tradeSfxVolume
            SoundCueType.DIAL_TICK, SoundCueType.SIZE_STEP -> overrideConfig.dialTickVolume
            SoundCueType.WIN_FANFARE, SoundCueType.ALERT_BUZZ -> overrideConfig.alertVolume
        }.coerceIn(0f, 1f)

        if (categoryVolume <= 0.01f) return

        scope.launch {
            val samples = synthesizeCue(cue, overrideConfig.synthMode, categoryVolume)
            playPcm(samples)
        }
    }

    private fun triggerHaptic(cue: SoundCueType) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (cue) {
                    SoundCueType.DIAL_TICK, SoundCueType.SIZE_STEP -> VibrationEffect.EFFECT_TICK
                    SoundCueType.BUY_BLIP, SoundCueType.SELL_CHIME -> VibrationEffect.EFFECT_CLICK
                    SoundCueType.WIN_FANFARE -> VibrationEffect.EFFECT_DOUBLE_CLICK
                    SoundCueType.ALERT_BUZZ -> VibrationEffect.EFFECT_HEAVY_CLICK
                }
                vib.vibrate(VibrationEffect.createPredefined(effectId))
            } else {
                val ms = when (cue) {
                    SoundCueType.DIAL_TICK, SoundCueType.SIZE_STEP -> 12L
                    SoundCueType.BUY_BLIP, SoundCueType.SELL_CHIME -> 24L
                    SoundCueType.WIN_FANFARE -> 45L
                    SoundCueType.ALERT_BUZZ -> 60L
                }
                @Suppress("DEPRECATION")
                vib.vibrate(ms)
            }
        } catch (_: Throwable) {
            // Safe fallback on emulators or devices without haptic actuator
        }
    }

    private fun synthesizeCue(
        cue: SoundCueType,
        mode: SynthMode,
        volume: Float
    ): ShortArray {
        val isRetro = mode == SynthMode.RETRO_8BIT
        return when (cue) {
            SoundCueType.BUY_BLIP -> concatNotes(
                listOf(
                    NoteSpec(523.25, 45, isRetro),
                    NoteSpec(659.25, 55, isRetro),
                    NoteSpec(783.99, 85, isRetro)
                ),
                volume
            )
            SoundCueType.SELL_CHIME -> concatNotes(
                listOf(
                    NoteSpec(698.46, 55, isRetro),
                    NoteSpec(587.33, 85, isRetro)
                ),
                volume
            )
            SoundCueType.DIAL_TICK -> concatNotes(
                listOf(NoteSpec(if (isRetro) 1180.0 else 940.0, 22, isRetro)),
                volume * 0.75f
            )
            SoundCueType.SIZE_STEP -> concatNotes(
                listOf(NoteSpec(if (isRetro) 880.0 else 720.0, 28, isRetro)),
                volume * 0.8f
            )
            SoundCueType.WIN_FANFARE -> concatNotes(
                listOf(
                    NoteSpec(523.25, 65, isRetro),
                    NoteSpec(659.25, 65, isRetro),
                    NoteSpec(783.99, 65, isRetro),
                    NoteSpec(1046.50, 140, isRetro)
                ),
                volume
            )
            SoundCueType.ALERT_BUZZ -> concatNotes(
                listOf(
                    NoteSpec(220.0, 75, true),
                    NoteSpec(185.0, 110, true)
                ),
                volume
            )
        }
    }

    private data class NoteSpec(
        val freqHz: Double,
        val durationMs: Int,
        val squareWave: Boolean
    )

    private fun concatNotes(notes: List<NoteSpec>, volume: Float): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (sampleRate * note.durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count.coerceAtLeast(1)
                val attack = (progress / 0.08).coerceIn(0.0, 1.0)
                val decay = exp(-3.8 * progress)
                val rawWave = if (note.squareWave) {
                    if (sin(2.0 * PI * note.freqHz * t) >= 0.0) 0.72 else -0.72
                } else {
                    sin(2.0 * PI * note.freqHz * t)
                }
                val sample = (rawWave * attack * decay * volume * 0.45 * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
                if (offset + i < buffer.size) {
                    buffer[offset + i] = sample
                }
            }
            offset += count
        }
        return buffer
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val byteCount = samples.size * 2
            val bufferSize = maxOf(minBuf, byteCount)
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
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 60L
            Thread.sleep(durationMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe fallback if audio device is unavailable
        }
    }
}
