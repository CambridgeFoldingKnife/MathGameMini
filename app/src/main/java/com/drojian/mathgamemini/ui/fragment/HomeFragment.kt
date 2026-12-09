package com.drojian.mathgamemini.ui.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.entity.AnswerDialog
import com.drojian.mathgamemini.entity.ChapterData
import com.drojian.mathgamemini.entity.Level
import com.drojian.mathgamemini.ui.GoReviewActivity
import com.drojian.mathgamemini.ui.LevelActivity
import com.drojian.mathgamemini.ui.LevelAdapter

/*
* 首页 Fragment：顶栏 + 章节关卡列表
* 从之前的 MainActivity 中切分出来了
* */
class HomeFragment : Fragment(), LevelAdapter.OnLevelClick {

    private lateinit var crownText: TextView
    private lateinit var heartText: TextView
    private var heartCount = 5

    /*
    * Fragment 没有 setContentView
    * 用 onCreateView 把 xml 布局变成 View 返回给系统
    * */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    /*
    * 布局变成 View 之后才能 findViewById，所以拿控件的代码写在这里
    * */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        crownText = view.findViewById(R.id.tv_crown_num)
        heartText = view.findViewById(R.id.tv_heart_num)
    }

    /*====根据章节来加载每一章的题目
    * */
    private fun setupChapterList() {
        //1、拿到章节容器。Fragment 里拿控件用 requireView()
        val container = requireView().findViewById<LinearLayout>(R.id.ll_chapters)
        //每次刷新  清空一下旧章节
        container.removeAllViews()

        var totalCrown = 0

        val chapters = ChapterData.getChapterAll(requireContext())

        //遍历章节
        for (chapter in chapters) {
            // 循环判断当前章节是否解锁
            val chapterUnlocked = isChapterUnLocked(chapter.id)
            //锁住的关卡都变成 0，让所有关卡显示灰色
            val openLevel = if (chapterUnlocked) {  //如果当前章节已经解锁就判断该章节的开放关卡数量
                getChapterOpenLevel(chapter.id)
            } else {   //章节都没解锁，那关卡就是 0
                0    //因为LevelAdapter 定义的是根据 openLevel 判断关卡是否可以挑战
            }

            if (openLevel > 1) totalCrown += openLevel - 1

            //2、加载布局：layoutInflater 动态加载 xml 布局
            val section = layoutInflater.inflate(
                R.layout.view_chapter_section,//目标样式
                container,  //来承载这个View 的父布局
                false//暂时不放进父容器
            )

            //设置动态章节的题目
            val title = section.findViewById<TextView>(R.id.tv_chapter_title)
            title.text = chapter.title

            //设置旗子上样式
            val chapterFlag = section.findViewById<ImageView>(R.id.iv_chapter_flag)
            // 根据章节 id 设置旗子图标 绿的红的都有
            chapterFlag.setImageResource(
                if (chapter.id == 1) {
                    R.drawable.vector_ic_math_set_on_1
                } else {
                    R.drawable.vector_ic_math_set_on_2
                }
            )

            //设置旗子上哪个数字
            val chapterIndex = section.findViewById<TextView>(R.id.tv_chapter_index)
            chapterIndex.text = chapter.id.toString()

            //设置每一章自己的关卡列表
            val recycler = section.findViewById<RecyclerView>(R.id.rv_chapter_levels)

            //GridLayoutManager(上下文, 2) 表示： 使用网格布局，每一行显示两列。
            recycler.layoutManager = GridLayoutManager(requireContext(), 2)

            //每一章有自己的 openLevel
            recycler.adapter = LevelAdapter(
                chapter.id,   //获取章节 id
                chapter.levels,//获取这个章节 id 对应的所有的关卡信息
                openLevel,              //获取这个章节的已解锁的小关数
                this            //把当前的 Fragment 传给 adapter
            )
            //3、定义的章节布局放入 ll_chapters 容器里
            container.addView(section)

        } //------for 循环结束

        crownText.text = totalCrown.toString()
    }

    //获取当前的章节解锁了几道题目
    //保存的逻辑在关卡页面 通过了保存一下当前章节的小关数量
    private fun getChapterOpenLevel(chapterId: Int): Int {
        val key = "passed_level_chapter_${chapterId}"
        val sp = requireContext().getSharedPreferences("math_game", Context.MODE_PRIVATE)
        return sp.getInt(key, 1)
    }

    /* 判断某一章是否能解锁：
   1、看上一章是否解锁。
   2、解锁了看上一站的小关的通关数 是否大于设定的关卡数，＞了说明 ok。
    * */
    private fun isChapterUnLocked(chapterId: Int): Boolean {
        //第一章默认解锁 true
        if (chapterId == 1) return true
        //上一章节是否已经解锁：看能不能找到这个章节就行
        val preChapter = ChapterData.findChapterById(requireContext(), chapterId - 1) ?: return false
        //上一章解锁的小关卡的进度
        val preOpenLevel = getChapterOpenLevel(preChapter.id)
        // 上一章全部完成，下一章才解锁
        return preOpenLevel > preChapter.levelCount
    }

    //=======================点击打开关卡=======================================
    //从 onBindViewHolder 上面的事件监听器得到数据。
    override fun onLevelClick(chapterId: Int, level: Level) {
        //1.先判断本章是否解锁
        if (!isChapterUnLocked(chapterId)) {
            Toast.makeText(requireContext(), R.string.toast_finish_previous_chapter, Toast.LENGTH_SHORT).show()
            return
        }
        //判断本章该关卡是否解锁
        val openLevel = getChapterOpenLevel(chapterId)
        if (level.id > openLevel) {//点击的这一关虽然章节解锁了但是 关卡没解锁。
            Toast.makeText(requireContext(), R.string.level_locked_tip, Toast.LENGTH_SHORT).show()
            return
        }
        if (heartCount <= 0) {
            showNoHeartDialog()
            return
        }
        //如果是章节和关卡都 解锁的 跳转关卡页
        val intent = Intent(requireContext(), LevelActivity::class.java)
        //跳转关卡页时候传递章节数。在 levelActivity 页面中拿到这俩参数
        intent.putExtra("level_id", level.id)
        intent.putExtra("chapter_id", chapterId)
        startActivity(intent)
    }

    /*
    * 功能函数：没有爱心不让进下一关
     */
    private fun showNoHeartDialog() {
        //Fragment 里弹窗要传 requireActivity()，不能传 this
        AnswerDialog(requireActivity()).showNoHeart(
            onReview = {//跳转复习页面集训复习
                startActivity(Intent(requireContext(), GoReviewActivity::class.java))
            },
            onClose = {

            }
        )
    }

    //================读取进度刷新首页
    private fun refreshHomeProgress() {
        val sp = requireContext().getSharedPreferences("math_game", Context.MODE_PRIVATE)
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


/*
      第一步：MainActivity 创建 Adapter，循环渲染一个个关卡图标。
      第二步：RecyclerView 通过 levelAdapter 调用 onBindViewHolder() 渲染了所有的关卡，用户没有点击任何小关
            并不是现在就执行 onLevelClick()，只是给当前这个关卡 Item 提前安装一个点击监听器。
      第三步：用户点击xxx 章节的 第 2 关 执行业务代码
      第四步：通过接口回调通知 MainActivity：
            相当于在告诉 MainActivity用户刚刚点击了第 2 章的第 2 关，你来处理后续操作吧
      第五步：MainActivity 判断能不能进入关卡
* */