package com.example.todoapp

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.adapter.TodoAdapter
import com.example.todoapp.data.TodoItem
import com.example.todoapp.storage.StorageManager

class MainActivity : AppCompatActivity() {
    private lateinit var taskInput: EditText
    private lateinit var addBtn: Button
    private lateinit var tasksRecycler: RecyclerView
    private lateinit var emptyText: TextView
    private lateinit var taskCountText: TextView
    private lateinit var adapter: TodoAdapter
    private lateinit var storageManager: StorageManager
    private val todos = mutableListOf<TodoItem>()
    private var editingItem: TodoItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initViews()
        setupAdapter()
        setupListeners()
        loadTodos()
    }

    private fun initViews() {
        taskInput = findViewById(R.id.taskInput)
        addBtn = findViewById(R.id.addBtn)
        tasksRecycler = findViewById(R.id.tasksRecycler)
        emptyText = findViewById(R.id.emptyText)
        taskCountText = findViewById(R.id.taskCountText)
        storageManager = StorageManager(this)
        tasksRecycler.layoutManager = LinearLayoutManager(this)
    }

    private fun setupAdapter() {
        adapter = TodoAdapter(
            todos,
            onDelete = { deleteTask(it) },
            onEdit = { editTask(it) },
            onToggle = { toggleTask(it) }
        )
        tasksRecycler.adapter = adapter
    }

    private fun setupListeners() {
        addBtn.setOnClickListener {
            val text = taskInput.text.toString().trim()
            if (text.isNotEmpty()) {
                if (editingItem != null) {
                    updateTask(text)
                } else {
                    addTask(text)
                }
                taskInput.text.clear()
            } else {
                Toast.makeText(this, "Введите задачу", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addTask(text: String) {
        val newTask = TodoItem(title = text)
        todos.add(0, newTask)
        adapter.updateList(todos)
        saveTodos()
        updateUI()
    }

    private fun deleteTask(item: TodoItem) {
        AlertDialog.Builder(this)
            .setTitle("Удалить задачу?")
            .setMessage("Вы уверены что хотите удалить: ${item.title}?")
            .setPositiveButton("Удалить") { _, _ ->
                todos.remove(item)
                adapter.updateList(todos)
                saveTodos()
                updateUI()
                Toast.makeText(this, "Задача удалена", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun editTask(item: TodoItem) {
        editingItem = item
        taskInput.setText(item.title)
        taskInput.requestFocus()
        addBtn.text = "Сохранить"
    }

    private fun updateTask(text: String) {
        val item = editingItem ?: return
        val index = todos.indexOfFirst { it.id == item.id }
        if (index != -1) {
            todos[index] = item.copy(title = text)
            adapter.updateList(todos)
            saveTodos()
            updateUI()
            editingItem = null
            addBtn.text = "Добавить задачу"
            Toast.makeText(this, "Задача обновлена", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleTask(item: TodoItem) {
        val index = todos.indexOfFirst { it.id == item.id }
        if (index != -1) {
            todos[index] = item
            adapter.updateList(todos)
            saveTodos()
            updateUI()
        }
    }

    private fun saveTodos() {
        storageManager.saveTodos(todos)
    }

    private fun loadTodos() {
        todos.clear()
        todos.addAll(storageManager.loadTodos())
        adapter.updateList(todos)
        updateUI()
    }

    private fun updateUI() {
        if (todos.isEmpty()) {
            emptyText.visibility = android.view.View.VISIBLE
            tasksRecycler.visibility = android.view.View.GONE
        } else {
            emptyText.visibility = android.view.View.GONE
            tasksRecycler.visibility = android.view.View.VISIBLE
        }
        
        val completedCount = todos.count { it.isCompleted }
        taskCountText.text = "Всего задач: ${todos.size} | Завершено: $completedCount"
    }
}