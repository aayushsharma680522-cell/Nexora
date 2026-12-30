package com.example.services

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.SoundEffectConstants
import android.view.View

object FeedbackHelper {
    fun performHaptic(context: Context, enabled: Boolean, heavy: Boolean = false) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val ms = if (heavy) 60L else 18L
                    val amp = if (heavy) VibrationEffect.DEFAULT_AMPLITUDE else 80
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, amp))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(if (heavy) 60L else 18L)
                }
            }
        }
    }

    fun playClickSound(view: View?, enabled: Boolean) {
        if (!enabled || view == null) return
        runCatching { view.playSoundEffect(SoundEffectConstants.CLICK) }
    }

    fun playTimerAlert(context: Context, soundEnabled: Boolean, hapticsEnabled: Boolean) {
        performHaptic(context, hapticsEnabled, heavy = true)
        if (!soundEnabled) return
        runCatching {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 450)
        }
    }
}
