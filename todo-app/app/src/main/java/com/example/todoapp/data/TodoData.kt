package com.example.todoapp.data

data class TodoItem(
    val id: String = System.currentTimeMillis().toString(),
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)