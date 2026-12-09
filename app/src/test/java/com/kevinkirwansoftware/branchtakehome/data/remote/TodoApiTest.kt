package com.kevinkirwansoftware.branchtakehome.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class TodoApiTest {

    private val server = MockWebServer()
    private lateinit var api: TodoApi

    @Before
    fun setUp() {
        server.start()
        api = TodoApi(OkHttpClient(), Json { ignoreUnknownKeys = true }, server.url("/"), Dispatchers.IO)
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun getTodos_parsesListAndHitsTodosPath() = runTest {
        server.enqueue(
            MockResponse.Builder()
                .body("""[{"userId":1,"id":1,"title":"Buy milk","completed":false,"extra":"ignored"}]""")
                .build(),
        )

        val todos = api.getTodos()

        assertEquals(
            listOf(
                TodoDto(
                    id = 1,
                    userId = 1,
                    title = "Buy milk",
                    completed = false,
                ),
            ),
            todos,
        )
        assertEquals("/todos", server.takeRequest().url.encodedPath)
    }

    @Test
    fun getTodos_parsesRealResponseSample() = runTest {
        server.enqueue(
            MockResponse.Builder()
                .body(
                    """
                    [
                      { "userId": 1, "id": 1, "title": "delectus aut autem", "completed": false },
                      { "userId": 1, "id": 4, "title": "et porro tempora", "completed": true },
                      { "userId": 5, "id": 100, "title": "excepturi a et neque qui expedita vel voluptate", "completed": false },
                      { "userId": 10, "id": 199, "title": "numquam repellendus a magnam", "completed": true },
                      { "userId": 10, "id": 200, "title": "ipsam aperiam voluptates qui", "completed": false }
                    ]
                    """.trimIndent(),
                )
                .build(),
        )

        val todos = api.getTodos()

        assertEquals(
            listOf(
                TodoDto(
                    id = 1,
                    userId = 1,
                    title = "delectus aut autem",
                    completed = false,
                ),
                TodoDto(
                    id = 4,
                    userId = 1,
                    title = "et porro tempora",
                    completed = true,
                ),
                TodoDto(
                    id = 100,
                    userId = 5,
                    title = "excepturi a et neque qui expedita vel voluptate",
                    completed = false,
                ),
                TodoDto(
                    id = 199,
                    userId = 10,
                    title = "numquam repellendus a magnam",
                    completed = true,
                ),
                TodoDto(
                    id = 200,
                    userId = 10,
                    title = "ipsam aperiam voluptates qui",
                    completed = false,
                ),
            ),
            todos,
        )
    }

    @Test
    fun getTodos_nonSuccessStatus_throwsApiException() = runTest {
        server.enqueue(MockResponse.Builder().code(404).build())

        try {
            api.getTodos()
            fail("Expected ApiException")
        } catch (e: ApiException) {
            assertEquals(404, e.code)
        }
    }
}
