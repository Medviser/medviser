package com.arsen.medviser.data

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.arsen.medviser.R

object SoundPlayer {
    fun checkIfEnabled(context: Context): Boolean {
        return context.getSharedPreferences(
            "medviser_settings",
            Context.MODE_PRIVATE
        ).getBoolean("sounds_enabled", false)
    }
    private fun play(context: Context, soundRes: Int) {
        if (!checkIfEnabled(context)) return
        var player: MediaPlayer? = null
        try {
            player = MediaPlayer.create(
                context.applicationContext,
                soundRes
            ) ?: return
            player.setOnCompletionListener {
                it.release()
            }
            player.setOnErrorListener { mediaPlayer, _, _ ->
                mediaPlayer.release()
                true
            }
            player.start()
        } catch (e: Exception) {
            player?.release()
            Log.w("SoundPlayer", "Չհաջողվեց նվագարկել ձայնը", e)
        }
    }
    fun playWrong(context: Context) {
        play(context, R.raw.wrong)
    }
    fun playCorrect(context: Context) {
        play(context, R.raw.correct)
    }
}