package com.example.audio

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
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Pure Kotlin procedural audio synthesizer for ArrowMind.
 * Generates warm tactile SFX tones and a soothing ambient harmonic loop
 * completely offline with zero external audio asset bloat.
 */
class SoundEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true
    @Volatile var sfxVolume: Float = 0.85f
    @Volatile var musicVolume: Float = 0.45f
    @Volatile private var isForeground: Boolean = true

    private val sampleRate = 22050

    fun configure(
        sfxEnabled: Boolean,
        musicEnabled: Boolean,
        vibrationEnabled: Boolean,
        sfxVolume: Float,
        musicVolume: Float,
    ) {
        this.sfxEnabled = sfxEnabled
        this.musicEnabled = musicEnabled
        this.vibrationEnabled = vibrationEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)
        this.musicVolume = musicVolume.coerceIn(0f, 1f)
        updateMusicState()
    }

    fun onForegroundChanged(foreground: Boolean) {
        isForeground = foreground
        updateMusicState()
    }

    private fun updateMusicState() {
        val shouldPlay = isForeground && musicEnabled && musicVolume > 0.01f
        if (shouldPlay) {
            if (musicJob?.isActive != true) {
                startAmbientMusic()
            }
        } else {
            stopAmbientMusic()
        }
    }

    private fun startAmbientMusic() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val chordProgression = listOf(
                doubleArrayOf(261.63, 329.63, 392.00), // Cmaj
                doubleArrayOf(220.00, 261.63, 329.63), // Am
                doubleArrayOf(174.61, 220.00, 261.63), // Fmaj
                doubleArrayOf(196.00, 246.94, 293.66), // G
            )
            var chordIndex = 0
            val durationSec = 3.2
            val samplesPerChord = (sampleRate * durationSec).toInt()
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(samplesPerChord * 2)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            musicTrack = track
            try {
                track.play()
                val pcm = ShortArray(samplesPerChord)
                while (isActive && musicEnabled && isForeground) {
                    val chord = chordProgression[chordIndex % chordProgression.size]
                    val vol = musicVolume * 0.14f
                    for (i in 0 until samplesPerChord) {
                        val t = i.toDouble() / sampleRate
                        val norm = i.toDouble() / samplesPerChord
                        // Smooth fade-in and fade-out envelope per pad chord
                        val env = sin(PI * norm).coerceIn(0.0, 1.0)
                        var sum = 0.0
                        for (freq in chord) {
                            sum += sin(2.0 * PI * freq * t)
                            sum += 0.25 * sin(2.0 * PI * (freq * 2.0) * t)
                        }
                        val sample = (sum / (chord.size * 1.25)) * env * vol * Short.MAX_VALUE
                        pcm[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    track.write(pcm, 0, pcm.size)
                    chordIndex++
                    delay(40)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Throwable) {
                }
                if (musicTrack === track) musicTrack = null
            }
        }
    }

    private fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
        try {
            musicTrack?.pause()
            musicTrack?.flush()
            musicTrack?.release()
        } catch (_: Throwable) {
        }
        musicTrack = null
    }

    fun playButtonClick() {
        vibrate(14)
        playToneSequence(listOf(ToneNote(587.33, 45, 0.22f)))
    }

    fun playArrowLaunch(combo: Int) {
        vibrate(18)
        val scale = listOf(523.25, 587.33, 659.25, 783.99, 880.0, 987.77, 1046.5)
        val base = scale[(combo.coerceAtLeast(1) - 1) % scale.size]
        playToneSequence(
            listOf(
                ToneNote(base, 70, 0.28f),
                ToneNote(base * 1.25, 110, 0.22f),
            ),
            sweep = true,
        )
    }

    fun playBlocked() {
        vibrate(42)
        playToneSequence(
            listOf(
                ToneNote(175.0, 65, 0.30f),
                ToneNote(130.0, 95, 0.26f),
            ),
        )
    }

    fun playHint() {
        vibrate(20)
        playToneSequence(
            listOf(
                ToneNote(659.25, 90, 0.25f),
                ToneNote(880.0, 120, 0.28f),
            ),
        )
    }

    fun playCoin() {
        vibrate(16)
        playToneSequence(
            listOf(
                ToneNote(987.77, 65, 0.24f),
                ToneNote(1318.51, 140, 0.28f),
            ),
        )
    }

    fun playLevelComplete() {
        vibrate(35)
        playToneSequence(
            listOf(
                ToneNote(523.25, 100, 0.28f),
                ToneNote(659.25, 100, 0.28f),
                ToneNote(783.99, 110, 0.30f),
                ToneNote(1046.5, 280, 0.34f),
            ),
        )
    }

    fun playAchievement() {
        vibrate(45)
        playToneSequence(
            listOf(
                ToneNote(587.33, 85, 0.28f),
                ToneNote(880.0, 95, 0.30f),
                ToneNote(1174.66, 220, 0.34f),
            ),
        )
    }

    fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private data class ToneNote(val freqHz: Double, val durationMs: Int, val gain: Float)

    private fun playToneSequence(notes: List<ToneNote>, sweep: Boolean = false) {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            val totalSamples = notes.sumOf { (sampleRate * (it.durationMs / 1000.0)).toInt() }
            if (totalSamples <= 0) return@launch
            val pcm = ShortArray(totalSamples)
            var offset = 0
            for (note in notes) {
                val count = (sampleRate * (note.durationMs / 1000.0)).toInt()
                val amp = note.gain * sfxVolume * Short.MAX_VALUE
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val norm = i.toDouble() / count
                    val freq = if (sweep) note.freqHz * (1.0 + norm * 0.14) else note.freqHz
                    val attack = (i / (sampleRate * 0.008)).coerceIn(0.0, 1.0)
                    val decay = exp(-3.4 * norm)
                    val wave = sin(2.0 * PI * freq * t) + 0.18 * sin(4.0 * PI * freq * t)
                    val sample = wave * attack * decay * amp
                    pcm[offset + i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }

            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(notes.sumOf { it.durationMs }.toLong() + 80L)
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        stopAmbientMusic()
    }
}
