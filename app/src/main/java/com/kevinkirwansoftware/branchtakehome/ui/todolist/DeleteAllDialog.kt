package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.kevinkirwansoftware.branchtakehome.R
import com.kevinkirwansoftware.branchtakehome.ui.theme.BranchTakeHomeTheme

@Composable
fun DeleteAllDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_all_dialog_title)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Preview
@Composable
private fun DeleteAllDialogPreview() {
    BranchTakeHomeTheme {
        DeleteAllDialog(
            onConfirm = {},
            onDismiss = {},
        )
    }
}
