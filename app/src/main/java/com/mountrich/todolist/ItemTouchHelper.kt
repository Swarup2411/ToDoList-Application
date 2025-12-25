package com.mountrich.todolist

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.mountrich.todolist.Adapters.ToDoListAdapter

class RecylerItemTouchHelper(val adapter: ToDoListAdapter) : ItemTouchHelper.SimpleCallback(0,
    ItemTouchHelper.LEFT or  ItemTouchHelper.RIGHT
){
    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder : RecyclerView.ViewHolder,
        target : RecyclerView.ViewHolder
    ): Boolean {
        return false
    }

    override fun onSwiped(
        viewHolder: RecyclerView.ViewHolder,
        direction: Int
    ) {
       val adapterPosition = viewHolder.adapterPosition
        if(direction == ItemTouchHelper.LEFT){
            val builder = AlertDialog.Builder(adapter.context)
            builder.setTitle("Delete Task")
            builder.setMessage("Are you sure you want to delete task ?")
            builder.setPositiveButton("Confirm") { dialog, _ ->
               adapter.deleteItem(adapterPosition)
            }
            builder.setNegativeButton("Cancel"){ dialog, _ ->
                adapter.notifyItemChanged(viewHolder.adapterPosition)
            }

            val dialog = builder.create()
            dialog.show()
        }else{
            adapter.editItem(adapterPosition)
        }
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
        lateinit var icon: Drawable;
        lateinit var background: ColorDrawable;
        val itemView = viewHolder.itemView
        val backCornerOffeset = 20

        if(dX > 0){
           icon = ContextCompat.getDrawable(adapter.context,R.drawable.baseline_edit_24)
            background = ColorDrawable(ContextCompat.getColor(adapter.context,R.color.colorPrimaryDark))
        }else{
            icon = ContextCompat.getDrawable(adapter.context,R.drawable.baseline_delete_24)
            background = ColorDrawable(Color.RED)
        }

        val iconMargin = (itemView.height - icon.intrinsicHeight)/2
        val iconTop = itemView.top - iconMargin
        val iconBottom = iconTop + icon.intrinsicHeight

        if(dX > 0 ){//Swapping to right
            val iconLeft = itemView.left + iconMargin
            val iconRights = itemView.left + iconMargin + icon.intrinsicWidth
            icon.setBounds(iconLeft,iconTop,iconRights,iconBottom)

            background.setBounds(itemView.left, itemView.top,
                itemView.left + dX.toInt(), itemView.bottom)


        }else if(dX < 0 ){//swapping to left
            val iconLeft = itemView.right - iconMargin - icon.intrinsicWidth
            val iconRights = itemView.right - iconMargin
            icon.setBounds(iconLeft,iconTop,iconRights,iconBottom)

            background.setBounds(itemView.right + dX.toInt() - backCornerOffeset,itemView.top,itemView.right,itemView.bottom)
        }
        else{
            background.setBounds(0,0,0,0)
        }

        background.draw(c)
        icon.draw(c)
    }



}