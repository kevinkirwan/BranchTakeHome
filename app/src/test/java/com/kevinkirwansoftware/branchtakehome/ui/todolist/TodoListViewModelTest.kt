package com.kevinkirwansoftware.branchtakehome.ui.todolist

import com.kevinkirwansoftware.branchtakehome.data.repository.TodoRepository
import com.kevinkirwansoftware.branchtakehome.model.Todo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val todo = Todo(
        id = 1,
        userId = 1,
        title = "delectus aut autem",
        completed = false,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun beforeRoomEmits_isLoading() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository(storedFlow = flow { }))
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(TodoListUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun roomEmpty_isEmpty() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository())
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(TodoListUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun roomHasItems_isSuccess() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
    }

    @Test
    fun roomReadFails_isError() = runTest(dispatcher) {
        val failure = IllegalStateException("database closed")
        val viewModel = TodoListViewModel(FakeTodoRepository(storedFlow = flow { throw failure }))
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(TodoListUiState.Error(failure), viewModel.uiState.value)
    }

    @Test
    fun withoutSync_neverCallsNetwork() = runTest(dispatcher) {
        val repository = FakeTodoRepository()
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        assertEquals(TodoListUiState.Empty, viewModel.uiState.value)
        assertEquals(0, repository.refreshCalls)
    }

    @Test
    fun syncWhileSyncing_callsNetworkOnce() = runTest(dispatcher) {
        val repository = FakeTodoRepository()
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.syncPreloadedItems()
        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.success(listOf(todo)))

        assertEquals(1, repository.refreshCalls)
    }

    @Test
    fun syncInProgress_isLoading_thenSuccess() = runTest(dispatcher) {
        val repository = FakeTodoRepository()
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.syncPreloadedItems()
        assertEquals(TodoListUiState.Loading, viewModel.uiState.value)

        repository.completeRefresh(Result.success(listOf(todo)))
        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
    }

    @Test
    fun syncSaved_beforeRoomNotifies_staysLoading_notEmpty() = runTest(dispatcher) {
        val repository = FakeTodoRepository(delayRoomUpdates = true)
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.success(listOf(todo)))
        assertEquals(TodoListUiState.Loading, viewModel.uiState.value)

        repository.deliverRoomUpdate()
        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
    }

    @Test
    fun syncSavesNothing_isEmpty() = runTest(dispatcher) {
        val repository = FakeTodoRepository(delayRoomUpdates = true)
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.success(emptyList()))

        assertEquals(TodoListUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun deleteTodo_removesOnlyThatItem() = runTest(dispatcher) {
        val other = Todo(
            id = 2,
            userId = 1,
            title = "quis ut nam facilis et officia qui",
            completed = false,
        )
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo, other)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.deleteTodo(todo.id)

        assertEquals(TodoListUiState.Success(listOf(other)), viewModel.uiState.value)
    }

    @Test
    fun deleteLastTodo_isEmpty() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.deleteTodo(todo.id)

        assertEquals(TodoListUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun addTodo_appendsTrimmedTitleWithNextId() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.addTodo("  Buy milk  ")

        val added = Todo(
            id = 2,
            userId = 0,
            title = "Buy milk",
            completed = false,
        )
        assertEquals(TodoListUiState.Success(listOf(todo, added)), viewModel.uiState.value)
    }

    @Test
    fun addTodo_whenEmpty_isSuccess() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository())
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.addTodo("Buy milk")

        val added = Todo(
            id = 1,
            userId = 0,
            title = "Buy milk",
            completed = false,
        )
        assertEquals(TodoListUiState.Success(listOf(added)), viewModel.uiState.value)
    }

    @Test
    fun addTodo_blankTitle_isIgnored() = runTest(dispatcher) {
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.addTodo("   ")

        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
    }

    @Test
    fun setTodoCompleted_updatesOnlyThatItem() = runTest(dispatcher) {
        val other = Todo(
            id = 2,
            userId = 1,
            title = "quis ut nam facilis et officia qui",
            completed = false,
        )
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo, other)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.setTodoCompleted(
            todo.id,
            completed = true,
        )

        assertEquals(
            TodoListUiState.Success(listOf(todo.copy(completed = true), other)),
            viewModel.uiState.value,
        )
    }

    @Test
    fun deleteAllTodos_isEmpty() = runTest(dispatcher) {
        val other = Todo(
            id = 2,
            userId = 1,
            title = "quis ut nam facilis et officia qui",
            completed = false,
        )
        val viewModel = TodoListViewModel(FakeTodoRepository(initial = listOf(todo, other)))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.deleteAllTodos()

        assertEquals(TodoListUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun syncFailsWithNothingStored_isError() = runTest(dispatcher) {
        val repository = FakeTodoRepository()
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.failure(IOException("offline")))

        assertTrue(viewModel.uiState.value is TodoListUiState.Error)
    }

    @Test
    fun syncFailsWithItemsStored_staysSuccess() = runTest(dispatcher) {
        val repository = FakeTodoRepository(initial = listOf(todo))
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.failure(IOException("offline")))

        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelRetryTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val todo = Todo(
        id = 1,
        userId = 1,
        title = "delectus aut autem",
        completed = false,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun retryAfterRoomReadFails_readsRoomAgain() = runTest(dispatcher) {
        var reads = 0
        val roomFlow = flow {
            reads++
            if (reads == 1) throw IllegalStateException("database closed")
            emit(listOf(todo))
        }
        val repository = FakeTodoRepository(storedFlow = roomFlow)
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }
        assertTrue(viewModel.uiState.value is TodoListUiState.Error)

        viewModel.retry()

        assertEquals(2, reads)
        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
        assertEquals(0, repository.refreshCalls)
    }

    @Test
    fun retryWhileRoomReadIsPending_isLoading() = runTest(dispatcher) {
        var reads = 0
        val gate = CompletableDeferred<Unit>()
        val roomFlow = flow {
            reads++
            if (reads == 1) throw IllegalStateException("database closed")
            gate.await()
            emit(listOf(todo))
        }
        val viewModel = TodoListViewModel(FakeTodoRepository(storedFlow = roomFlow))
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.retry()
        assertEquals(TodoListUiState.Loading, viewModel.uiState.value)

        gate.complete(Unit)
        assertEquals(TodoListUiState.Success(listOf(todo)), viewModel.uiState.value)
    }

    @Test
    fun retryAfterSyncFailsWithNothingStored_isEmpty_withoutCallingNetwork() = runTest(dispatcher) {
        val repository = FakeTodoRepository()
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.failure(IOException("offline")))
        assertTrue(viewModel.uiState.value is TodoListUiState.Error)

        viewModel.retry()

        assertEquals(TodoListUiState.Empty, viewModel.uiState.value)
        assertEquals(1, repository.refreshCalls)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TodoListViewModelUserFilterTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val user1Todo = Todo(
        id = 1,
        userId = 1,
        title = "delectus aut autem",
        completed = false,
    )
    private val user2Todo = Todo(
        id = 21,
        userId = 2,
        title = "suscipit repellat esse",
        completed = false,
    )
    private val localTodo = Todo(
        id = 201,
        userId = 0,
        title = "Buy milk",
        completed = false,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModelWith(vararg todos: Todo): Pair<TodoListViewModel, FakeTodoRepository> {
        val repository = FakeTodoRepository(initial = todos.toList())
        val viewModel = TodoListViewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }
        backgroundScope.launch { viewModel.userFilter.collect {} }
        return viewModel to repository
    }

    @Test
    fun byDefault_showsAllUsers_andListsEachUserSorted() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith(user2Todo, localTodo, user1Todo)

        assertEquals(
            UserFilter(
                userIds = listOf(0, 1, 2),
                selectedUserId = null,
            ),
            viewModel.userFilter.value,
        )
        assertEquals(
            TodoListUiState.Success(listOf(user2Todo, localTodo, user1Todo)),
            viewModel.uiState.value,
        )
    }

    @Test
    fun localUser_isListedFirst_evenWithNoLocalItems() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith(user2Todo, user1Todo)

        assertEquals(listOf(0, 1, 2), viewModel.userFilter.value.userIds)
    }

    @Test
    fun selectLocalUser_withNoLocalItems_isSuccessWithNoItems() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith(user1Todo, user2Todo)

        viewModel.selectUser(0)

        assertEquals(0, viewModel.userFilter.value.selectedUserId)
        assertEquals(TodoListUiState.Success(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun noItems_hidesTheFilter() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith()

        assertEquals(UserFilter(), viewModel.userFilter.value)
    }

    @Test
    fun selectUser_showsOnlyThatUsersItems() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith(user1Todo, user2Todo)

        viewModel.selectUser(2)

        assertEquals(2, viewModel.userFilter.value.selectedUserId)
        assertEquals(TodoListUiState.Success(listOf(user2Todo)), viewModel.uiState.value)
    }

    @Test
    fun selectAllUsers_showsEveryItemAgain() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith(user1Todo, user2Todo)
        viewModel.selectUser(2)

        viewModel.selectUser(null)

        assertEquals(TodoListUiState.Success(listOf(user1Todo, user2Todo)), viewModel.uiState.value)
    }

    @Test
    fun deletingSelectedUsersLastItem_fallsBackToAllUsers() = runTest(dispatcher) {
        val (viewModel, _) = viewModelWith(user1Todo, user2Todo)
        viewModel.selectUser(2)

        viewModel.deleteTodo(user2Todo.id)

        assertEquals(
            UserFilter(
                userIds = listOf(0, 1),
                selectedUserId = null,
            ),
            viewModel.userFilter.value,
        )
        assertEquals(TodoListUiState.Success(listOf(user1Todo)), viewModel.uiState.value)
    }

    @Test
    fun deleteAllTodos_clearsTheFilter() = runTest(dispatcher) {
        val (viewModel, repository) = viewModelWith(user1Todo, user2Todo)
        viewModel.selectUser(2)

        viewModel.deleteAllTodos()
        viewModel.syncPreloadedItems()
        repository.completeRefresh(Result.success(listOf(user1Todo, user2Todo)))

        assertEquals(null, viewModel.userFilter.value.selectedUserId)
        assertEquals(TodoListUiState.Success(listOf(user1Todo, user2Todo)), viewModel.uiState.value)
    }
}

