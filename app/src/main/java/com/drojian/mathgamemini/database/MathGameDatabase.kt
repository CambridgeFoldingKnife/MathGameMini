package com.drojian.mathgamemini.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.drojian.mathgamemini.dao.MistakeQuestionDao
import com.drojian.mathgamemini.entity.MistakeRecord

// 应用数据库
@Database(
    entities = [MistakeRecord::class],
    version = 2,
    exportSchema = false
)
abstract class MathGameDatabase : RoomDatabase() {

    // 获取错题 dto
    abstract fun mistakeQuestionDao():  MistakeQuestionDao

    companion object {
        @Volatile
        private var database: MathGameDatabase? = null //私有构造

        // 获取数据库实例
        fun getDatabaseInstance(context: Context): MathGameDatabase {
            // 第一次检查
            if (database == null) {
                synchronized(this) {
                    //第二次
                    if (database == null) {
                        database = Room.databaseBuilder(
                            context.applicationContext,
                            MathGameDatabase::class.java,
                            "mathgame_mistakes.db"
                        ).fallbackToDestructiveMigration(dropAllTables = true) //调试时候，全部删除重建
                            .build()

                    }
                }
            }

            return database!!//非空断言表示数据库示例一定创建
        }
    }


}