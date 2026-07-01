package com.example.todoapp.storage

import android.content.Context
import com.example.todoapp.data.TodoItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StorageManager(private val context: Context) {
    private val sharedPrefs = context.getSharedPreferences("todo_app", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "todos"

    fun saveTodos(todos: List<TodoItem>) {
        val json = gson.toJson(todos)
        sharedPrefs.edit().putString(key, json).apply()
    }

    fun loadTodos(): List<TodoItem> {
        val json = sharedPrefs.getString(key, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<TodoItem>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun clearAll() {
        sharedPrefs.edit().remove(key).apply()
    }
}