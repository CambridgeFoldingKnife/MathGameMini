package com.drojian.mathgamemini.service.impl

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.drojian.mathgamemini.data.local.MathGameDatabase
import com.drojian.mathgamemini.entity.MistakeRecord
import java.util.concurrent.Executors

class MistakeQuestionServiceImpl private constructor(context: Context): MistakeQuestionService{

    //获取 mapper
    private val mistakeQuestionDao = MathGameDatabase.getDatabaseInstance(context).mistakeQuestionDao()

    //Executors构造器创建一个单线程
    private val worker = Executors.newSingleThreadExecutor()

    //创建主线程
    private val mainHandle = Handler(Looper.getMainLooper())

  /*
    添加错题实现类
  * */
    override fun addMistakeQuestion(record: MistakeRecord) {
        worker.execute {


        //先查数据库是否已经有这道题
        val old = mistakeQuestionDao.findByQuestion(
            record.chapterId,
            record.levelId,
            record.leftNum,
            record.rightNum,
            record.symbol,
            record.emptyPosition
        )
      val now = System.currentTimeMillis()
      if (old ==null){ //没有记录过
          //插入数据
          val newRecord : MistakeRecord = record.copy(
              //设置新字段，不设置的就复制老数据
              recordId =0,//记录自增
              mistakeCount = 1,//第一次错就是 1
              lastMistakeTime = now
          )
          mistakeQuestionDao.insertMistake(newRecord)
      }else{//不是第一次错  修改次数和时间
          mistakeQuestionDao.updataMistake(
              old.copy(
                  mistakeCount = old.mistakeCount +1,
                  lastMistakeTime = now
              )
          )
      }
    }

  }


    /*
    查询全部错题的实现类
     这里的这种形式：onResult: (List<MistakeRecord>) -> Unit
     意思是这个方法的入参是一个函数，
     而这个参数函数
            方法名：onResult
            入参：List<MistakeRecord>
            返回值：是 void 的
     整个函数调用过程：
     1、我实现这个查询错题的函数 queryMistakeQuestion
     2、然后调用 dao 层的 queryAllMistake 方法，拿到查询结果 records
     3、然后执行回调方法 onResult 把 record 这个 list 扔进去。
     4、具体到时候那个 activity要拿到这个 list 集合 他只需要：
                                    1、定义变量：
                                    mistakeService: MistakeQuestionService
                                    2、创建业务接口实例
                                    mistakeService = MistakeQuestionServiceImpl.create(this)
                                    3、调用业务接口查询错题
                                    mistakeService.queryMistakeQuestions { records -> // records 是查出来的错题列表
                                     tipsText.text = "当前错题：${records.size} 道"
                                     这里面的{records->} 就是实现类回调函数 onResult

                                     这里也可以显示传递函数参数
                                      private fun showMistakes(records: List<MistakeRecord>)
                                      然后函数引用处扔进去： mistakeService.queryMistakeQuestions(::showMistakes)
     */
    override fun queryMistakeQuestion(onResult: (List<MistakeRecord>) -> Unit) {
        worker.execute {
            val records = mistakeQuestionDao.queryAllMistake()
            mainHandle.post {    //把结果返回给主线程。
                onResult(records)  //让调用方来实现这个 onRuselt()
            }
        }
    }

    //service单例
    // 单例模式
    companion object {

        @Volatile
        private var instance: MistakeQuestionService?= null

        fun getSingleInstance(context: Context): MistakeQuestionService{
            if(instance==null){
                synchronized(this){
                    if (instance==null)
                        instance= MistakeQuestionServiceImpl(context.applicationContext)
                }
            }
            return instance!! //加断言 一定不为空
        }
    }

}