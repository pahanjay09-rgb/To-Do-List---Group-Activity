package com.example.todoapp

/** Shared contract for todo storage. */
interface TodoRepository {
    fun add(title: String): TodoItem
    fun list(): List<TodoItem>
    fun delete(id: Long): Boolean
}

