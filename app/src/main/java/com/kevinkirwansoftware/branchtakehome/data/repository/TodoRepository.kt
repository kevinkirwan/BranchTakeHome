package com.kevinkirwansoftware.branchtakehome.data.repository

import com.kevinkirwansoftware.branchtakehome.model.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun observeTodos(): Flow<List<Todo>>

    suspend fun refreshTodos(): Int

    suspend fun deleteTodo(id: Int)

    suspend fun addTodo(title: String)

    suspend fun setTodoCompleted(
        id: Int,
        completed: Boolean,
    )

    suspend fun deleteAllTodos()
}
