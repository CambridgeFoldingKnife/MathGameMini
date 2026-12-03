package com.drojian.mathgamemini.service.impl

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.drojian.mathgamemini.data.local.MathGameDatabase
import com.drojian.mathgamemini.entity.MistakeRecord
import com.drojian.mathgamemini.service.MistakeQuestionService
import java.util.concurrent.Executors

class MistakeQuestionServiceImpl private constructor(context: Context): MistakeQuestionService {

    //获取 mapper
    private val mistakeQuestionDao = MathGameDatabase.getDatabaseInstance(context).mistakeQuestionDao()

    //用Executors构造器创建一个单线程
    private val worker = Executors.newSingleThreadExecutor()

    //创建主线程
    //andorid 中所有的关于ui 的操作和刷新都必须放在主线程中  否则会崩溃报错：CalledFromWrongThreadException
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
          mistakeQuestionDao.updateMistake(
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
     意思是这个方法入参是一个函数，    类似：   （）->（）  意思就是入参和返回都不需要
                                          （）-> string   返回值是一个 string  入参不需要
     而这个参数函数：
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

                                  ps： 这里也可以显示传递函数参数
                                      定义个：private fun showMistakes(records: List<MistakeRecord>)
                                      然后在函数引用处扔进去： mistakeService.queryMistakeQuestions(::showMistakes)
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
    companion object {

        @Volatile
        private var instance: MistakeQuestionService? = null
        //这里的 context 是 app 想操作系统交流的桥梁，通过它回去系统底层的权限：网络、数据库、文件。。。。

        fun getSingleInstance(context: Context): MistakeQuestionService{
            if(instance==null){
                synchronized(this){
                    if (instance==null)
                        instance= MistakeQuestionServiceImpl(context.applicationContext) //将 context 强制设置为应用级别的 context 避免内存泄露
                }
            }
            return instance!! //加断言 一定不为空
        }
    }

}