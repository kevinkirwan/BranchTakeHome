package com.kevinkirwansoftware.branchtakehome.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kevinkirwansoftware.branchtakehome.data.local.AppDatabase
import com.kevinkirwansoftware.branchtakehome.data.remote.ApiException
import com.kevinkirwansoftware.branchtakehome.data.remote.TodoApi
import com.kevinkirwansoftware.branchtakehome.model.LOCAL_USER_ID
import com.kevinkirwansoftware.branchtakehome.model.Todo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DefaultTodoRepositoryTest {

    private val server = MockWebServer()
    private lateinit var database: AppDatabase
    private lateinit var repository: DefaultTodoRepository

    private val serverTodos = listOf(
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
    )

    private val serverJson = """
        [
          { "userId": 1, "id": 1, "title": "delectus aut autem", "completed": false },
          { "userId": 1, "id": 4, "title": "et porro tempora", "completed": true }
        ]
    """.trimIndent()

    @Before
    fun setUp() {
        server.start()
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        val api = TodoApi(
            client = OkHttpClient(),
            json = Json { ignoreUnknownKeys = true },
            baseUrl = server.url("/"),
            ioDispatcher = Dispatchers.IO,
        )
        repository = DefaultTodoRepository(
            todoApi = api,
            todoDao = database.todoDao(),
        )
    }

    @After
    fun tearDown() {
        database.close()
        server.close()
    }

    private fun respondWith(
        body: String,
        code: Int = 200,
    ) {
        server.enqueue(
            MockResponse.Builder()
                .code(code)
                .body(body)
                .build(),
        )
    }

    private suspend fun stored() = repository.observeTodos().first()

    @Test
    fun refreshTodos_savesTheServerItemsAndReturnsTheCount() = runTest {
        respondWith(serverJson)

        val saved = repository.refreshTodos()

        assertEquals(2, saved)
        assertEquals(serverTodos, stored())
    }

    @Test
    fun refreshTodos_replacesItemsThatWereStoredBefore() = runTest {
        repository.addTodo("Buy milk")
        respondWith(serverJson)

        repository.refreshTodos()

        assertEquals(serverTodos, stored())
    }

    @Test
    fun refreshTodos_serverError_throwsAndKeepsTheStoredItems() = runTest {
        respondWith(serverJson)
        repository.refreshTodos()
        respondWith(
            body = "",
            code = 500,
        )

        try {
            repository.refreshTodos()
            fail("Expected ApiException")
        } catch (e: ApiException) {
            assertEquals(500, e.code)
        }

        assertEquals(serverTodos, stored())
    }

    @Test
    fun refreshTodos_malformedResponse_throwsAndKeepsTheStoredItems() = runTest {
        respondWith(serverJson)
        repository.refreshTodos()
        respondWith("not json")

        try {
            repository.refreshTodos()
            fail("Expected SerializationException")
        } catch (_: SerializationException) {
        }

        assertEquals(serverTodos, stored())
    }

    @Test
    fun addTodo_savesALocalNotCompletedItemWithTheNextId() = runTest {
        respondWith(serverJson)
        repository.refreshTodos()

        repository.addTodo("Buy milk")

        assertEquals(
            Todo(
                id = 5,
                userId = LOCAL_USER_ID,
                title = "Buy milk",
                completed = false,
            ),
            stored().last(),
        )
    }

    @Test
    fun setTodoCompletedAndDeleteTodo_changeOnlyThatItem() = runTest {
        respondWith(serverJson)
        repository.refreshTodos()

        repository.setTodoCompleted(
            id = 1,
            completed = true,
        )
        repository.deleteTodo(4)

        assertEquals(listOf(serverTodos[0].copy(completed = true)), stored())
    }

    @Test
    fun deleteAllTodos_leavesNothingStored() = runTest {
        respondWith(serverJson)
        repository.refreshTodos()

        repository.deleteAllTodos()

        assertEquals(emptyList<Todo>(), stored())
    }
}
