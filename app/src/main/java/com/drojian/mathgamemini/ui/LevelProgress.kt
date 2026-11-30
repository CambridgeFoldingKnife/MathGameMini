package com.drojian.mathgamemini.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.util.AttributeSet
import com.drojian.mathgamemini.R


/*自定义画笔画一个进度条，不同题目数量的颜色不一样
* */

//注解：当构造函数有默认参数时，自动生成对应的 Java 重载构造函数。
//  @JvmOverloads 用于提高 Kotlin 和 Java 的互操作性
class LevelProgress @JvmOverloads constructor(
    //context 表示 view 所处环境 相当于是一个页面对象
    //attributes 相当于 xml 根元素的布局集合
    context: Context, attributes: AttributeSet? = null
) : View(context, attributes) {

    //定义画笔 两只：一只灰色轨道，一只彩色进度
    //ANTI_ALIAS_FLAG:表示开启抗锯齿。
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    //定义 RectF 矩形   RectF 是 Android 提供的一个浮点矩形类。
    private val rect = RectF()

    private var currentProgress = 0f //记录进度

    //这个变量用于保存当前正在执行的动画对象。
    //valueAnimator 会给我们处理中间的动态效果，
// 例如：20激增到 80，如果没有这个的话进度条会跳远/
    private var animator: ValueAnimator? = null


    //始化画笔：创建 LevelProgressView 对象时，会执行这里面的代码。

    init {
        trackPaint.color = context.getColor(R.color.progress_gray)
    }


    /*设置进度的方法
     value 目标进度   ；  animate 是否使用动画
     */
    fun setProgress(value: Float, animate: Boolean = true) {
        //coerceIn方法 限制进度范围
        val target = value.coerceIn(0f, 1f)

        //如果 animator 不为空，就执行 cancel()。取消前面动画
        animator?.cancel()

        if (!animate) {
            currentProgress = target
            //通知 Android：当前 View 的内容已经发生变化，需要重新绘制,重新调用 onDraw()。
            invalidate()
            return
        }
        //创建数值动画: ValueAnimator.ofFloat(起始值, 结束值)
        animator = ValueAnimator.ofFloat(currentProgress, target).apply {
            duration = 450//表示动画持续 450 毫秒。
            interpolator = DecelerateInterpolator()//DecelerateInterpolator 表示减速插值器

            //监听动画数值变化,动画关键：从 20% 变化到 80%，在执行过程中会不断产生新的数值。
            addUpdateListener {
                currentProgress = it.animatedValue as Float
                invalidate()//通知 Android 重新绘制。
            }
            start()
        }
    }


    //onDraw() 就是 Android 自定义 View 的绘制入口。
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        //计算圆角半径:这里的 height 是当前 View 的高度。
        //为什么要除以 2？
        //因为我们希望进度条两端呈现半圆形。
        val radius = height / 2f
        rect.set(0f, 0f, width.toFloat(), height.toFloat())

        //drawRoundRect(矩形区域, 横向圆角半径, 纵向圆角半径, 画笔)
        //这句代码确定背景矩形的范围。
        canvas.drawRoundRect(rect, radius, radius, trackPaint)
        if (currentProgress <= 0f) {
            return
        }
//彩色进度的颜色
        progressPaint.color = when {
            currentProgress < 1f / 3f -> context.getColor(R.color.progress_green)//进度小于 33.33%
            currentProgress < 2f / 3f -> context.getColor(R.color.progress_orange)//进度小于 33.33%
            else -> context.getColor(R.color.progress_yellow)//进度大于等于 66.67%
        }

        //计算彩色进度的宽度  例如View 总宽度 = 300px，当前进度 = 0.5f
        //那么 width = 300 × 0.5 = 150px
        rect.set(
            0f,
            0f,
            width * currentProgress,
            height.toFloat())
        /*   绘制彩色框
           第一遍绘制：灰色背景。
           第二遍绘制：彩色进度。*/
        canvas.drawRoundRect(rect, radius, radius, progressPaint)

    }


    /*清理动画
    当 View 从当前 Window 中分离时，Android 会调用这个方法。

    因为如果 View 已经离开屏幕，动画还在持续运行，就可能造成不必要的资源消耗。
    * */
    override fun onDetachedFromWindow() {
        animator?.cancel()//取消正在执行的动画。
        animator = null//释放对动画对象的引用。


        super.onDetachedFromWindow()//调用父类对应的方法，完成父类的清理逻辑。
    }

}
/*
*
* 完整运行流程
1. 调用 setProgress()

   接收目标进度 0.8f，也就是 80%。
2. 检查进度范围

   通过 coerceIn() 确保进度在 0~1 之间。
3. 创建 ValueAnimator

   从当前进度逐渐变化到 80%，持续 450ms。
4. 更新 currentProgress

   动画不断产生新的 Float 数值。
5. 调用 invalidate()

   通知 Android 重新绘制 View。
6. 执行 onDraw()

   先绘制灰色背景，再根据当前进度绘制彩色部分。
7. 动画结束

   进度最终停留在 80%。
* */