package com.drojian.mathgamemini.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/*
*错题表实体类
* */
@Entity(
    tableName = "mistake_book",
    indices = [
        Index( //建唯一索引
            value =[
                "chapter_id",
                "level_id",
                "left_num",
                "right_num",
                "symbol",
                "empty_position"
            ],
            unique = true//当着六个字段完全一样意味是一道到错题
        )
    ]
)
data class MistakeRecord (
    @PrimaryKey(autoGenerate = true) //自增
    @ColumnInfo(name = "record_id")
    val recordId: Long = 0,

    @ColumnInfo(name = "chapter_id")
    val chapterId: Int,

    @ColumnInfo(name = "level_id")
    val levelId: Int,

    @ColumnInfo(name = "left_num")
    val leftNum: Int,

    @ColumnInfo(name = "right_num")
    val rightNum: Int,

    @ColumnInfo(name = "symbol")
    val symbol: String,

    @ColumnInfo(name = "empty_position") // 挖空位置列名
    val emptyPosition: String, // 保存 BlankType.name

    @ColumnInfo(name = "mistake_count") // 错误次数
    val mistakeCount: Int,

    @ColumnInfo(name = "last_mistake_time") // 最近错误时间
    val lastMistakeTime: Long
)
