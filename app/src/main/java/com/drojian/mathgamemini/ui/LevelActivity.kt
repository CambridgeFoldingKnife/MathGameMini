package com.drojian.mathgamemini.ui

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random
import androidx.activity.addCallback
import androidx.core.content.edit
import com.drojian.mathgamemini.entity.AnswerDialog
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.base.BaseActivity
import com.drojian.mathgamemini.entity.BlankType
import com.drojian.mathgamemini.entity.Chapter
import com.drojian.mathgamemini.entity.ChapterData
import com.drojian.mathgamemini.entity.Level
import com.drojian.mathgamemini.entity.MistakeRecord
import com.drojian.mathgamemini.service.MistakeQuestionService
import com.drojian.mathgamemini.service.impl.MistakeQuestionServiceImpl
import com.drojian.mathgamemini.util.ReviewQuestionCalculator

const val applesMaxNum = 3 //全局常量最多一行 3 个苹果

class LevelActivity : BaseActivity() {
    private lateinit var progressText: LevelProgress    // 顶部进度
    private lateinit var heartText: TextView  // 顶部红心
    private lateinit var leftNumber: TextView//被加数
    private lateinit var rightNumber: TextView//加数
    private lateinit var answerText: TextView//等式右边？
    private lateinit var leftApples: LinearLayout//左边操作数苹果
    private lateinit var rightApples: LinearLayout//右边苹果

    private lateinit var deleteButton: ImageView  //删除按钮
    private lateinit var checkButton: TextView //检查提交按钮
    private lateinit var skipButton: TextView//跳过按钮
    private lateinit var hintButton: ImageView//提示按钮。

    private lateinit var currtenLevel: Level //当前关卡

    private lateinit var currentChapter: Chapter//存储当前的章节

    private lateinit var operatorText: TextView//当前关卡的操作符

    private lateinit var comboCorrectView: View //连对 3 道的动画
    private lateinit var comboCorrectText: TextView//绿色气泡
    private var answer = ""  //用户答案
    private var levelId = 1//当前关卡 id

    private var chapterId = 1
    private var maxAnswerLength = 2  //答案最多几位
    private var maxNumber = 5//当前关卡的最大数字 起始 是5 以内加减法
    private var totalQuestions = 7//没小关 7 道题
    private var cunrrentQusetions = 1 //当前的关卡数
    private var leftValue = 0
    private var rightValue = 0
    private var correctAnswer = 0 //当前关卡的正确答案
    private var heartCount = 5//剩余红心
    private var wrongTimes = 0//失败过几次
    private var showingCorrect = false//是否已经显示过正确答案 标记位
    private var isShowGood = false//是否已经显示good动画
    private var contiuneYes = 0  //最大连续做对的题目数量连着答对 3和6会出来狗头 棒棒
    private var reviewRecords = ArrayList<MistakeRecord>()//错题集合
    private var isReviewMode = false // 当前是不是复习页儿
    private var reviewCorrectCount = 0//复习中一次答对的题目数


