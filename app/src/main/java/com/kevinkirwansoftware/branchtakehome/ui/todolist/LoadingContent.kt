package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kevinkirwansoftware.branchtakehome.R

@Composable
internal fun LoadingContent() {
    val description = stringResource(R.string.todo_list_loading)
    CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
}
