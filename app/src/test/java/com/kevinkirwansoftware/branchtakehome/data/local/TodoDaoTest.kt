package com.kevinkirwansoftware.branchtakehome.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TodoDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: TodoDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).build()
        dao = database.todoDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun entity(
        id: Int,
        userId: Int = 1,
        completed: Boolean = false,
    ) = TodoEntity(
        id = id,
        userId = userId,
        title = "Item $id",
        completed = completed,
    )

    private suspend fun stored() = dao.observeAll().first()

    @Test
    fun observeAll_returnsItemsSortedById() = runTest {
        dao.upsertAll(listOf(entity(3), entity(1), entity(2)))

        assertEquals(listOf(1, 2, 3), stored().map { it.id })
    }

    @Test
    fun insertNew_whenEmpty_usesIdOne() = runTest {
        dao.insertNew(
            userId = 0,
            title = "Buy milk",
            completed = false,
        )

        assertEquals(
            listOf(
                TodoEntity(
                    id = 1,
                    userId = 0,
                    title = "Buy milk",
                    completed = false,
                ),
            ),
            stored(),
        )
    }

    @Test
    fun insertNew_usesTheNextIdAfterTheHighest() = runTest {
        dao.upsertAll(listOf(entity(1), entity(200)))

        dao.insertNew(
            userId = 0,
            title = "Buy milk",
            completed = false,
        )
        dao.insertNew(
            userId = 0,
            title = "Walk dog",
            completed = false,
        )

        assertEquals(listOf(1, 200, 201, 202), stored().map { it.id })
        assertEquals(listOf("Buy milk", "Walk dog"), stored().takeLast(2).map { it.title })
    }

    @Test
    fun replaceAll_replacesEveryStoredItem() = runTest {
        dao.upsertAll(listOf(entity(1), entity(2), entity(3)))

        dao.replaceAll(listOf(entity(10), entity(11)))

        assertEquals(listOf(10, 11), stored().map { it.id })
    }

    @Test
    fun setCompleted_updatesOnlyThatItem() = runTest {
        dao.upsertAll(listOf(entity(1), entity(2)))

        dao.setCompleted(
            id = 2,
            completed = true,
        )

        assertEquals(
            listOf(
                entity(1),
                entity(
                    id = 2,
                    completed = true,
                ),
            ),
            stored(),
        )
    }

    @Test
    fun deleteById_removesOnlyThatItem() = runTest {
        dao.upsertAll(listOf(entity(1), entity(2), entity(3)))

        dao.deleteById(2)

        assertEquals(listOf(1, 3), stored().map { it.id })
    }

    @Test
    fun deleteAll_removesEverything() = runTest {
        dao.upsertAll(listOf(entity(1), entity(2)))

        dao.deleteAll()

        assertEquals(emptyList<TodoEntity>(), stored())
    }
}
