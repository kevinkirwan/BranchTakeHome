package com.kevinkirwansoftware.branchtakehome.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kevinkirwansoftware.branchtakehome.data.remote.TodoDto
import com.kevinkirwansoftware.branchtakehome.model.Todo

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean,
)

fun TodoEntity.toModel() = Todo(
    id = id,
    userId = userId,
    title = title,
    completed = completed,
)

fun TodoDto.toEntity() = TodoEntity(
    id = id,
    userId = userId,
    title = title,
    completed = completed,
)
