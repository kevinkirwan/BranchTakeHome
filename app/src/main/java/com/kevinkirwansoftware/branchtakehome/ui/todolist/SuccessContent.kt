package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kevinkirwansoftware.branchtakehome.R
import com.kevinkirwansoftware.branchtakehome.model.Todo

private val TodoItemShape = RoundedCornerShape(12.dp)

@Composable
internal fun SuccessContent(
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