private class FakeTodoRepository(
    initial: List<Todo> = emptyList(),
    private val storedFlow: Flow<List<Todo>>? = null,
    private val delayRoomUpdates: Boolean = false,
) : TodoRepository {
    private val stored = MutableStateFlow(initial)
    private var pendingRefresh = CompletableDeferred<Result<List<Todo>>>()
    private var pendingRoomUpdate: List<Todo>? = null

    fun deliverRoomUpdate() {
        stored.value = checkNotNull(pendingRoomUpdate) { "No saved items waiting" }
        pendingRoomUpdate = null
    }

    var refreshCalls = 0
        private set

    fun completeRefresh(result: Result<List<Todo>>) {
        pendingRefresh.complete(result)
    }

    override fun observeTodos(): Flow<List<Todo>> = storedFlow ?: stored

    override suspend fun refreshTodos(): Int {
        refreshCalls++
        val result = pendingRefresh.await()
        pendingRefresh = CompletableDeferred()
        val saved = result.getOrThrow()
        if (delayRoomUpdates) pendingRoomUpdate = saved else stored.value = saved
        return saved.size
    }

    override suspend fun deleteTodo(id: Int) {
        stored.value = stored.value.filterNot { it.id == id }
    }

    override suspend fun addTodo(title: String) {
        val id = (stored.value.maxOfOrNull { it.id } ?: 0) + 1
        stored.value = stored.value + Todo(
            id = id,
            userId = 0,
            title = title,
            completed = false,
        )
    }

    override suspend fun setTodoCompleted(
        id: Int,
        completed: Boolean,
    ) {
        stored.value = stored.value.map { if (it.id == id) it.copy(completed = completed) else it }
    }

    override suspend fun deleteAllTodos() {
        stored.value = emptyList()
    }
}
