package com.mountrich.todolist

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.fragment.app.FragmentActivity
import com.mountrich.todolist.Models.ToDoTask

class DBHelper(context: Context?): SQLiteOpenHelper(context,DB_NAME,null,DB_VERSION) {
    lateinit var db: SQLiteDatabase ;
    companion object{


        const val DB_NAME = "toDoDB"
        val DB_VERSION = 1
        val TABLE_NAME = "toDoTasks"
        val COL_ID = "_id"
        val COL_STATUS = "status"
        val COL_TASK = "task"
        val CREATE_TABLE_QUERY = "CREATE TABLE $TABLE_NAME " +
                "($COL_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COL_STATUS INTEGER,$COL_TASK TEXT)"

    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE_QUERY)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldTask: Int,
        newTask: Int
    ) {
        db?.execSQL("DROP TABLE  IF EXISTS $TABLE_NAME")
        onCreate(db)
    }



    fun insert(task: ToDoTask): Long {
        db = writableDatabase
        val values = ContentValues()
        values.put(COL_TASK,task.task)
        values.put(COL_STATUS,task.status)

        val result =   db.insert(TABLE_NAME,null,values)
        db.close()
        return result
    }

    fun getAllTask(): List<ToDoTask>{
        val taskList = mutableListOf<ToDoTask>()
        db = readableDatabase
                val cursor = db.query(TABLE_NAME,null,null,null,null,null,null,null)
                    if(cursor.moveToFirst()){
                        do{
                            val toDoTask = ToDoTask(
                                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                                task = cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK)),
                                status = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATUS))
                            )
                            taskList.add(toDoTask)
                        }while(cursor.moveToNext())
                    }

                cursor.close()
                db.close()

                return taskList

    }

    fun updateStatus(id:Int,status:Int): Int{
        db = writableDatabase
        val values = ContentValues().apply {
            put(COL_STATUS,status)
        }
        val rowAffected = db.update(TABLE_NAME,values,COL_ID+"=?",arrayOf(id.toString()))
        db.close()
        return rowAffected
    }

    fun updateTask(id: Int?, task: String):Int{
        db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TASK,task)
        }
        val rowAffected = db.update(TABLE_NAME,values,COL_ID+"=?",arrayOf(id.toString()))
        db.close()
        return rowAffected
    }

    fun deleteTask(id:Int):Int{
        db = writableDatabase
        val rowAffected =  db.delete(TABLE_NAME,COL_ID+"=?",arrayOf(id.toString()))
        db.close()
        return rowAffected
    }

}