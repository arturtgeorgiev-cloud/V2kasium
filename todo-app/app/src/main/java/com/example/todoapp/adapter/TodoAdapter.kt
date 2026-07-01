package com.example.todoapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.R
import com.example.todoapp.data.TodoItem
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TodoAdapter(
    private val todos: MutableList<TodoItem>,
    private val onDelete: (TodoItem) -> Unit,
    private val onEdit: (TodoItem) -> Unit,
    private val onToggle: (TodoItem) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val item = todos[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int = todos.size

    inner class TodoViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val checkbox: CheckBox = itemView.findViewById(R.id.taskCheckbox)
        private val taskText: TextView = itemView.findViewById(R.id.taskText)
        private val taskDate: TextView = itemView.findViewById(R.id.taskDate)
        private val editBtn: ImageButton = itemView.findViewById(R.id.editBtn)
        private val deleteBtn: ImageButton = itemView.findViewById(R.id.deleteBtn)

        fun bind(item: TodoItem) {
            taskText.text = item.title
            checkbox.isChecked = item.isCompleted

            // Форматирование даты
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            taskDate.text = dateFormat.format(Date(item.createdAt))

            // Зачёркивание текста если задача завершена
            if (item.isCompleted) {
                taskText.paint.isStrikeThruText = true
            } else {
                taskText.paint.isStrikeThruText = false
            }

            checkbox.setOnCheckedChangeListener { _, _ ->
                onToggle(item.copy(isCompleted = checkbox.isChecked))
            }

            editBtn.setOnClickListener {
                onEdit(item)
            }

            deleteBtn.setOnClickListener {
                onDelete(item)
            }
        }
    }

    fun updateList(newTodos: List<TodoItem>) {
        todos.clear()
        todos.addAll(newTodos)
        notifyDataSetChanged()
    }
}