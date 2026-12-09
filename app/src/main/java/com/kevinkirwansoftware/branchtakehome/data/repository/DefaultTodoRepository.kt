package com.kevinkirwansoftware.branchtakehome.data.repository

import com.kevinkirwansoftware.branchtakehome.data.local.TodoDao
import com.kevinkirwansoftware.branchtakehome.data.local.toEntity
import com.kevinkirwansoftware.branchtakehome.data.local.toModel
import com.kevinkirwansoftware.branchtakehome.data.remote.TodoApi
import com.kevinkirwansoftware.branchtakehome.model.LOCAL_USER_ID
import com.kevinkirwansoftware.branchtakehome.model.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultTodoRepository @Inject constructor(
    private val todoApi: TodoApi,
    private val todoDao: TodoDao,
) : TodoRepository {
    override fun observeTodos(): Flow<List<Todo>> =
        todoDao.observeAll()
            .map { entities -> entities.map { it.toModel() } }
            .distinctUntilChanged()

    override suspend fun refreshTodos(): Int {
        val todos = todoApi.getTodos()
        todoDao.replaceAll(todos.map { it.toEntity() })
        return todos.size
    }

    override suspend fun deleteTodo(id: Int) {
        todoDao.deleteById(id)
    }

    override suspend fun addTodo(title: String) {
        todoDao.insertNew(
            userId = LOCAL_USER_ID,
            title = title,
            completed = false,
        )
    }

    override suspend fun setTodoCompleted(
        id: Int,
        completed: Boolean,
    ) {
        todoDao.setCompleted(id, completed)
    }

    override suspend fun deleteAllTodos() {
        todoDao.deleteAll()
    }
}
