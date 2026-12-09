package com.kevinkirwansoftware.branchtakehome.ui.todolist

import com.kevinkirwansoftware.branchtakehome.model.Todo

sealed interface TodoListUiState {
    data object Loading : TodoListUiState

    data object Empty : TodoListUiState

    data class Error(val cause: Throwable) : TodoListUiState

    data class Success(val todos: List<Todo>) : TodoListUiState
}
