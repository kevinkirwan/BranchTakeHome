package com.kevinkirwansoftware.branchtakehome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.Modifier
import com.kevinkirwansoftware.branchtakehome.ui.theme.BranchTakeHomeTheme
import com.kevinkirwansoftware.branchtakehome.ui.todolist.TodoListRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BranchTakeHomeTheme {
                TodoListRoute(modifier = Modifier)
            }
        }
    }
}