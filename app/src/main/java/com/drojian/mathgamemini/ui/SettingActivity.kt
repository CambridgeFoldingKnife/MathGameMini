package com.drojian.mathgamemini.ui

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.edit
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity
import com.drojian.mathgamemini.entity.AnswerDialog

class SettingActivity : BaseActivity() {
    private lateinit var musicButton: LinearLayout
    private lateinit var reminderButton: LinearLayout
    private lateinit var lauguageButton: LinearLayout
    private lateinit var feedbackButton: LinearLayout
    private lateinit var soundSwitch: SwitchCompat
    private lateinit var languageType: TextView
    private lateinit var versionText: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_setting)
        applySystemBarPadding(
            findViewById(R.id.setting_top_space),
            findViewById(R.id.setting_bottom_space)
        )

        musicButton = findViewById(R.id.ll_music)
        reminderButton = findViewById(R.id.ll_tips)
        lauguageButton = findViewById(R.id.ll_lauguages)
        feedbackButton = findViewById(R.id.ll_setting_feedback)

        soundSwitch = findViewById(R.id.sc_sound)
        languageType = findViewById(R.id.tv_lauguage_type)
        versionText = findViewById(R.id.tv_setting_version)

        //声音开关
        setupSound()  //设置声音开关

        //语言设置
        setupLanguage()
        //反馈按钮设置一下
        setupFeedback()

        setupReminder()

    }

    /*设置音乐开关
    * */
    private fun setupSound() {
        val sp = getSharedPreferences("math_game", MODE_PRIVATE)
        soundSwitch.isChecked = sp.getBoolean("sound_on", true)

        //匿名函数：_,isChecked参数列表：第一个我不用，不用就可以直接不写 用- 替代，第二个参数是 ischeck
        //-> 函数体，参数到位了需要执行的代码
        soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            sp.edit {
                putBoolean("sound_on", isChecked)
            }
        }
        musicButton.setOnClickListener {
            soundSwitch.isChecked = !soundSwitch.isChecked
        }

    }


    /*todo设置多语言
    * */
    private fun setupLanguage() {
        languageType.text = "简体中文"
        lauguageButton.setOnClickListener {
            Toast.makeText(this, "多语言语言功能待开发", Toast.LENGTH_SHORT).show()
        }

    }

    // 点击反馈
    private fun setupFeedback() {
        feedbackButton.setOnClickListener {
            AnswerDialog(this).showFeedback { feedback ->
                Toast.makeText(this, "感谢您的反馈", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /*todo提醒功能
    * */
    private fun setupReminder() {
        reminderButton.setOnClickListener {
            Toast.makeText(this, "提醒功能待开发", Toast.LENGTH_SHORT).show()
        }
    }


}