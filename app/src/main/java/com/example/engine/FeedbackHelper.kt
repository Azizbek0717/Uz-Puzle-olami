package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.media.AudioManager
import android.media.ToneGenerator

class FeedbackHelper(private val context: Context) {

    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 55)
    } catch (_: Exception) {
        null
    }

    private fun getVibrator(): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    fun onPieceSnap(hapticsEnabled: Boolean, soundEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrate(24L, 140)
        }
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
            } catch (_: Exception) {}
        }
    }

    fun onPieceRotate(hapticsEnabled: Boolean, soundEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrate(12L, 80)
        }
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 30)
            } catch (_: Exception) {}
        }
    }

    fun onLevelComplete(hapticsEnabled: Boolean, soundEnabled: Boolean) {
        if (hapticsEnabled) {
            val vib = getVibrator()
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib?.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 45, 50, 75, 50, 110), intArrayOf(0, 140, 0, 180, 0, 220), -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vib?.vibrate(180L)
                }
            } catch (_: Exception) {}
        }
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
            } catch (_: Exception) {}
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val vib = getVibrator() ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {}
        toneGenerator = null
    }
}
