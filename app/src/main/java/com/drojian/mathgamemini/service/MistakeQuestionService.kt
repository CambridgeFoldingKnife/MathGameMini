package com.drojian.mathgamemini.service.impl

import com.drojian.mathgamemini.entity.MistakeRecord

interface MistakeQuestionService {
    /*新增错题业务
    * */
    fun addMistakeQuestion(record: MistakeRecord)

    /*查询错题业务
    * */
    fun queryMistakeQuestion(onResult:(List<MistakeRecord>)-> Unit)


}