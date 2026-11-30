package com.drojian.mathgamemini.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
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
        val nextLevel = ChapterData.findLevelById(this,chapterId,levelId+1)
        if (nextLevel==null){
            nextButton.visibility = View.GONE
        }else{
            nextButton.setOnClickListener {
                var intent = Intent(this, LevelActivity::class.java)
                intent.putExtra("level_id", nextLevel.id)
                intent.putExtra("chapter_id",chapterId)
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

