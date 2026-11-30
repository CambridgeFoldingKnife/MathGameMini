package com.drojian.mathgamemini.entity

class Level (
val id: Int, //每一个关卡里面所干个小题  这是第几道题
val name: String,  //改管
val questionCount: Int //小题数目 ：一般是 7 道
)

/*
后续创建新的关卡：其它的交给 chapter 类补充
Level(1, "加法 I",  7)
Level(2, "加法 II", 7)
* */