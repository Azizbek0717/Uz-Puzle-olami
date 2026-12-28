package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Lightweight, 100% offline polyphonic ambient music synthesizer using AudioTrack.
 * Generates lush warm timbres with gentle stereo-like delay echo, soft ADSR envelopes,
 * and click-free real-time volume scaling (0..100%).
 */
class BackgroundMusicPlayer {

    private val sampleRate = 22050
    private val delaySamples = (sampleRate * 0.34).toInt() // 340 ms warm echo tail

    @Volatile
    private var activeTrack: MusicTrack = MusicCatalog.tracks.first()

    @Volatile
    private var targetVolume: Float = 0.50f

    @Volatile
    private var isPaused: Boolean = false

    @Volatile
    private var isRunning: Boolean = false

    @Volatile
    private var resetTrackRequested: Boolean = false

    private var workerThread: Thread? = null

    fun setTrack(track: MusicTrack) {
        val changed = activeTrack.id != track.id
        activeTrack = track
        if (changed) {
            resetTrackRequested = true
        }
        // Always ensure playback engine is alive when user picks a track
        if (!isRunning) {
            start()
        } else {
            isPaused = false
        }
    }

    fun getCurrentTrack(): MusicTrack = activeTrack

    /**
     * Volume percent in [0, 100]. Gentle perceptual curve that stays clearly audible on TV speakers.
     */
    fun setVolumePercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100) / 100f
        targetVolume = if (clamped <= 0.005f) 0f else clamped.pow(1.1f)
        if (targetVolume > 0f && !isRunning) {
            start()
        }
    }

    @Synchronized
    fun start() {
        if (isRunning && workerThread?.isAlive == true) {
            isPaused = false
            return
        }
        isRunning = true
        isPaused = false
        workerThread = Thread({ renderLoop() }, "PazlMusicSynth").apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY
            start()
        }
    }

    fun pause() {
        isPaused = true
    }

    fun resume() {
        isPaused = false
        if (!isRunning || workerThread?.isAlive != true) {
            start()
        }
    }

    @Synchronized
    fun release() {
        isRunning = false
        workerThread?.interrupt()
        workerThread = null
    }

    private class Voice(
        var freq: Double = 440.0,
        var phase: Double = 0.0,
        var ageSamples: Int = 0,
        var durationSamples: Int = 1,
        var amp: Double = 0.0,
        var isMelody: Boolean = false,
        var active: Boolean = false,
    )

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun renderLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(2048)

        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        // USAGE_MEDIA routes reliably through Android TV speakers & HDMI ARC
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            isRunning = false
            return
        }

        if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
            try { audioTrack.release() } catch (_: Exception) {}
            isRunning = false
            return
        }

        val voices = Array(12) { Voice() }
        val delayLine = DoubleArray(delaySamples)
        var delayIdx = 0
        var smoothGain = targetVolume.toDouble()
        var lowPassPrev = 0.0

        val chunkSize = 1024
        val pcmBuffer = ShortArray(chunkSize)

        var stepIndex = 0
        var samplesUntilNextStep = 0
        var voiceCursor = 0
        var wasPlaying = false

        fun triggerNote(midi: Int, durationSec: Double, amplitude: Double, isMelody: Boolean) {
            if (midi <= 0) return
            val v = voices[voiceCursor]
            voiceCursor = (voiceCursor + 1) % voices.size
            v.freq = midiToFreq(midi)
            v.phase = 0.0
            v.ageSamples = 0
            v.durationSamples = (durationSec * sampleRate).toInt().coerceAtLeast(100)
            v.amp = amplitude
            v.isMelody = isMelody
            v.active = true
        }

        try {
            audioTrack.play()
            wasPlaying = true
            while (isRunning && !Thread.currentThread().isInterrupted) {
                if (isPaused || targetVolume <= 0.001f) {
                    if (wasPlaying) {
                        try {
                            audioTrack.pause()
                            audioTrack.flush()
                        } catch (_: Exception) {}
                        wasPlaying = false
                    }
                    smoothGain = 0.0
                    try {
                        Thread.sleep(40L)
                    } catch (_: InterruptedException) {
                        break
                    }
                    continue
                }

                if (!wasPlaying) {
                    try {
                        audioTrack.play()
                    } catch (_: Exception) {}
                    wasPlaying = true
                    smoothGain = targetVolume.toDouble()
                }

                if (resetTrackRequested) {
                    resetTrackRequested = false
                    stepIndex = 0
                    samplesUntilNextStep = 0
                    voices.forEach { it.active = false }
                    delayLine.fill(0.0)
                    lowPassPrev = 0.0
                    try {
                        audioTrack.flush()
                    } catch (_: Exception) {}
                }

                val track = activeTrack
                val stepDurationSec = (60.0 / track.bpm) / 2.0 // Eighth-note grid
                val stepSamples = (stepDurationSec * sampleRate).toInt().coerceAtLeast(600)
                val stepsPerBar = track.beatsPerBar * 2

                for (i in 0 until chunkSize) {
                    if (samplesUntilNextStep <= 0) {
                        val barIndex = (stepIndex / stepsPerBar) % track.chords.size
                        val stepInBar = stepIndex % stepsPerBar
                        val chord = track.chords[barIndex]

                        // Warm chord bass & soft pad on beat 1 of each bar
                        if (stepInBar == 0) {
                            triggerNote(chord[0] - 12, stepDurationSec * stepsPerBar * 1.15, 0.42, false)
                            if (track.timbre == InstrumentTimbre.COSMIC_PAD || track.timbre == InstrumentTimbre.RHODES_PAD) {
                                triggerNote(chord[1], stepDurationSec * stepsPerBar * 1.2, 0.24, false)
                                triggerNote(chord[2], stepDurationSec * stepsPerBar * 1.2, 0.24, false)
                                triggerNote(chord[3], stepDurationSec * stepsPerBar * 1.2, 0.20, false)
                            }
                        }

                        // Arpeggio accompaniment
                        val arpIdx = track.arpPattern[stepInBar % track.arpPattern.size]
                        if (arpIdx >= 0 && arpIdx < chord.size) {
                            triggerNote(chord[arpIdx], stepDurationSec * 2.4, 0.26, false)
                        }

                        // Lead melody
                        val melNote = track.melody[stepIndex % track.melody.size]
                        if (melNote > 0) {
                            triggerNote(melNote, stepDurationSec * 3.1, 0.46, true)
                        }

                        stepIndex = (stepIndex + 1) % (track.chords.size * stepsPerBar * 4)
                        samplesUntilNextStep = stepSamples
                    }
                    samplesUntilNextStep--

                    // Mix active voices
                    var dry = 0.0
                    for (v in voices) {
                        if (!v.active) continue
                        val tSec = v.ageSamples.toDouble() / sampleRate
                        val progress = v.ageSamples.toDouble() / v.durationSamples
                        if (progress >= 1.0) {
                            v.active = false
                            continue
                        }
                        val s = synthesizeSample(track.timbre, v.phase, tSec, progress, v.isMelody)
                        dry += s * v.amp
                        v.phase += (2.0 * PI * v.freq) / sampleRate
                        if (v.phase > 2.0 * PI * 1000.0) v.phase -= 2.0 * PI * 1000.0
                        v.ageSamples++
                    }

                    // Lush delay echo feedback
                    val delayed = delayLine[delayIdx]
                    val mixed = dry + delayed * 0.30
                    delayLine[delayIdx] = tanh(mixed * 0.85) * 0.62
                    delayIdx = (delayIdx + 1) % delaySamples

                    // Warm one-pole lowpass filter
                    val cutoff = if (track.timbre == InstrumentTimbre.COSMIC_PAD) 0.24 else 0.44
                    lowPassPrev += cutoff * (mixed - lowPassPrev)

                    // Smooth click-free volume tracking
                    smoothGain += (targetVolume - smoothGain) * 0.004

                    val limited = tanh(lowPassPrev * 1.1) * smoothGain * 0.90
                    pcmBuffer[i] = (limited * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }

                val written = audioTrack.write(pcmBuffer, 0, chunkSize, AudioTrack.WRITE_BLOCKING)
                if (written < 0) break
            }
        } catch (_: Exception) {
            // Clean exit on release or audio interrupt
        } finally {
            try { audioTrack.stop() } catch (_: Exception) {}
            try { audioTrack.release() } catch (_: Exception) {}
            isRunning = false
        }
    }

    private fun synthesizeSample(
        timbre: InstrumentTimbre,
        phase: Double,
        tSec: Double,
        progress: Double,
        isMelody: Boolean,
    ): Double {
        return when (timbre) {
            InstrumentTimbre.HARPSICHORD -> {
                val env = (1.0 - exp(-tSec * 90.0)) * exp(-tSec * (if (isMelody) 3.4 else 4.2)) * (1.0 - progress)
                val tone = sin(phase) * 0.60 + sin(phase * 2.0) * 0.28 + sin(phase * 3.0) * 0.14 + sin(phase * 4.0) * 0.06
                tone * env
            }
            InstrumentTimbre.RHODES_PAD -> {
                val env = (1.0 - exp(-tSec * 24.0)) * exp(-tSec * 1.3) * (1.0 - progress * progress)
                val tone = sin(phase) * 0.72 + sin(phase * 2.0) * 0.20 + sin(phase * 3.0) * 0.08 * exp(-tSec * 5.0)
                tone * env
            }
            InstrumentTimbre.COSMIC_PAD -> {
                val env = sin(progress * PI).pow(0.75)
                val tone = sin(phase) * 0.50 + sin(phase * 1.003) * 0.30 + sin(phase * 2.0) * 0.14 + sin(phase * 0.5) * 0.16
                tone * env
            }
            InstrumentTimbre.CRYSTAL_HARP -> {
                val env = (1.0 - exp(-tSec * 65.0)) * exp(-tSec * 2.8)
                val tone = sin(phase) * 0.68 + sin(phase * 2.0) * 0.24 + sin(phase * 4.0) * 0.08 * exp(-tSec * 7.0)
                tone * env
            }
            InstrumentTimbre.MUSIC_BOX -> {
                val env = (1.0 - exp(-tSec * 110.0)) * exp(-tSec * 4.0)
                val tone = sin(phase) * 0.65 + sin(phase * 2.0) * 0.12 + sin(phase * 3.0) * 0.20 * exp(-tSec * 8.0)
                tone * env
            }
            InstrumentTimbre.MARIMBA -> {
                val env = (1.0 - exp(-tSec * 120.0)) * exp(-tSec * 5.6)
                val tone = sin(phase) * 0.80 + sin(phase * 4.0) * 0.20 * exp(-tSec * 16.0)
                tone * env
            }
            InstrumentTimbre.WARM_PLUCK -> {
                val env = (1.0 - exp(-tSec * 70.0)) * exp(-tSec * 3.1)
                val tone = sin(phase) * 0.70 + sin(phase * 2.0) * 0.22 * exp(-tSec * 4.5) + sin(phase * 3.0) * 0.09 * exp(-tSec * 8.0)
                tone * env
            }
            InstrumentTimbre.SOFT_FLUTE -> {
                val env = (1.0 - exp(-tSec * 14.0)) * (1.0 - progress).pow(0.7)
                val vibrato = sin(tSec * 2.0 * PI * 4.8) * 0.008
                val tone = sin(phase + vibrato) * 0.82 + sin(phase * 2.0) * 0.14 + sin(phase * 3.0) * 0.04
                tone * env
            }
            InstrumentTimbre.CAFE_WALTZ -> {
                val env = (1.0 - exp(-tSec * 32.0)) * (1.0 - progress).pow(0.9)
                val tone = sin(phase) * 0.56 + sin(phase * 2.0) * 0.26 + sin(phase * 3.0) * 0.14
                tone * env
            }
            InstrumentTimbre.EASTERN_OUD -> {
                val env = (1.0 - exp(-tSec * 80.0)) * exp(-tSec * 2.7)
                val tone = sin(phase) * 0.58 + sin(phase * 2.0) * 0.26 + sin(phase * 3.0) * 0.12 + sin(phase * 5.0) * 0.05 * exp(-tSec * 9.0)
                tone * env
            }
        }
    }
}
