package com.drojian.mathgamemini.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.entity.AnswerDialog
import com.drojian.mathgamemini.ui.applesMaxNum
import com.drojian.mathgamemini.util.BgmManger

class SettingFragment : Fragment() {

    private lateinit var musicButton: LinearLayout
    private lateinit var reminderButton: LinearLayout
    private lateinit var lauguageButton: LinearLayout
    private lateinit var feedbackButton: LinearLayout
    private lateinit var soundSwitch: SwitchCompat
    private lateinit var languageType: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_setting, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        musicButton = view.findViewById(R.id.ll_music)
        reminderButton = view.findViewById(R.id.ll_tips)
        lauguageButton = view.findViewById(R.id.ll_lauguages)
        feedbackButton = view.findViewById(R.id.ll_setting_feedback)

        soundSwitch = view.findViewById(R.id.sc_sound)
        languageType = view.findViewById(R.id.tv_lauguage_type)

        //声音开关
        setupSound()
        //语言设置
        setupLanguage()
        //反馈按钮
        setupFeedback()
        //提醒
        setupReminder()

    }

    private fun setupSound() {
        //获取开关的初始状态
        soundSwitch.isChecked = BgmManger.isSoundOn()

        //点击之后开关状态发生改变 持久化开关状态 并且开启或者暂停音乐
        soundSwitch.setOnCheckedChangeListener { _, isCheck ->
            BgmManger.setSoundOn(requireContext(), isCheck)
        }

        //整行点击,点击之后切换开关状态
        musicButton.setOnClickListener {
            soundSwitch.isChecked = !soundSwitch.isChecked
        }
    }

    private fun setupLanguage() {
        val names = arrayOf("简体中文", "English")
        val tags = arrayOf("zh", "en")
        var checked = 0
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() == "en") {
            checked = 1
        }

        languageType.text = names[checked]

        lauguageButton.setOnClickListener {
            var dialog: AlertDialog? = null
            dialog = AlertDialog.Builder(requireContext())
                .setTitle(R.string.setting_language)
                .setSingleChoiceItems(names, checked) { _, which ->
                    checked = which
                    languageType.text = names[which]

                    val localeList = LocaleListCompat.forLanguageTags(tags[which])
                    AppCompatDelegate.setApplicationLocales(localeList)
                    //选完就把弹窗关掉
                    dialog?.dismiss()
                }
                .create()

            dialog?.show()
        }
    }



    private fun setupFeedback() {
        feedbackButton.setOnClickListener {
            //Fragment 里弹窗要传 requireActivity()
            AnswerDialog(requireActivity()).showFeedback { feedback ->
                Toast.makeText(requireContext(), R.string.toast_feedback_thanks, Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }


    /*todo提醒功能
* */
    private fun setupReminder() {
        reminderButton.setOnClickListener {
            Toast.makeText(requireContext(), R.string.toast_reminder_todo, Toast.LENGTH_SHORT)
                .show()
        }
    }


}