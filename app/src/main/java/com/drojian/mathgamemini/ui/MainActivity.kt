package com.drojian.mathgamemini.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.drojian.mathgamemini.entity.AnswerDialog
import com.drojian.mathgamemini.entity.ChapterData
import com.drojian.mathgamemini.entity.Level
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity
import com.drojian.mathgamemini.entity.Chapter


class MainActivity : BaseActivity(), LevelAdapter.OnLevelClick {
    private lateinit var crownText: TextView
    private lateinit var heartText: TextView
    private var heartCount = 5

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        applySystemBarPadding(
            findViewById<View>(R.id.top_space),
            findViewById<View>(R.id.bottom_space)
        )

        crownText = findViewById(R.id.tv_crown_num)
        heartText = findViewById(R.id.tv_heart_num)


        val home = findViewById<FrameLayout>(R.id.home)
        val achieve = findViewById<FrameLayout>(R.id.achieve)
        val setting = findViewById<FrameLayout>(R.id.setting)


        //======底部按钮栏目跳转 其他界面=======
        //TODO(跳转其他页面)
        home.setOnClickListener {
            Toast.makeText(this, R.string.tab_home, Toast.LENGTH_SHORT).show()
        }

        achieve.setOnClickListener {
            Toast.makeText(this, R.string.tab_achieve_todo, Toast.LENGTH_SHORT).show()
        }

        setting.setOnClickListener {
            Toast.makeText(this, R.string.tab_setting_todo, Toast.LENGTH_SHORT).show()
        }

    }

    /*=====================根据章节来加载每一章的题目========================。
    * */
    private fun setupChapterList() {
        //1、拿到章节容器
        val container = findViewById<LinearLayout>(R.id.ll_chapters)
        //每次刷新就是清空一下旧章节
        container.removeAllViews()
        var totalCrown = 0
        val chapters = ChapterData.getChapterAll(this)

        //遍历章节
        for (chapter in chapters) {
            // 判断当前章节是否解锁
            val chapterUnlocked = isChapterUnLicaked(chapter.id)
            //锁住的关卡都变成 0，让所有关卡显示灰色
            val openLevel = if (chapterUnlocked) {
                getChapterOpenLevel(chapter.id)
            } else {
                0
            }
            if (openLevel > 1) totalCrown += openLevel - 1

            //2、加载布局
            val section = layoutInflater.inflate(
                R.layout.view_chapter_section,
                container,
                false
            )
            //设置章节的题目
            val title = section.findViewById<TextView>(R.id.tv_chapter_title)
            title.text = chapter.title

            //设置旗子上样式
            val chapterFlag = section.findViewById<ImageView>(R.id.iv_chapter_flag)
            // 根据章节 id 设置旗子图标 绿的红的都有
            chapterFlag.setImageResource(
                if (chapter.id==1){
                    R.drawable.vector_ic_math_set_on_1
                } else {
                    R.drawable.vector_ic_math_set_on_2
                }
            )

            //设置旗子上哪个数字
            val chapterIndex = section.findViewById<TextView>(R.id.tv_chapter_index)

            chapterIndex.text = chapter.id.toString()



            //设置关卡中的列表名字小关名字
            val recycler = section.findViewById<RecyclerView>(R.id.rv_chapter_levels)
            recycler.layoutManager = GridLayoutManager(this, 2)

            //每一章有自己的 oepnLevel
            recycler.adapter = LevelAdapter(
                chapter.id,
                chapter.levels,
                openLevel,
                this
            )
            //3、定义的章节布局放入 activity_main 的 ll_chapters 容器里
            container.addView(section)
        }
        crownText.text = totalCrown.toString()
    }

    //获取当前的章节解锁了几道题目
    private fun getChapterOpenLevel(chapterId: Int): Int {
        val key = "passed_level_chapter_${chapterId}"
        val sp =getSharedPreferences("math_game",MODE_PRIVATE)
        return sp.getInt(key,1)
    }

    // 判断某一章是否解锁了
    private fun isChapterUnLicaked(chapterId: Int): Boolean{
        //第一章默认解锁 true
        if (chapterId==1) return true
        //上一章节
        val preChapter = ChapterData.findChapterById(this,chapterId-1)?:return false
        //上一章当前解锁的进度
        val preOpenLevel =getChapterOpenLevel(preChapter.id)
        // 上一章全部完成，下一章才解锁
       return  preOpenLevel > preChapter.levelCount

    }



    //=======================点击打开关卡=======================================
    override fun onLevelClick(chapterId: Int,level: Level) {
        //1.先判断本章是否解锁
        if (!isChapterUnLicaked(chapterId)){
            Toast.makeText(this, "先完成上一章", Toast.LENGTH_SHORT).show()
            return
        }
        //判断本章该关卡是否解锁
        val openLevel = getChapterOpenLevel(chapterId)
        if (level.id > openLevel){//点击的这一关虽然章节解锁了但是 关卡没解锁。
            Toast.makeText(this, R.string.level_locked_tip, Toast.LENGTH_SHORT).show()
            return
        }
        if (heartCount <= 0) {
            showNoHeartDialog()
            return
        }
        //如果是章节和关卡都 解锁的 跳转关卡页
        val intent = Intent(this, LevelActivity::class.java)
        //跳转关卡页时候传递章节数。
        intent.putExtra("level_id", level.id)
        intent.putExtra("chapter_id", chapterId)
        startActivity(intent)
    }


    /*
    * 功能函数：没有爱心不让进下一关
     */
    private fun showNoHeartDialog() {
        AnswerDialog(this).showNoHeart(
            onReview = {
                Toast.makeText(this, "复习页还没做，占个位置", Toast.LENGTH_SHORT).show()
            },
            onClose = {

            }
        )
    }


    //================读取进度刷新首页
    /*设计皇冠数、记录通关数、
    * */
    private fun refreshHomeProgress() {
        val sp = getSharedPreferences("math_game", MODE_PRIVATE)
        heartCount = sp.getInt("hearts", 5)
        heartText.text = heartCount.toString()
        //刷新一下关卡页面的 状态，变绿
        setupChapterList() //这里面有皇冠处理逻辑。

    }

    /*============每次回到首页就执行
    * */
    override fun onResume() {
        super.onResume()
        refreshHomeProgress()

    }

}