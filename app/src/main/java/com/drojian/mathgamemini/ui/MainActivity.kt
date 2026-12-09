package com.drojian.mathgamemini.ui

import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity
import com.drojian.mathgamemini.ui.fragment.AchieveFragment
import com.drojian.mathgamemini.ui.fragment.SettingFragment
import com.drojian.mathgamemini.ui.fragment.HomeFragment

/*
* 唯一的容器页面：自己不显示业务内容，只干两件事
* 1、把 Fragment 装进 fl_container
* 2、底部三个按钮切换 Fragment + 图标高亮
* */
class MainActivity : BaseActivity() {

    private lateinit var ivHome: ImageView     //章节首页的鸭子
    private lateinit var ivAchieve: ImageView   //成就
    private lateinit var ivSetting: ImageView //设置

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //状态栏和导航栏的白色占位
        applySystemBarPadding(
            findViewById(R.id.top_space),
            findViewById(R.id.bottom_space)
        )

        //拿到底部三个图标
        ivHome = findViewById(R.id.iv_home)
        ivAchieve = findViewById(R.id.iv_achieve)
        ivSetting = findViewById(R.id.iv_setting)

        //拿到底部三个可点击区域
        val home = findViewById<FrameLayout>(R.id.home)
        val achieve = findViewById<FrameLayout>(R.id.achieve)
        val setting = findViewById<FrameLayout>(R.id.setting)

        //页面可能是系统重建的，重建之后，进入
        val current = supportFragmentManager.findFragmentById(R.id.fl_container)
        if (current == null) {
            //第一次进来  默认显示首页
            switchFragment(HomeFragment())
            updateTabState(0)
        } else {
            //重建恢复的  按当前是哪个 Fragment 就点亮对应图标
           when(current){
               is HomeFragment->updateTabState(0)
               is AchieveFragment-> updateTabState(1)
               is SettingFragment ->updateTabState(2)
           }
        }


        //设计三个页面的点击切换
        home.setOnClickListener {
            switchFragment(HomeFragment())
            updateTabState(0)
        }
        achieve.setOnClickListener {
            switchFragment(AchieveFragment())
            updateTabState(1)
        }
        setting.setOnClickListener {
            switchFragment(SettingFragment())
            updateTabState(2)
        }
    }

    /*
    * 切换 Fragment：把 fl_container 里的内容换成新的 Fragment
    * */
    private fun switchFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fl_container, fragment)   //replace = 换掉容器里的内容
            .commit()                               //提交才会真正执行
    }

    /*
    * 底部三个按钮的选中状态
    * 0 = 首页  1 = 成就  2 = 设置
    * */
    private fun updateTabState(selectIndex: Int) {
        //首页
        if (selectIndex == 0) {
            ivHome.setImageResource(R.drawable.vector_ic_tab_home_open) //亮
        } else {
            ivHome.setImageResource(R.drawable.vector_ic_tab_home_off)
        }

        //成就
        if (selectIndex == 1) {
            ivAchieve.setImageResource(R.drawable.vector_ic_tab_target_open)
        } else {
            ivAchieve.setImageResource(R.drawable.vector_ic_tab_target_off)
        }

        //设置图标
        if (selectIndex == 2) {
            ivSetting.setImageResource(R.drawable.vector_ic_tab_setting_open)
        } else {
            ivSetting.setImageResource(R.drawable.vector_ic_tab_setting_off)
        }
    }


}


