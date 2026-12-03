package com.drojian.mathgamemini.util

import android.health.connect.datatypes.PowerRecord
import com.drojian.mathgamemini.entity.BlankType
import com.drojian.mathgamemini.entity.MistakeRecord

object ReviewQuestionCalculator {

    //1.计算等号右侧的 正确结果答案
    fun resultOfEqualRight(record: MistakeRecord): Int{
        var answer = 0
        if (record.symbol=="+"){
            answer = record.leftNum+record.rightNum
        }else{
            answer = record.leftNum- record.rightNum
        }
            return answer
    }



    //根据挖空类型来计算空格处的答案
    //只能返回数字，但是不知答具体的位置，需要另外判断
    fun  resultOfBlankType(record: MistakeRecord): Int{
        val result: Int  = when(blankTypeStrToEnum(record)){
          BlankType.left -> record.leftNum
          BlankType.right -> record.rightNum
          BlankType.result -> resultOfEqualRight(record)
         //用枚举类型不用 else -> xxx了   因为不可能漏类型 会报错
      }
         return  result
    }


    //选择正确的位置展示这个答案
    //1.答案设置在结果处
    fun resultText(record: MistakeRecord,input: String): String{
        var result : String  = ""
        if (blankTypeStrToEnum(record) == BlankType.result){
            if (input.isEmpty()){
                result = "?"
            }else result = input
        }else{
            result = resultOfEqualRight(record).toString()
        }
     return result
    }


    //2、答案设置都在左数字
    fun leftText(record: MistakeRecord,input: String): String{
        var result : String  = ""
        if (blankTypeStrToEnum(record) == BlankType.left){ //如果挖空是结果位置
            if (input.isEmpty()){ //用户没有输入了东西
                result = "?"
            }else result = input
        }else{
            result = record.leftNum.toString()
        }
        return result

    }


//3、答案设置在右边的数字
    fun rightText(record: MistakeRecord,input: String): String{
    var result : String  = ""
    if (blankTypeStrToEnum(record) == BlankType.right){
        if (input.isEmpty()){
            result = "?"
        }else result = input
    }else{  //如果右边没挖空 显示原来数字
        result = record.rightNum.toString()
    }
      return result
    }


    //将数据库的 string -> 枚举类型
    private fun blankTypeStrToEnum(record: MistakeRecord): BlankType{
      return   BlankType.valueOf(record.emptyPosition)
    }




}