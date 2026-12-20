package com.example.ctis487_project.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.ctis487_project.R

class SoundManager(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val correctId = soundPool.load(context, R.raw.sound_correct, 1)
    private val wrongId = soundPool.load(context, R.raw.sound_wrong, 1)
    private val flipId = soundPool.load(context, R.raw.sound_flip, 1)

    fun playCorrect() = play(correctId)
    fun playWrong() = play(wrongId)
    fun playFlip() = play(flipId)

    private fun play(soundId: Int) {
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    fun release() = soundPool.release()
}
