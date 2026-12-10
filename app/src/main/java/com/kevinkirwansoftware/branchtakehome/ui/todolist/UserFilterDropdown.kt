package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kevinkirwansoftware.branchtakehome.R
import com.kevinkirwansoftware.branchtakehome.model.LOCAL_USER_ID

@Composable
internal fun UserFilterDropdown(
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
