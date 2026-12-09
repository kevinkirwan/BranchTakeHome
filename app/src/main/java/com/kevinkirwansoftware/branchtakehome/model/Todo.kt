package com.kevinkirwansoftware.branchtakehome.model

data class Todo(
    val id: Int,
    val userId: Int,
    val title: String,
    val completed: Boolean,
)

const val LOCAL_USER_ID = 0
