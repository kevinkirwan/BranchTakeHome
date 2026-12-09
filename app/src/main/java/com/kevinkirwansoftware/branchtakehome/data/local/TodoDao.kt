package com.kevinkirwansoftware.branchtakehome.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY id")
    fun observeAll(): Flow<List<TodoEntity>>

    @Upsert
    suspend fun upsertAll(todos: List<TodoEntity>)

    @Upsert
    suspend fun upsert(todo: TodoEntity)

    @Query("DELETE FROM todos")
    suspend fun deleteAll()

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("UPDATE todos SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(
        id: Int,
        completed: Boolean,
    )

    @Query("SELECT MAX(id) FROM todos")
    suspend fun maxId(): Int?

    @Transaction
    suspend fun insertNew(
        userId: Int,
        title: String,
        completed: Boolean,
    ) {
        val id = (maxId() ?: 0) + 1
        upsert(
            TodoEntity(
                id = id,
                userId = userId,
                title = title,
                completed = completed,
            ),
        )
    }

    @Transaction
    suspend fun replaceAll(todos: List<TodoEntity>) {
        deleteAll()
        upsertAll(todos)
    }
}
