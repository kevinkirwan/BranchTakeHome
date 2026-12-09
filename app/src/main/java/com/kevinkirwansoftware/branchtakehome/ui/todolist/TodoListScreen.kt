package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kevinkirwansoftware.branchtakehome.R
import com.kevinkirwansoftware.branchtakehome.model.LOCAL_USER_ID
import com.kevinkirwansoftware.branchtakehome.model.Todo
import com.kevinkirwansoftware.branchtakehome.ui.theme.BranchTakeHomeTheme
import kotlin.math.roundToInt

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoListTopBar(
    userFilter: UserFilter,
    onUserSelected: (userId: Int?) -> Unit,
    onDeleteClick: () -> Unit,
) {
    TopAppBar(
        title = { Text(stringResource(R.string.todo_list_title)) },
        actions = {
            if (userFilter.userIds.isNotEmpty()) {
                UserFilterDropdown(userFilter, onUserSelected)
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = stringResource(R.string.todo_list_header_delete),
                )
            }
        },
    )
}

@Composable
private fun UserFilterDropdown(
    userFilter: UserFilter,
    onUserSelected: (userId: Int?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val filterDescription = stringResource(R.string.user_filter_description)

    Box {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier.semantics { contentDescription = filterDescription },
        ) {
            Text(userLabel(userFilter.selectedUserId))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_drop_down),
                contentDescription = null,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            (listOf(null) + userFilter.userIds).forEach { userId ->
                DropdownMenuItem(
                    text = { Text(userLabel(userId)) },
                    onClick = {
                        onUserSelected(userId)
                        expanded = false
                    },
                    leadingIcon = {
                        if (userId == userFilter.selectedUserId) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                            )
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun userLabel(userId: Int?): String = when (userId) {
    null -> stringResource(R.string.user_filter_all)
    LOCAL_USER_ID -> stringResource(R.string.user_filter_local)
    else -> stringResource(R.string.user_filter_user, userId)
}

@Composable
private fun LoadingContent() {
    val description = stringResource(R.string.todo_list_loading)
    CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
}

@Composable
private fun EmptyContent(onSyncPreloadedItemsClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.todo_list_empty_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onSyncPreloadedItemsClick) {
            Text(stringResource(R.string.todo_list_sync_preloaded_items))
        }
    }
}

@Composable
private fun ErrorContent(onRetryClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.todo_list_error_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetryClick) {
            Text(stringResource(R.string.todo_list_retry))
        }
    }
}

@Composable
private fun SuccessContent(
    todos: List<Todo>,
    selectedUserId: Int?,
    onDeleteClick: (id: Int) -> Unit,
    onCompletedChange: (id: Int, completed: Boolean) -> Unit,
) {
    val listState = rememberSaveable(
        selectedUserId,
        saver = LazyListState.Saver,
    ) { LazyListState() }
    if (todos.isEmpty()) {
        Text(
            text = stringResource(R.string.todo_list_filter_empty_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        return
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = todos,
            key = { it.id },
        ) { todo ->
            SwipeToRevealDelete(
                onDeleteClick = { onDeleteClick(todo.id) },
                shape = TodoItemShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.animateItem(),
            ) {
                TodoItem(
                    todo = todo,
                    onCompletedChange = { completed -> onCompletedChange(todo.id, completed) },
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 4.dp,
                        top = 4.dp,
                        bottom = 4.dp,
                    ),
                )
            }
        }
    }
}

private val TodoItemShape = RoundedCornerShape(12.dp)

private enum class SwipeState { Closed, Open }

private val DeleteActionWidth = 72.dp

@Composable
private fun SwipeToRevealDelete(
    onDeleteClick: () -> Unit,
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val deleteLabel = stringResource(R.string.todo_list_delete_item)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val openOffset = with(LocalDensity.current) { DeleteActionWidth.toPx() } * if (isRtl) 1f else -1f
    val state = remember(openOffset) {
        AnchoredDraggableState(
            initialValue = SwipeState.Closed,
            anchors = DraggableAnchors {
                SwipeState.Closed at 0f
                SwipeState.Open at openOffset
            },
        )
    }
    val offset = state.offset.takeUnless { it.isNaN() } ?: 0f

    Box(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .clip(shape)
            .semantics {
                customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDeleteClick(); true })
            },
    ) {
        if (offset != 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(DeleteActionWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = deleteLabel,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offset.roundToInt(), 0) }
                .anchoredDraggable(state, Orientation.Horizontal)
                .background(containerColor),
        ) {
            content()
        }
    }
}

@Composable
private fun TodoItem(
    todo: Todo,
    onCompletedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = todo.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Checkbox(
            checked = todo.completed,
            onCheckedChange = onCompletedChange,
        )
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
