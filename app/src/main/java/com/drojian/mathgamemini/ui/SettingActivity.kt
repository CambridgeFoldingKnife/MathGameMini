package com.drojian.mathgamemini.ui

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity
import com.drojian.mathgamemini.entity.AnswerDialog
import com.drojian.mathgamemini.util.BgmManger

class SettingActivity : BaseActivity() {
    //这些设置一整行都可以点
    private lateinit var musicButton: LinearLayout
    private lateinit var reminderButton: LinearLayout
    private lateinit var lauguageButton: LinearLayout
    private lateinit var feedbackButton: LinearLayout
    private lateinit var soundSwitch: SwitchCompat
    private lateinit var languageType: TextView
    private lateinit var versionText: TextView


    private lateinit var ivHome: ImageView
    private lateinit var ivAchieve: ImageView
    private lateinit var ivSetting: ImageView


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

        //拿到底部的三个图标
        ivHome = findViewById(R.id.iv_home)
        ivAchieve = findViewById(R.id.iv_achieve)
        ivSetting = findViewById(R.id.iv_setting)

        val home = findViewById<FrameLayout>(R.id.home)
        val achieve = findViewById<FrameLayout>(R.id.achieve)
        val setting = findViewById<FrameLayout>(R.id.setting)
        updateTabState() //点击首页：首页图标亮，另外两个灰

        home.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
        achieve.setOnClickListener {
            Toast.makeText(this, R.string.tab_achieve_todo, Toast.LENGTH_SHORT).show()
        }
        setting.setOnClickListener {
            //已经是设置页了，什么都不做
        }

        //声音开关
        setupSound()  //设置声音开关

        //语言设置
        setupLanguage()
        //反馈按钮设置一下
        setupFeedback()

        setupReminder()

    }

    /*
    * 设置底部三个按钮的选中状态：当前（设置）页亮，其它页灰
    * */
    private fun updateTabState() {
        ivHome.setImageResource(R.drawable.vector_ic_tab_home_off)
        ivAchieve.setImageResource(R.drawable.vector_ic_tab_target_off)
        ivSetting.setImageResource(R.drawable.vector_ic_tab_setting_open)
    }

    /*设置音乐开关
    * */
    private fun setupSound() {
        //获取开关的初始状态
        soundSwitch.isChecked = BgmManger.isSoundOn()

        //PS：匿名函数：_,isChecked参数列表：第一个我不用，不用就可以直接不写 用 - 替代，第二个参数是 ischeck
        // -> 函数体， 参数到位了需要执行的代码
        //点击之后开关状态发生改变 持久化开关状态 并且开启或者暂停音乐
        soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            BgmManger.setSoundOn(this, isChecked)
        }
        //整行点击点击之后
        musicButton.setOnClickListener {
            soundSwitch.isChecked = !soundSwitch.isChecked
        }

    }


    /*todo设置多语言
    * */
    private fun setupLanguage() {
        val names = arrayOf("简体中文", "English") //给用户 看
        val tags = arrayOf("zh", "en")           //给系统看
        var checked = 0
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() == "en") {
            checked = 1
        }
        languageType.text = names[checked]

        //点击之后显示弹窗 用户选择切换语言
        lauguageButton.setOnClickListener {
            var dialog: AlertDialog? = null
            dialog = AlertDialog.Builder(this)
                .setTitle(R.string.setting_language)
                .setSingleChoiceItems(names, checked) { _, which ->
                    checked = which
                    languageType.text = names[which]

                    //切换语言
                    val localeList = LocaleListCompat.forLanguageTags(tags[which])
                    AppCompatDelegate.setApplicationLocales(localeList)

                    dialog?.dismiss()

                }
                .create()

            dialog?.show()
        }


    }


    // todo点击反馈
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