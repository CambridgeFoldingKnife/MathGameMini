package com.drojian.mathgamemini.base

import android.R
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

abstract class BaseActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() //默认应用可以延伸整个屏幕。这就可能导致导航栏被控件给遮挡。
    }

    //
    protected fun applySystemBarPadding(topSpace: View, bottomSpace: View) {
        val root = findViewById<View>(R.id.content)

        /*
        viewCompat 兼容性工具类。将高版本才有的 view 方法转成低版本也能用的方法
        setOnApplyWindowInsetsListener：定义一个监听器。
        root：指定监听那个 view。
        insets：系统传递过来的窗口边缘消息
        意思是：当系统需要告诉这个 View 状态栏、导航栏等区域的信息时，执行这里的代码。

        参数： （view，系统的窗口的边缘信息）这里不需要用到被监听的 view，所以直接 _ 占位即可
        */
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            //WindowInsetsCompat 是 AndroidX 提供的兼容类，用于处理不同 Android 版本的窗口边缘信息。
            //Type.systemBars() 表示获取系统栏类型的信息。
            //这些信息有：状态栏、导航栏、标题栏系统栏等等
            /*   手机系统会返回
            bars.top    80
            bars.bottom  100
            bars.left     0
            bars.right     0
            * */
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            topSpace.layoutParams.height = bars.top//修改高度
            topSpace.requestLayout() //requestLayout 通知这个 view 的布局参数发生变化

            bottomSpace.layoutParams.height = bars.bottom
            bottomSpace.requestLayout()
            insets     //这里返回 inset  它是一个装着边缘信息的对象类型：WindowInsetsCompat
        }



    }



}
