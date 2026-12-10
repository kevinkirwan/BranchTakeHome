package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TodoListRoute(
    modifier: Modifier = Modifier,
    viewModel: TodoListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userFilter by viewModel.userFilter.collectAsStateWithLifecycle()
    TodoListScreen(
        uiState = uiState,
        userFilter = userFilter,
        onUserSelected = viewModel::selectUser,
        onSyncPreloadedItemsClick = viewModel::syncPreloadedItems,
        onAddTodo = viewModel::addTodo,
        onRetryClick = viewModel::retry,
        onDeleteClick = viewModel::deleteTodo,
        onCompletedChange = viewModel::setTodoCompleted,
        onDeleteAll = viewModel::deleteAllTodos,
        modifier = modifier,
    )
}
