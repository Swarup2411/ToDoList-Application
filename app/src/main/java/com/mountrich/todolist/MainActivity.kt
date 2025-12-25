package com.mountrich.todolist

import android.content.DialogInterface
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.mountrich.todolist.Adapters.ToDoListAdapter
import com.mountrich.todolist.Models.ToDoTask

class MainActivity : AppCompatActivity(), DialogCloseListener {

    lateinit var taskList: MutableList<ToDoTask>
    lateinit var db: DBHelper
    lateinit var toDoListAdapter: ToDoListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1️⃣ Initialize DB FIRST
        db = DBHelper(this)

        // 2️⃣ Fetch tasks
        taskList = db.getAllTask().toMutableList()
        taskList.reverse()

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3️⃣ Pass FragmentManager CORRECTLY
        toDoListAdapter = ToDoListAdapter(
            db = db,
            context = this,
            fragmentManager = supportFragmentManager,
            taskList = taskList
        )

        recyclerView.adapter = toDoListAdapter

        // 4️⃣ Swipe helper
        val itemTouchHelper = ItemTouchHelper(
            RecylerItemTouchHelper(toDoListAdapter)
        )
        itemTouchHelper.attachToRecyclerView(recyclerView)

        // 5️⃣ FAB
        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            AddNewTask.newInstance()
                .show(supportFragmentManager, AddNewTask.TAG)
        }

        // 6️⃣ Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }

    override fun handleDialogClose(dialog: DialogInterface) {
        taskList = db.getAllTask().toMutableList()
        taskList.reverse()
        toDoListAdapter.setTask(taskList)
    }
}
