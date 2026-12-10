package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kevinkirwansoftware.branchtakehome.R
import com.kevinkirwansoftware.branchtakehome.model.Todo
import com.kevinkirwansoftware.branchtakehome.ui.theme.BranchTakeHomeTheme

@Composable
fun TodoListScreen(
    uiState: TodoListUiState,
    userFilter: UserFilter,
    onUserSelected: (userId: Int?) -> Unit,
    onSyncPreloadedItemsClick: () -> Unit,
    onAddTodo: (title: String) -> Unit,
    onRetryClick: () -> Unit,
    onDeleteClick: (id: Int) -> Unit,
    onCompletedChange: (id: Int, completed: Boolean) -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteAllDialog by rememberSaveable { mutableStateOf(false) }

    if (showAddDialog) {
        AddTodoDialog(
            onConfirm = { title ->
                onAddTodo(title)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
        )
    }
    if (showDeleteAllDialog) {
        DeleteAllDialog(
            onConfirm = {
                onDeleteAll()
                showDeleteAllDialog = false
            },
            onDismiss = { showDeleteAllDialog = false },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TodoListTopBar(
                userFilter = userFilter,
                onUserSelected = onUserSelected,
                onDeleteClick = { showDeleteAllDialog = true },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.todo_list_add_item),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (uiState) {
                TodoListUiState.Loading -> LoadingContent()
                TodoListUiState.Empty -> EmptyContent(onSyncPreloadedItemsClick)
                is TodoListUiState.Error -> ErrorContent(onRetryClick)
                is TodoListUiState.Success -> SuccessContent(
                    todos = uiState.todos,
                    selectedUserId = userFilter.selectedUserId,
                    onDeleteClick = onDeleteClick,
                    onCompletedChange = onCompletedChange,
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    name = "Loading",
)
@Composable
private fun TodoListLoadingPreview() {
    BranchTakeHomeTheme {
        TodoListScreen(
            TodoListUiState.Loading,
            onSyncPreloadedItemsClick = {},
            onAddTodo = {},
            onRetryClick = {},
            onDeleteClick = {},
            onCompletedChange = { _, _ -> },
            onDeleteAll = {},
            userFilter = UserFilter(),
            onUserSelected = {},
        )
    }
}

@Preview(
    showBackground = true,
    name = "Empty",
)
@Composable
private fun TodoListEmptyPreview() {
    BranchTakeHomeTheme {
        TodoListScreen(
            TodoListUiState.Empty,
            onSyncPreloadedItemsClick = {},
            onAddTodo = {},
            onRetryClick = {},
            onDeleteClick = {},
            onCompletedChange = { _, _ -> },
            onDeleteAll = {},
            userFilter = UserFilter(),
            onUserSelected = {},
        )
    }
}

@Preview(
    showBackground = true,
    name = "Error",
)
@Composable
private fun TodoListErrorPreview() {
    BranchTakeHomeTheme {
        TodoListScreen(
            TodoListUiState.Error(RuntimeException()),
            onSyncPreloadedItemsClick = {},
            onAddTodo = {},
            onRetryClick = {},
            onDeleteClick = {},
            onCompletedChange = { _, _ -> },
            onDeleteAll = {},
            userFilter = UserFilter(),
            onUserSelected = {},
        )
    }
}

@Preview(
    showBackground = true,
    name = "Success",
)
@Composable
private fun TodoListSuccessPreview() {
    BranchTakeHomeTheme {
        TodoListScreen(
            TodoListUiState.Success(
                listOf(
                    Todo(
                        id = 1,
                        userId = 1,
                        title = "delectus aut autem",
                        completed = false,
                    ),
                    Todo(
                        id = 4,
                        userId = 1,
                        title = "et porro tempora",
                        completed = true,
                    ),
                ),
            ),
            onSyncPreloadedItemsClick = {},
            onAddTodo = {},
            onRetryClick = {},
            onDeleteClick = {},
            onCompletedChange = { _, _ -> },
            onDeleteAll = {},
            userFilter = UserFilter(
                userIds = listOf(1, 2),
                selectedUserId = 1,
            ),
            onUserSelected = {},
        )
    }
}
