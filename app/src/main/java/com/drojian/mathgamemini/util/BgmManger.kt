package com.drojian.mathgamemini.util

import android.content.Context
import android.media.MediaPlayer
import androidx.core.content.edit
import com.drojian.mathgamemini.R

/*
* 背景音乐的控制器
* */
object BgmManger {

    private var bgmPlayer: MediaPlayer? = null
    private var soundOn = true  //开关状态

    fun init(context: Context) {
        if (bgmPlayer == null) {
            val appContext = context.applicationContext
            //获取上一次音乐状态
            val sp = appContext.getSharedPreferences("math_game", Context.MODE_PRIVATE)
            soundOn = sp.getBoolean("sound_on", true)

            //设置bgm
            val openRawResourceFd = appContext.resources.openRawResourceFd(R.raw.sound_bg)
            val player = MediaPlayer()
            player.setDataSource(
                openRawResourceFd.fileDescriptor,
                openRawResourceFd.startOffset,
                openRawResourceFd.length
            )
            player.isLooping = true
            player.setVolume(0.5f, 0.5f)
            player.prepare()
            bgmPlayer = player

        }
    }

    //开关状态开着并且现在没播放，才开始播放
    fun play() {
        if (soundOn) {
            val player = bgmPlayer
            //ps:尽量少些 if（object！= null） 成长
            player?.let {
                if (player.isPlaying == false) {
                    player.start()
                }

            }
        }

    }
    /*暂停音乐
       当播放器存在并且开着才可以暂停
       * */
    fun pause() {
        val player = bgmPlayer
        player?.let {
            if (player.isPlaying) {
                player.pause()
            }
        }
    }

    /*改开关
  * */
    fun setSoundOn(context: Context, on: Boolean) {
        soundOn = on  //判断开关状态
        val sp = context.applicationContext.getSharedPreferences("math_game", Context.MODE_PRIVATE)
        sp.edit {
            putBoolean("sound_on", on)
        }

        if (on) play()
        else pause()
    }

    /*
       * 当前开关状态
       * */
    fun isSoundOn(): Boolean {
        return soundOn
    }

}