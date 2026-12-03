package com.drojian.mathgamemini.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.drojian.mathgamemini.entity.MistakeRecord;

import java.util.List;

@Dao
public interface MistakeQuestionDao {

    @Query(
            "select * from mistake_book " +
            "where chapter_id = :chapterId " +
            "and level_id = :levelId " +
            "and left_num = :leftNum " +
            "and right_num = :rightNum " +
            "and symbol = :symbol " +
            "and empty_position = :emptyPosition " +
            "limit 1" )
    MistakeRecord findByQuestion(
            int chapterId,
            int levelId,
            int leftNum,
            int rightNum,
            String symbol,
            String emptyPosition
    );

    //更新题目
    @Update
    void updateMistake(MistakeRecord record);

    //查询全部错题  时间降序排序
    @Query("select* from mistake_book order by last_mistake_time desc")
    List<MistakeRecord> queryAllMistake();

    // 插入一条错题（ 主键冲突就覆盖 没有就直接插）
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertMistake(MistakeRecord record);


}
