package com.drojian.mathgamemini.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.drojian.mathgamemini.entity.Level
import com.drojian.mathgamemini.R
import com.drojian.mathgamemini.entity.Chapter
/*
*list是数据，item_level.xml 是界面，而这个 adapter 就是将数据和界面联合起来的桥梁
*
* */
class LevelAdapter (
    //构造函数接受外部的数据
    private val chapterId: Int,//当前属于第几章
    private val levelList: ArrayList<Level>,//当前章节的所有关卡数据
    private val openLevel: Int,         //当前章节可以挑战到第几关
    private val listener: OnLevelClick)//点击关卡时通知外部的监听器
    //LevelAdapter.LevelViewHolder 这个意思是这个 adapter 的泛型是自定义的布局标准写法背会
    : RecyclerView.Adapter<LevelAdapter.LevelViewHolder>() {


        //关卡控制器：保存布局中的控件
        // RecyclerView.ViewHolder(itemView)把自己的形参原封不动的直接传给父类的方法
         //itemView 就是就是当前某一个关卡的完整 View 布局。
        //将控件的引用 保存起来，方便后续的复用
    class LevelViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val numberText: TextView = itemView.findViewById(R.id.tv_level_num)//小关圆圈上的数字
        val nameText : TextView = itemView.findViewById(R.id.tv_level_name)

        //通关后的皇冠图案。
        val corwnImage: ImageView = itemView.findViewById(R.id.iv_level_crown)
        val numOnCorwn: TextView = itemView.findViewById(R.id.tv_num_on_crown)
    }

    /*
    *创建关卡页面，RecyclerView三个核心方法之一
    * */
    override fun onCreateViewHolder(
        parent: ViewGroup,//这里的parent就是 关卡View 所在的父容器。其实就是当前RecyclerView的自己。
        viewType: Int
    ): LevelViewHolder {
       val view = LayoutInflater.from(parent.context) //xml 转成 view 对象
           //inflate 三个参数，要加载的 xml，放在哪个父容器，是否直接添加进父容器中
           .inflate(R.layout.item_level,parent,false)
        return LevelViewHolder(view) //把创建的 view 交个 viewholder
    }

/*adapter 最核心的函数 绑定数据
对应的数据把绑定到对应的 viewholder 上去
* */
    override fun onBindViewHolder(
        holder: LevelViewHolder,//当前要设置数据的关卡布局
        position: Int           //当前关卡在列表中的位置 0开始
    ) {
       val context = holder.itemView.context //当前关卡的 view 的数据
       val  level = levelList[position]
        holder.numberText.text = level.id.toString()
        holder.nameText.text = level.name

        if(level.id <= openLevel){
            holder.numberText.setBackgroundResource(R.drawable.level_bg_open)
            holder.nameText.setTextColor(context.getColor(R.color.text_dark) )
        }else{
            holder.numberText.setBackgroundResource(R.drawable.level_bg_off)
            holder.nameText.setTextColor(context.getColor(R.color.text_gray))
        }

        //小于说明这一关已经通过，可以加上皇冠。
        if (level.id < openLevel){
            holder.corwnImage.visibility = View.VISIBLE//皇冠图片
            holder.numOnCorwn.visibility = View.VISIBLE//皇冠图片上的数字 1
        }else{
            holder.corwnImage.visibility = View.INVISIBLE
            holder.numOnCorwn.visibility = View.INVISIBLE
        }


    /*给每个关卡view 组件绑一个点击事件
    //但是这个点击事件 在 adapter 中不具体实现，只监听
        这相当于 MainActivity 告诉 Adapter：
        你发现用户点击关卡的时候，就通过 onLevelClick() 通知我。
    */
        holder.itemView.setOnClickListener {
            listener.onLevelClick(chapterId,level)//通知外部：用户点击了某个章节中的某个关卡了。
        }


    }


/*获取展示的 view 的关卡的数量
* */
    override fun getItemCount(): Int {
        return levelList.size
    }

/*
* 定义一个点击事件接口 谁想接受关卡的点击通知，必须实现这个方法
*  holder.itemView.setOnClickListener
* */
    interface OnLevelClick{
        fun onLevelClick(chapterId: Int,level: Level)
    }

}

