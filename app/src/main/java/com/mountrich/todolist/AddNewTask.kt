package com.mountrich.todolist

import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mountrich.todolist.Models.ToDoTask

class AddNewTask : BottomSheetDialogFragment() {
        companion object{
                public val TAG = "ActionBottomDialog"

                fun newInstance(): AddNewTask{
                        return AddNewTask()
                }
        }

        lateinit var newTaskText: EditText
        lateinit var newTaskSaveButton: Button
        lateinit var db: DBHelper



        override fun  onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
                setStyle(STYLE_NORMAL,R.style.DialogStyle)

        }

        override fun onCreateView(
                inflater: LayoutInflater,
                container: ViewGroup?,
                savedInstanceState: Bundle?
        ): View? {
                val view = inflater.inflate(R.layout.new_task,container,false)
                dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                return view
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                super.onViewCreated(view, savedInstanceState)

                newTaskText = view.findViewById<EditText>(R.id.task_text)
                newTaskSaveButton = view.findViewById<Button>(R.id.save_task_button)

                db = DBHelper(requireActivity())

                val bundle = arguments
                var isUpdate = false

                bundle?.let {
                        isUpdate = true
                        val task = it.getString("task", "")
                        newTaskText.setText(task)

                        if (task.isNotEmpty()) {
                                newTaskSaveButton.setTextColor(
                                        ContextCompat.getColor(requireContext(), R.color.colorPrimaryDark)
                                )
                        }
                }


                newTaskText.addTextChangedListener(object : TextWatcher {

                        override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int
                        ) {
                                // Called before text is changed
                        }

                        override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int
                        ) {
                                if (s.isNullOrBlank()) {
                                        newTaskSaveButton.isEnabled = false
                                        newTaskSaveButton.setTextColor(Color.GRAY)
                                } else {
                                        newTaskSaveButton.isEnabled = true
                                        newTaskSaveButton.setTextColor(
                                                ContextCompat.getColor(requireContext(), R.color.colorPrimaryDark)
                                        )
                                }

                        }

                        override fun afterTextChanged(s: Editable?) {
                                // Called after text is changed
                                val text = s.toString()
                                // Your logic here
                        }
                })


                newTaskSaveButton.setOnClickListener {
                        val text = newTaskText.text.toString()
                        if(isUpdate){
                                bundle?.getInt("id")?.let {
                                        db.updateTask(it, text)
                                }
                        }else{
                                db.insert(ToDoTask(task = text, status = 0))
                        }

                        dismiss()
                }
        }

        override fun onDismiss(dialog: DialogInterface) {
                super.onDismiss(dialog)

                val activity = activity
                (activity as? DialogCloseListener)?.handleDialogClose(dialog)

        }

}