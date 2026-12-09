package com.kevinkirwansoftware.branchtakehome.ui.todolist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kevinkirwansoftware.branchtakehome.data.repository.TodoRepository
import com.kevinkirwansoftware.branchtakehome.model.LOCAL_USER_ID
import com.kevinkirwansoftware.branchtakehome.model.Todo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val repository: TodoRepository,
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val refreshError = MutableStateFlow<Throwable?>(null)

    private val roomReadAttempt = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val storedTodos: StateFlow<Result<List<Todo>>?> = roomReadAttempt
        .flatMapLatest {
            repository.observeTodos()
                .map<List<Todo>, Result<List<Todo>>?> { Result.success(it) }
                .onStart { emit(null) }
                .catch { error ->
                    Log.e(TAG, "Couldn't read to-do items from Room", error)
                    emit(Result.failure(error))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val selectedUserId = MutableStateFlow<Int?>(null)

    val userFilter: StateFlow<UserFilter> =
        combine(storedTodos, selectedUserId) { stored, selected ->
            val todos = stored?.getOrNull().orEmpty()
            val userIds = if (todos.isEmpty()) {
                emptyList()
            } else {
                val serverUserIds = todos.map { it.userId }.filter { it != LOCAL_USER_ID }.distinct().sorted()
                listOf(LOCAL_USER_ID) + serverUserIds
            }
            UserFilter(
                userIds = userIds,
                selectedUserId = selected?.takeIf { it in userIds },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserFilter())

    val uiState: StateFlow<TodoListUiState> =
        combine(storedTodos, isRefreshing, refreshError, userFilter) { stored, refreshing, error, filter ->
            toUiState(stored, refreshing, error, filter.selectedUserId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodoListUiState.Loading)

    fun selectUser(userId: Int?) {
        selectedUserId.value = userId
    }

    fun retry() {
        refreshError.value = null
        roomReadAttempt.update { it + 1 }
    }

    fun syncPreloadedItems() {
        val started = isRefreshing.compareAndSet(
            expect = false,
            update = true,
        )
        if (!started) return
        viewModelScope.launch {
            refreshError.value = null
            try {
                val saved = repository.refreshTodos()
                if (saved > 0) awaitStoredItems()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Couldn't sync to-do items", e)
                refreshError.value = e
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun deleteTodo(id: Int) {
        viewModelScope.launch { repository.deleteTodo(id) }
    }

    fun addTodo(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { repository.addTodo(trimmed) }
    }

    fun setTodoCompleted(
        id: Int,
        completed: Boolean,
    ) {
        viewModelScope.launch { repository.setTodoCompleted(id, completed) }
    }

    fun deleteAllTodos() {
        selectedUserId.value = null
        viewModelScope.launch { repository.deleteAllTodos() }
    }

    private suspend fun awaitStoredItems() {
        storedTodos.first { stored -> stored?.getOrNull()?.isEmpty() != true }
    }

    private companion object {
        const val TAG = "TodoListViewModel"
    }
}

internal fun toUiState(
    stored: Result<List<Todo>>?,
    isRefreshing: Boolean,
    refreshError: Throwable?,
    selectedUserId: Int? = null,
): TodoListUiState {
    if (stored == null) return TodoListUiState.Loading
    val todos = stored.getOrElse { return TodoListUiState.Error(it) }
    return when {
        isRefreshing -> TodoListUiState.Loading
        todos.isNotEmpty() -> TodoListUiState.Success(
            if (selectedUserId == null) todos else todos.filter { it.userId == selectedUserId },
        )
        refreshError != null -> TodoListUiState.Error(refreshError)
        else -> TodoListUiState.Empty
    }
}
