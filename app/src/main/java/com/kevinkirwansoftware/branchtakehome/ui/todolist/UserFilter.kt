package com.kevinkirwansoftware.branchtakehome.ui.todolist

data class UserFilter(
    val userIds: List<Int> = emptyList(),
    val selectedUserId: Int? = null,
)
