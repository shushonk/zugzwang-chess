package com.example.chess

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffect {
    MOVE, CAPTURE, CHECK, CASTLE, GAME_WIN, GAME_FAIL, DRAW
}

class ChessSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.7f

    fun play(effect: SoundEffect) {
        if (!enabled || volume <= 0.01f) return
        val vol = volume.coerceIn(0f, 1f)
        scope.launch {
            runCatching {
                when (effect) {
                    SoundEffect.MOVE -> playTone(260.0, 48, vol * 0.55f, decay = 42.0)
                    SoundEffect.CAPTURE -> {
                        playTone(190.0, 55, vol * 0.75f, decay = 35.0)
                        playTone(340.0, 35, vol * 0.45f, decay = 50.0)
                    }
                    SoundEffect.CHECK -> playTone(660.0, 110, vol * 0.65f, decay = 22.0)
                    SoundEffect.CASTLE -> {
                        playTone(280.0, 45, vol * 0.5f, decay = 35.0)
                        playTone(360.0, 55, vol * 0.5f, decay = 32.0)
                    }
                    SoundEffect.GAME_WIN -> {
                        playTone(440.0, 90, vol * 0.5f, decay = 15.0)
                        playTone(554.37, 90, vol * 0.5f, decay = 15.0)
                        playTone(659.25, 180, vol * 0.6f, decay = 10.0)
                    }
                    SoundEffect.GAME_FAIL -> {
                        playTone(311.13, 120, vol * 0.55f, decay = 12.0)
                        playTone(233.08, 220, vol * 0.55f, decay = 8.0)
                    }
                    SoundEffect.DRAW -> {
                        playTone(392.0, 110, vol * 0.45f, decay = 14.0)
                        playTone(392.0, 140, vol * 0.45f, decay = 12.0)
                    }
                }
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, gain: Float, decay: Double) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        if (count <= 0) return
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-decay * t)
            val wave = sin(2.0 * PI * freqHz * t) * 0.8 + sin(4.0 * PI * freqHz * t) * 0.2
            samples[i] = (wave * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val bufferSize = maxOf(
            count * 2,
            AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
        )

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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(bufferSize)
            .build()

        try {
            track.write(samples, 0, count)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
        } finally {
            runCatching { track.stop() }
            track.release()
        }
    }
}
