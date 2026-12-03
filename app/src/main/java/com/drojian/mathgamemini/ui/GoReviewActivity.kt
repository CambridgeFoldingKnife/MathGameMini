package com.drojian.mathgamemini.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity

class GoReviewActivity : BaseActivity(){
    private lateinit var startButton: TextView

    private lateinit var cancel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_go_review)
        //处理系统栏和下部导航栏
        val topSpace : View = findViewById(R.id.review_top_space)
        val bottomSpace : View = findViewById(R.id.review_bottom_space)
        applySystemBarPadding(topSpace,bottomSpace)

        //
        startButton = findViewById(R.id.tv_review_start)
        cancel = findViewById(R.id.tv_review_cancel)
        startButton.setOnClickListener {
           // Toast.makeText(this, "无法进入复习关卡，待做", Toast.LENGTH_SHORT).show()
           //告诉 levelactivity 开启复习关卡了
            val reviewIntent = Intent(this, LevelActivity::class.java)
            reviewIntent.putExtra("review_mode", true)

            reviewIntent.putExtra("chapter_id",intent.getIntExtra("chapter_id", 1))
            reviewIntent.putExtra("level_id",intent.getIntExtra("level_id", 1))

           startActivity(reviewIntent)
            finish()//关闭复习入口页面
        }
        cancel.setOnClickListener {
           finish()
        }

    }


}