    // 整个小关是否已经弹过第一次做错底部弹窗
// 只在 onCreate 默认 false，不在 newQuestions() 重置
    private var hasShownFirstWrongTip = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level)
        //处理沉浸式状态栏
        applySystemBarPadding(
            findViewById(R.id.top_space),
            findViewById(R.id.bottom_space)
        )
        //读取关卡配置
        levelId = intent.getIntExtra("level_id", 1)
        chapterId = intent.getIntExtra("chapter_id", 1)
        isReviewMode = intent.getBooleanExtra("review_mode", false)

        val chapter = ChapterData.findChapterById(this, chapterId)
        if (chapter == null) {
            finish()//关闭 直接到首页
            return
        }
        val level = ChapterData.findLevelById(this, chapterId, levelId)

        if (level == null) {
            finish()
            return
        }
        currtenLevel = level
        // 保存当前章节，后面出题要用 operation 和 maxNumber
        currentChapter = chapter
        maxNumber = currentChapter.maxNumber

        totalQuestions = currtenLevel.questionCount

        //当前章节可能出现的最大答案
        val maxAnswer = if (currentChapter.operation == "add") {
            currentChapter.maxNumber * 2
        } else {
            currentChapter.maxNumber
        }

        //键盘可以输入的最大位数
        maxAnswerLength = maxAnswer.toString().length

        progressText = findViewById(R.id.tv_progress)
        heartText = findViewById(R.id.tv_heart)
        leftNumber = findViewById(R.id.tv_left_num)
        rightNumber = findViewById(R.id.tv_right_num)
        answerText = findViewById(R.id.tv_answer)

        leftApples = findViewById(R.id.ll_apple_left)
        rightApples = findViewById(R.id.ll_apple_right)

        deleteButton = findViewById(R.id.iv_delete)
        checkButton = findViewById(R.id.btn_check)
        skipButton = findViewById(R.id.btn_skip)
        hintButton = findViewById(R.id.iv_hint) //提示按钮灯泡

        operatorText = findViewById(R.id.tv_plus)//找到小题运算符 + - x /
        /*
            ==============设置连胜 狗头动画
        * */
        //找到题目和键盘的布局
        val area = findViewById<FrameLayout>(R.id.fl_play_area)
        //xml 布局转对象，comboCorrectView是整个罩子区域
        comboCorrectView = layoutInflater.inflate(
            R.layout.view_combo_correct,
            area,
            false
        )
        //绿色气泡位置
        comboCorrectText = comboCorrectView.findViewById(R.id.tv_combo_text)
        //连胜动画覆盖题目和键盘的位置
        area.addView(
            comboCorrectView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        comboCorrectView.visibility = View.GONE


        /*
        * getstring 是 content 包下用来填充 string 中占位符用的
        * content 包
        *
        * 爱心的初始化放在这个 sp 容器中，如果没有就初始化为 5
        * */
        val sp = getSharedPreferences("math_game", MODE_PRIVATE)
        heartCount = sp.getInt("hearts", 5)

        heartText.text = getString(R.string.heart_format, heartCount)//初始化爱心 5 个
        //判断是否是复习状态
        if (isReviewMode) {
            startReviewMode()
        } else {
            newQuestions()
        }


//======================退出本关卡逻辑===
        //  左上角关闭按钮弹出弹窗
        findViewById<TextView>(R.id.tv_close).setOnClickListener {
            showQuitDialog()
        }

        // 系统返回键也弹放弃本关弹窗
        onBackPressedDispatcher.addCallback(this) {
            showQuitDialog()
        }

        //提示灯泡 按钮
        hintButton.setOnClickListener {
            //todo:提示功能未开发
            Toast.makeText(this, R.string.toast_hint_todo, Toast.LENGTH_SHORT).show()
        }
        //给数字键加上对应的数字 0-9
        bindNumber(findViewById(R.id.btn_0), "0")
        bindNumber(findViewById(R.id.btn_1), "1")
        bindNumber(findViewById(R.id.btn_2), "2")
        bindNumber(findViewById(R.id.btn_3), "3")
        bindNumber(findViewById(R.id.btn_4), "4")
        bindNumber(findViewById(R.id.btn_5), "5")
        bindNumber(findViewById(R.id.btn_6), "6")
        bindNumber(findViewById(R.id.btn_7), "7")
        bindNumber(findViewById(R.id.btn_8), "8")
        bindNumber(findViewById(R.id.btn_9), "9")

        //回退数字绑定点击事件
        deleteButton.setOnClickListener {
            if (answer.isNotEmpty()) {//有答案
                answer = answer.substring(0, answer.length - 1)
                updateAnswerView()
            }
        }


        // 初始显示 ?，隐藏三个按钮
        updateAnswerView()

        skipButton.setOnClickListener {
            Toast.makeText(this, R.string.key_skip, Toast.LENGTH_SHORT).show()
        }

        //检查按钮
        checkButton.setOnClickListener {
            //结束这个点击事件监听器，防止重复点击。
            if (isShowGood) {
                return@setOnClickListener
            }

            if (showingCorrect) {// 正确答案弹窗正在显示 键盘检查按钮不负责继续
                Toast.makeText(this, R.string.toast_click_continue, Toast.LENGTH_SHORT).show()
            } else if (answer.isEmpty()) {
                Toast.makeText(this, R.string.toast_input_answer, Toast.LENGTH_SHORT).show()
            } else {
                val userAnswer = answer.toInt()
                if (userAnswer == correctAnswer) { //用户答案正确

                    // 进行连续答对题的判断 3 6
                    handleCorrectAnswer()

                } else { //用户答案错误
                    handleWrongAnswer() //判断第几次错，逻辑不一样
                }
            }
        }

    }// ========================= onCreate结束================================


    /*
    处理题目答对的逻辑*/
    private fun handleCorrectAnswer() {
        isShowGood = true
        //处理复习关卡逻辑：复习页儿 也是第一次答对才加爱心
        if (isReviewMode && wrongTimes == 0) {
            reviewCorrectCount += 1

            if (reviewCorrectCount % 3 == 0) { //每答对三道题就加爱心
                if (heartCount < 5) {
                    heartCount += 1
                    saveHearCount()   //存sp
                    heartText.text = getString(R.string.heart_format, heartCount)  //刷新顶部
                }

                isShowGood = false   //解锁检查按钮
                //弹窗 点 继续 再进下一题
                AnswerDialog(this).showAddHeart {
                    goNextQuestion()
                }
                return
            }
        }


        //连胜逻辑  复习页不显示连胜
        if (wrongTimes == 0)
            contiuneYes += 1
        else
            contiuneYes = 0

        var showCombo = false
        if (contiuneYes == 3 || contiuneYes == 6) {
            if (!isReviewMode) {
                showCombo = true
            }
        }
        if (showCombo) {
            showContiuneYesDog()
        } else {//普通胜利 good 一下
            showingGood()
        }
        val delayTime = if (showCombo) 3250L else 1000L
        //检查按钮延迟动画
        checkButton.postDelayed({
            isShowGood = false
            goNextQuestion()
        }, delayTime)

    }

    /*==============展示连胜 狗头动画入场
    * */
    private fun showContiuneYesDog() {
        comboCorrectText.text = getString(R.string.combo_title, contiuneYes)

        comboCorrectView.animate().cancel() //如果上一个动画没结束，直接取消掉

        comboCorrectView.visibility = View.VISIBLE

        //设置动画 进场时间 消失时间等
        comboCorrectView.alpha = 1f  //不透明度是 1f = 全显示
        comboCorrectView.translationX = 0f
        comboCorrectView.translationY = 0f

        val dogimage = comboCorrectView.findViewById<ImageView>(R.id.iv_combo_dog)
        dogimage.animate().cancel()//狗动画取消
        //获取屏幕宽度 让狗从屏幕左边画出来
        val screenWidth = resources.displayMetrics.widthPixels.toFloat()
        dogimage.translationX = -screenWidth
        dogimage.alpha = 1f

        comboCorrectText.translationX = -80f
        comboCorrectText.alpha = 0f

        //1、狗立马出来 0 - 1s
        dogimage.animate()
            .translationX(0f)
            .setDuration(1000)
            .start()
        //2、绿色气泡一个 1s - 2s
        comboCorrectView.postDelayed({
            comboCorrectText.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(1000)
                .start()
        }, 1000)
        //3.气泡消失2s - 3s
        comboCorrectView.postDelayed({
            comboCorrectText.animate()
                .alpha(0f)
                .setDuration(1000)
                .start()
        }, 2000)

        //4、狗消失 3s - 4s
        comboCorrectView.postDelayed({
            dogimage.animate()
                .translationX(-screenWidth)
                .alpha(0f)
                .setDuration(1000)
                .withEndAction {
                    comboCorrectView.visibility = View.GONE
                    dogimage.translationX = 0f
                    dogimage.alpha = 1f
                    comboCorrectText.translationX = 0f
                    comboCorrectView.alpha = 1f
                }
                .start()
        }, 3000)


    }


    /*在关卡页放弃 本小题点击之后的多种选择
    * */
    private fun showQuitDialog() {
        AnswerDialog(this).showQuit(
            onGiveUp = {  // 先问原因，不直接退出
                showWhyQuitDialog()
            }, //放弃关闭本页面
            onContinue = { },    //继续无事发生：弹窗关闭，已在 answerDialog中写了
            onFeedBack = {  //在输入框输入建议之后，点击提交弹窗
                AnswerDialog(this).showFeedback { feedback ->
                    Toast.makeText(this, R.string.toast_feedback_submitted, Toast.LENGTH_SHORT)
                        .show()
                }
            }
        )
    }

    /*处理上面的放弃选项的逻辑
          放弃原因
    * */
    fun showWhyQuitDialog() {
        AnswerDialog(this).showWhyQuit(
            onReason = {
//            //后续可以记录原因值，现在不记录直接关闭关卡页
                    reason ->
                finish()
            }, onFeedback = { //为什么放弃弹窗中的关闭弹窗逻辑，这里需要弹出编辑框然后 点击提交之后需要关闭关卡页
                AnswerDialog(this).showFeedback { feedback ->
                    Toast.makeText(this, R.string.toast_feedback_submitted_2, Toast.LENGTH_SHORT)
                        .show()
                    finish()
                }
            }

        )

    }


    /*
    * 用来生成最新的题目==============================================
    * */
    private fun newQuestions() {
        if (isReviewMode) {
            showReviewQuestion()
            return
        }

        when (currentChapter.operation) {
            "add" -> creatAddQuestion()
            "sub" -> createSubQuestion()
        }

        leftNumber.text = leftValue.toString()
        rightNumber.text = rightValue.toString()
        //展示苹果
        showApples(leftValue, rightValue)
        answer = ""
        updateAnswerView()  //更新键盘状态
//重置 错误状态 和 显示正确答案弹窗
        wrongTimes = 0
        showingCorrect = false
        //顶部的进度 动画。
        val progress = (cunrrentQusetions - 1).toFloat() / totalQuestions
        progressText.setProgress(progress)
    }


    //加法题目
    private fun creatAddQuestion() {
        leftValue = Random.nextInt(0, maxNumber + 1)
        rightValue = Random.nextInt(0, maxNumber + 1)
        correctAnswer = leftValue + rightValue

        operatorText.text = "+"
    }

    //减法题目
    private fun createSubQuestion() {
        leftValue = Random.nextInt(0, maxNumber + 1)//被减数
        rightValue = Random.nextInt(0, leftValue + 1)//减数
        correctAnswer = leftValue - rightValue
        operatorText.text = "-"

    }

    /*
    ====================== 复习页 设置======================
    * */
    private fun startReviewMode() {
        val mistakeService = MistakeQuestionServiceImpl.getSingleInstance(this)
        //查询出来之后 回调
        mistakeService.queryMistakeQuestion { records ->
            reviewRecords = ArrayList(records)

            //如果不足七道题 补
            sevenQuestion()

            //初始化新页面的属性
            totalQuestions = reviewRecords.size
            cunrrentQusetions = 1
            reviewCorrectCount = 0
            //加载进度条
            progressText.setProgress(0f)

            newQuestions()

        }
    }

    //七道题
    private fun sevenQuestion() {
//           if错要写 while
        //         if (reviewRecords.size>7){
//             reviewRecords.take(7) //只要七个
//         }

        while (reviewRecords.size > 7) {
            reviewRecords.removeAt(reviewRecords.size - 1)
        }
        if (reviewRecords.size >= 7) return

        while (reviewRecords.size < 7) {
            //补满七道题，就用本章节的题目 例如第二章就用第二章的
            val currentChapter =
                ChapterData.findChapterById(this, chapterId) ?: ChapterData.getChapterAll(this)[0]
            val left: Int
            val right: Int
            if (currentChapter.operation == "sub") { //最多差是 0
                left = Random.nextInt(0, currentChapter.maxNumber + 1)
                right = Random.nextInt(0, left + 1)
            } else {
                left = Random.nextInt(0, currentChapter.maxNumber + 1)
                right = Random.nextInt(0, currentChapter.maxNumber + 1)
            }
            val symbol = if (currentChapter.operation == "add") "+" else "-"
            reviewRecords.add(
                MistakeRecord(
                    chapterId = currentChapter.id,
                    levelId = 1,
                    leftNum = left,
                    rightNum = right,
                    symbol = symbol,
                    emptyPosition = BlankType.result.name,
                    mistakeCount = 1,
                    lastMistakeTime = System.currentTimeMillis()

                )
            )
        }
    }

    //计算一下复习页的最大答案长度---制裁一下用户，操作数的长度和答案长度不一样。
    private fun reviewQuestionMaxLength(): Int {
        var maxLength = -1
        for (record in reviewRecords) {
            val maxValue = maxOf(
                record.leftNum,
                record.rightNum,
                ReviewQuestionCalculator.resultOfEqualRight(record)
            )
            if (maxValue.toString().length > maxLength) {
                maxLength = maxValue.toString().length
            }
        }
        return maxLength
    }

    //展示当前的复习题
    private fun showReviewQuestion() {
        val record = reviewRecords[cunrrentQusetions - 1] //获取当前小关第一道题，就是列表中第几个数据一一对应
        leftValue = record.leftNum
        rightValue = record.rightNum

        //这是当前空位的答案
        correctAnswer = ReviewQuestionCalculator.resultOfBlankType(record)

        operatorText.text = record.symbol

        leftApples.visibility = View.INVISIBLE
        rightApples.visibility = View.INVISIBLE

        answer = ""
        wrongTimes = 0
        showingCorrect = false

        updateAnswerView()//刷新一个页面
        //进度栏
        progressText.setProgress((cunrrentQusetions - 1).toFloat() / totalQuestions)


    }


    //刷新答案和按钮的显示：分普通关卡和复习关卡=======================
    private fun updateAnswerView() {
        if (isReviewMode) {//是复习关卡
            if (reviewRecords.isNotEmpty()) {
                val record = reviewRecords[cunrrentQusetions - 1]
                leftNumber.text = ReviewQuestionCalculator.leftText(record, answer)
                rightNumber.text = ReviewQuestionCalculator.rightText(record, answer)
                answerText.text = ReviewQuestionCalculator.resultText(record, answer)

            } else {  //用户没填答案
                answerText.text = "?"
            }

        } else {//普通关卡
            if (answer.isEmpty()) {
                answerText.text = "?"
            } else {
                answerText.text = answer
            }
        }

        //按键的显示逻辑都是一样的
        if (answer.isEmpty()) {
            deleteButton.visibility = View.INVISIBLE
            skipButton.visibility = View.INVISIBLE
            checkButton.visibility = View.INVISIBLE
        } else {

            deleteButton.visibility = View.VISIBLE
            skipButton.visibility = View.VISIBLE
            checkButton.visibility = View.VISIBLE
        }
    }


    //错误判断:第一次错或者第二次错
    private fun handleWrongAnswer() { //走到这儿一定是错了
        //复习关卡的错题逻辑
        if (isReviewMode) {
            if (wrongTimes == 0) {  //复习题第一次错
                wrongTimes = 1
                answer = ""            //答案重置
                showWrongTip()
                updateAnswerView() //刷新布局页
            } else {
                wrongTimes = 2
                showingCorrect = true
                showCorrectAnswerDialog()
                answer = ""
                updateAnswerView()
            }
            return
        }

        //其他普通关卡逻辑
        if (wrongTimes == 0) {//第一次答题错
            contiuneYes = 0 //清空连胜数量
            wrongTimes = 1
            if (heartCount > 0) {
                heartCount -= 1
                saveHearCount()  //扣心之后把心的数量保存下来
                heartText.text = getString(R.string.heart_format, heartCount)
            }
            //一道题错一次  注入 service 对象， 添加错题记录
            val mistakeQuestionService: MistakeQuestionService =
                MistakeQuestionServiceImpl.getSingleInstance(this)
            mistakeQuestionService.addMistakeQuestion(
                MistakeRecord(
                    chapterId = chapterId,
                    levelId = levelId,
                    leftNum = leftValue,
                    rightNum = rightValue,
                    symbol = operatorText.text.toString(),
                    emptyPosition = BlankType.result.name,
                    mistakeCount = 1,
                    lastMistakeTime = System.currentTimeMillis()
                )
            )
            // 整个小关（七道题）里 第一次做错：弹底部鼓励弹窗
            if (!hasShownFirstWrongTip) {
                hasShownFirstWrongTip = true
                AnswerDialog(this).showFirstWrong()
            } else {//不是整个关卡的第一次错误：后续又有第一次错
                showWrongTip()
            }
            answer = ""
            updateAnswerView()
        } else {   //一道题的第二次错
            wrongTimes = 2
            showingCorrect = true
            //弹正确答案
            showCorrectAnswerDialog()
            answer = ""
            updateAnswerView()
        }
    }

    /*答错题了就保存在 爱心数量这个 sp 容器中
    * */
    private fun saveHearCount() {
        val sp = getSharedPreferences("math_game", MODE_PRIVATE)
        val editor = sp.edit()
        editor.putInt("hearts", heartCount).apply()
    }

    /*展示正确答案底部弹窗
    * */
    private fun showCorrectAnswerDialog() {
        val answerDialog = AnswerDialog(this)

        answerDialog.showCorrectAnswer(correctAnswer) {
            goNextQuestion()
        }
    }

    /*顶部的黄色警告弹窗====
    * */
    private fun showWrongTip() {
        val toast = Toast(this)
        toast.duration = Toast.LENGTH_SHORT
        toast.view = layoutInflater.inflate(R.layout.answer_wrong_tips, null)

        val topOffset = resources.getDimensionPixelSize(R.dimen.dp_96)
        toast.setGravity(
            Gravity.TOP or Gravity.CENTER_HORIZONTAL,
            0,
            topOffset
        )
        toast.show()

    }

    /*进入下一题逻辑
    * */
    private fun goNextQuestion() {
        //判断是否复习页
        if (isReviewMode) {
            //todo:加爱心逻辑后面再写
            if (cunrrentQusetions >= totalQuestions) { //复习关卡做对了
                finishReview(reviewCorrectCount)  //结束复习
                return
            }

            cunrrentQusetions += 1
            newQuestions()
            return
        }

        if (heartCount <= 0) {
            showNoHeartDialog()
            return
        }
        if (cunrrentQusetions >= totalQuestions) {//这 7 道题都做完了 下一关
            //保存当前的关卡数
            savePassedLevel()

            val intent = Intent(this, ResultActivity::class.java) // 创建跳转
            intent.putExtra("level_id", levelId) // 把当前关卡传过去
            intent.putExtra("chapter_id", chapterId)//章节数也传过去
            startActivity(intent) // 打开结果页
            finish() // 关闭答题页
            return // 结束当前方法
        }
        //走到这儿，说明还有爱心 还有题
        cunrrentQusetions += 1
        newQuestions()
    }

    //复习 结算的提示框
    private fun finishReview(reviewCorrectCount: Int) {
        Toast.makeText(
            this, getString(R.string.toast_review_success, reviewCorrectCount),
            Toast.LENGTH_SHORT
        ).show()

        finish()

    }


    /*通一小关后保存当前关卡数
    * */
    private fun savePassedLevel() {
        val nextLevelId = levelId + 1
        //每一章都独立保存
        val key = "passed_level_chapter_${chapterId}"

        val sp = getSharedPreferences("math_game", MODE_PRIVATE)
        val nowLevel = sp.getInt(key, 1)

        if (nextLevelId > nowLevel) {
            sp.edit {
                putInt(key, nextLevelId)
            }
        }

    }


    /*展示没有红心了的弹窗
 * */
    private fun showNoHeartDialog() {
        AnswerDialog(this).showNoHeart(
            onReview = {
                //跳转到确定复习页
                val intent = Intent(this, GoReviewActivity::class.java)
                intent.putExtra("chapter_id", chapterId)
                intent.putExtra("level_id", levelId)
                startActivity(intent)
                //  Toast.makeText(this, "复习功能待开发", Toast.LENGTH_SHORT).show()
                finish()
            },
            onClose = {
                finish()
            }
        )

    }


    //绑定数字--拼到答案后面
    private fun bindNumber(button: TextView, number: String) {
        button.setOnClickListener {
            if (showingCorrect) {//已经是第二次出现错误了
                Toast.makeText(this, R.string.toast_click_continue, Toast.LENGTH_SHORT).show()
            } else if (answer.length < maxAnswerLength) {
                //没到打最大位数，按的数字拼接在后面
                answer = answer + number
                updateAnswerView()
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.toast_max_length, maxAnswerLength),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    }


    //展示苹果图案。
    private fun showApples(leftCount: Int, rightCount: Int) {
        leftApples.removeAllViews()
        rightApples.removeAllViews()
        addAppleRow(leftApples, leftCount)
        addAppleRow(rightApples, rightCount)

    }

    //按照一行一行来添加苹果
    private fun addAppleRow(parent: LinearLayout, count: Int) {
        var appleIndex = 0 //当前 苹果数

        while (appleIndex < count) {
            var row = LinearLayout(this)
            // 把这一行加进竖向的苹果容器
            parent.addView(row)

            var inRowNum = 0//当前这一行里已经放了几个苹果
            while (inRowNum < applesMaxNum && appleIndex < count) {
                addApple(row)
                appleIndex += 1
                inRowNum += 1
            }
        }
    }

    //添加苹果图像逻辑
    /*getDimensionPixelSize：换算成用户手机的当前像素值，不建议直接写 30dp


    * */
    private fun addApple(parent: LinearLayout) {
        val image = ImageView(this)
        image.setImageResource(R.drawable.vector_ic_apple)

        val width = resources.getDimensionPixelSize(R.dimen.dp_30)
        val height = resources.getDimensionPixelSize(R.dimen.dp_34)
        //子控件在父容器怎摆放问题必须和父容器布局一致：Linearlayout
        //我的宽高多少啊，有没有边距啊
        val params = LinearLayout.LayoutParams(width, height)
        params.marginEnd = resources.getDimensionPixelSize(R.dimen.dp_2)
        image.layoutParams = params

        parent.addView(image)

    }


    /*显示 good 做对题了动画  大大的Good
    * */
    private fun showingGood() {
        // 1. 获取 Activity 根布局
        val root = findViewById<ViewGroup>(android.R.id.content)

        // 2. 创建图片
        val image = ImageView(this)
        image.setImageResource(R.drawable.pic_correct_good)

        // 3. 设置图片大小
        val width = (resources.displayMetrics.widthPixels * 0.45f).toInt()

        // 4. 设置图片居中
        val params = FrameLayout.LayoutParams(
            width,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        params.topMargin = 450
        params.gravity = Gravity.CENTER_HORIZONTAL

        // 5. 把图片添加到界面
        root.addView(image, params)

        // 6. 播放动画
        image.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(0f)
            .setDuration(800)
            .withEndAction {
                root.removeView(image)
            }
            .start()

    }

    /*   todo： 动画进阶版  有放大和淡出效果 后续熟悉理解
    private fun showingGood() {
        val root = findViewById<ViewGroup>(android.R.id.content)
        val image = ImageView(this)
        image.setImageResource(R.drawable.pic_correct_good)
        image.scaleType = ImageView.ScaleType.FIT_START
        image.adjustViewBounds = true

        val width = (resources.displayMetrics.widthPixels * 0.45f).toInt()

        val params = FrameLayout.LayoutParams(
            width,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        params.topMargin = 450
        params.gravity = Gravity.CENTER_HORIZONTAL

        root.addView(image, params)

        image.scaleX = 0.5f
        image.scaleY = 0.5f
        image.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(250)
            .withEndAction {
                image.animate()
                    .alpha(0f)
                    .setDuration(350)
                    .withEndAction {
                        root.removeView(image)
                    }
                    .start()
            }
            .start()

    }*/


    //todo 多语言切换时候调用
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

    }

}