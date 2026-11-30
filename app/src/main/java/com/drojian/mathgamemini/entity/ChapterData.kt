package com.drojian.mathgamemini.entity

import android.content.Context
import com.drojian.mathgamemini.R

object ChapterData {

    fun getChapterAll(context: Context): ArrayList<Chapter>{

        // 加法章节的关卡
        val addLevels = ArrayList<Level>()
        addLevels.add(Level(1, context.getString(R.string.level_add_1), 7))
        addLevels.add(Level(2, context.getString(R.string.level_add_2), 7))
        addLevels.add(Level(3, context.getString(R.string.level_add_3), 7))
        addLevels.add(Level(4, context.getString(R.string.level_equal_5_1), 7))
        addLevels.add(Level(5, context.getString(R.string.level_equal_5_2), 7))

        // 减法章节的关卡
        val subLevels = ArrayList<Level>()
        subLevels.add(Level(1, context.getString(R.string.level_sub_1), 7))
        subLevels.add(Level(2, context.getString(R.string.level_sub_2), 7))
        subLevels.add(Level(3, context.getString(R.string.level_sub_3), 7))
        subLevels.add(Level(4, context.getString(R.string.level_sub_4), 7))


        val list = ArrayList<Chapter>()
        list.add(
            Chapter(1, context.getString(R.string.class_title1), "add", 5, 5,addLevels)
        )
        list.add(
            Chapter(2, context.getString(R.string.class_title2), "sub", 5, 4,subLevels)
        )

       return list
    }


    // // 根据章节 id 查找章节
    fun findChapterById(context: Context,chapterId: Int): Chapter?{
        for (chapter in getChapterAll(context)){
            if (chapter.id == chapterId){
                return chapter
            }
        }
        return null
    }


    //根据 章节 id 和关卡 id 查找关卡
    fun findLevelById(
        context: Context,
        chapterId: Int,
        levelId: Int
    ): Level?{
       //先找到章节
    val chapter = findChapterById(context,chapterId)
        ?: return null
 //遍历所有小关 找相同的
        for (level in chapter.levels){
            if(level.id ==levelId) return level
        }
        return null
    }




}

