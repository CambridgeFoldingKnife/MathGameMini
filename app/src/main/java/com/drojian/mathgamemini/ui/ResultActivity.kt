package com.drojian.mathgamemini.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity
import com.drojian.mathgamemini.entity.ChapterData

class ResultActivity : BaseActivity(){
    private var levelId = 1
    private var chapterId= 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        applySystemBarPadding(
            findViewById(R.id.top_space),
            findViewById(R.id.bottom_space)
        )

        levelId = intent.getIntExtra("level_id",1)
        chapterId = intent.getIntExtra("chapter_id",1)
        var nextButton = findViewById<TextView>(R.id.btn_next_level)
        var okButton = findViewById<TextView>(R.id.btn_ok)
     /*   if(levelId>=5){
            nextButton.setOnClickListener {
                Toast.makeText(this,"下一关按钮！", Toast.LENGTH_SHORT).show()
            }*/


        /*点击之后开启下一关  存一下当前关卡
        * */
        // 先找当前章节的下一章节
        var nextChapterId = chapterId //没有确定找到下一章节的第一关时候，默认下一章节不变
        var nextLevelId = levelId + 1
        val nextLevel = ChapterData.findLevelById(this, chapterId, nextLevelId)


        //PS:这里需要定义一个 标记位置，不能再用nextLevel 来进行下面的判断
        //PS： 因为 nextLevel 是 val 定义的，即使下一关是 null 也不会正常的修改函数值
        var hasNest = nextLevel!=null
        if (nextLevel==null){  //如果当前章节的下一章没有关，就找下一章节的。
            nextChapterId = chapterId+1

            val  nextChapter  = ChapterData.findChapterById(this,nextChapterId)

            if (nextChapter!=null && nextChapter.levels.isNotEmpty() ){
                // 下一章第一关
                val firstLevel = nextChapter.levels[0]
                nextChapterId = nextChapter.id //更新关卡 id
                nextLevelId = firstLevel.id//更新章节的 id

                hasNest =true

            }
        }

        if (!hasNest){
            nextButton.visibility = View.GONE
            //补充完成按钮的左边距  不然 完成 按钮单独存在时偏左
            val okParams = okButton.layoutParams as LinearLayout.LayoutParams
            okParams.marginStart = resources.getDimensionPixelSize(R.dimen.dp_24)
            okButton.layoutParams  = okParams
        } else{
            nextButton.setOnClickListener {
                //进入下一关将一些参数带到下一页面去
                var intent = Intent(this, LevelActivity::class.java)
                intent.putExtra("level_id", nextLevelId)
                intent.putExtra("chapter_id",nextChapterId)
                startActivity(intent)
                finish()
            }
        }

        /*ok 按钮点击之后关闭结果页
        * */
        okButton.setOnClickListener {
            finish()
        }


        }


    }

