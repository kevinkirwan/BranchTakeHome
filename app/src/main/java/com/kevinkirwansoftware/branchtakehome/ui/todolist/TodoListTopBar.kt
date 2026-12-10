package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.kevinkirwansoftware.branchtakehome.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TodoListTopBar(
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
