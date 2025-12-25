package com.mountrich.todolist.Adapters

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import com.mountrich.todolist.AddNewTask
import com.mountrich.todolist.DBHelper
import com.mountrich.todolist.Models.ToDoTask
import androidx.fragment.app.FragmentManager
import com.mountrich.todolist.R


class ToDoListAdapter(
    var db: DBHelper,
    val context: Context,
    val fragmentManager: FragmentManager,
    var taskList: MutableList<ToDoTask>
)
: RecyclerView.Adapter<ToDoListAdapter.ToDoTaskViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType:Int) : ToDoTaskViewHolder{
        val view = LayoutInflater.from(context)
            .inflate(R.layout.task_layout,parent,false)
        return ToDoTaskViewHolder(view)

    }

    override fun onBindViewHolder(viewHolder: ToDoTaskViewHolder, position:Int){
        val currentTask = taskList.get(position)
        viewHolder.checkBox.setText(currentTask.task)
        viewHolder.checkBox.setOnCheckedChangeListener(null)
        viewHolder.checkBox.isChecked = toBoolean(currentTask.status)
        viewHolder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            db.updateStatus(currentTask.id, if (isChecked) 1 else 0)
        }

    }


    fun deleteItem(position: Int){
       val task =  taskList.get(position)
        db.deleteTask(task.id)
        taskList.removeAt(position)
        notifyItemRemoved(position)

    }

    fun editItem(position: Int){
        val item: ToDoTask = taskList.get(position)
        val bundle = Bundle()
        bundle.putInt("id",item.id)
        bundle.putString("task",item.task)

        val fragment = AddNewTask()
        fragment.arguments = bundle
        fragment.show(fragmentManager, AddNewTask.TAG)
    }
    fun toBoolean(num:Int): Boolean{
        return num != 0
    }
    override fun getItemCount():Int{
        return taskList.size
    }

    fun setTask(toDoList: List<ToDoTask>){
        taskList = toDoList.toMutableList()
        notifyDataSetChanged()
    }

    class ToDoTaskViewHolder(itemView:View) : RecyclerView.ViewHolder(itemView) {
        val checkBox = itemView.findViewById<CheckBox>(R.id.task_checkbox)
    }
}