package com.drojian.mathgamemini.entity

    class Chapter (
    val id: Int,      //章节数：大关
    val title: String,   //大关的标题
    val operation: String,  //加减
    val maxNumber: Int,   //最大数比如 5 以内的加减法 最大就是 5
    val levelCount: Int,   //这章节中有几个小圆圈：小关 一般 4-6个
    val levels: ArrayList<Level>// 本章所有小关的信息

)

