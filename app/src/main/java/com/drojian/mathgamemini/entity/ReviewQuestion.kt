package com.drojian.mathgamemini.entity

data class ReviewQuestion (
    val chapterId: Int, // 章节 id
    val levelId: Int, // 关卡 id
    val leftNum: Int, // 左边数字
    val rightNum: Int, // 右边数字
    val symbol: String, // 运算符加减乘除
    val emptyPosition: BlankType // 挖空位置

)



