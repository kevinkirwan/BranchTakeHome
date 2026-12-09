package com.kevinkirwansoftware.branchtakehome.data.remote

import com.kevinkirwansoftware.branchtakehome.model.Todo
import kotlinx.serialization.Serializable

@Serializable
data class TodoDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean,
)

fun TodoDto.toModel() = Todo(
    id = id,
    userId = userId,
    title = title,
    completed = completed,
)
