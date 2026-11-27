package com.example.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

class SoundHapticHelper(private val context: Context) {
    private var vibrator: Vibrator? = null
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
        } catch (e: Exception) {
            Log.w("SoundHapticHelper", "Unable to init sound/haptics: ${e.message}")
        }
    }

    fun triggerGripAlert(score: Int) {
        try {
            // Trigger tone
            if (score >= 85) {
                // High alert tone (success jackpot)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 250)
            } else if (score >= 70) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
            } else {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 120)
            }

            // Trigger haptic vibration pattern
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = if (score >= 85) {
                    longArrayOf(0, 120, 80, 200, 80, 300)
                } else {
                    longArrayOf(0, 100, 80, 120)
                }
                val amplitudes = if (score >= 85) {
                    intArrayOf(0, 255, 0, 255, 0, 255)
                } else {
                    intArrayOf(0, 180, 0, 180)
                }
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 150, 100, 250), -1)
            }
        } catch (e: Exception) {
            Log.w("SoundHapticHelper", "Error vibrating: ${e.message}")
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            // ignore
        }
    }
}
