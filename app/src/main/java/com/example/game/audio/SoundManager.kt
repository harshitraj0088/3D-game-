package com.example.game.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

class SoundManager(context: Context) {

    private var toneGenerator: ToneGenerator? = null
    var isEnabled: Boolean = true

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            toneGenerator = null
        }
    }

    fun playCoinSound() {
        if (!isEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
        } catch (_: Exception) {}
    }

    fun playNitroSound() {
        if (!isEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_RINGTONE, 120)
        } catch (_: Exception) {}
    }

    fun playDriftSound() {
        if (!isEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE, 40)
        } catch (_: Exception) {}
    }

    fun playCrashSound() {
        if (!isEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 200)
        } catch (_: Exception) {}
    }

    fun playCheckpointSound() {
        if (!isEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (_: Exception) {}
    }
}
