package ru.sklad.scb

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.sklad.scb.data.AppDatabase
import ru.sklad.scb.data.Issue
import ru.sklad.scb.data.Material
import ru.sklad.scb.data.Receipt
import ru.sklad.scb.data.Request
import ru.sklad.scb.data.RequestStatus
import ru.sklad.scb.data.Roles
import ru.sklad.scb.data.SkladDao
import ru.sklad.scb.data.User
import ru.sklad.scb.util.PasswordHasher

/** Интеграционные тесты Room на базе данных в оперативной памяти. */
@RunWith(AndroidJUnit4::class)
class SkladDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: SkladDao

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.dao()
        dao.insertUsers(listOf(
            User(1, "Кузьмин", "Алексей", "Сергеевич", "Электромеханик", "meh1", PasswordHasher.hash("meh123"), Roles.MECHANIC)
        ))
        dao.insertMaterials(listOf(Material(1, "Реле НМШ1-1440", "шт", 5.0)))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertAndReadRequest() = runBlocking {
        dao.insertRequest(Request(materialId = 1, employeeId = 1, quantity = 3.0, createdAt = 1000))
        val list = dao.observeRequestsOf(1).first()
        assertEquals(1, list.size)
        assertEquals("Реле НМШ1-1440", list[0].materialName)
        assertEquals(RequestStatus.NEW, list[0].status)
    }

    @Test
    fun updateRequest() = runBlocking {
        val id = dao.insertRequest(Request(materialId = 1, employeeId = 1, quantity = 3.0, createdAt = 1000))
        dao.updateRequest(dao.getRequest(id)!!.copy(quantity = 8.0))
        assertEquals(8.0, dao.getRequest(id)!!.quantity, 0.001)
    }

    @Test
    fun deleteRequest() = runBlocking {
        val id = dao.insertRequest(Request(materialId = 1, employeeId = 1, quantity = 3.0, createdAt = 1000))
        dao.deleteRequest(dao.getRequest(id)!!)
        assertTrue(dao.observeRequestsOf(1).first().isEmpty())
    }

    @Test
    fun stockIsReceiptsMinusIssues() = runBlocking {
        dao.insertReceipts(listOf(Receipt(materialId = 1, quantity = 12.0, date = 0, document = "Накладная")))
        dao.insertIssues(listOf(Issue(materialId = 1, employeeId = 1, quantity = 7.0, date = 0)))
        assertEquals(5.0, dao.getStock().single().stock, 0.001)
    }

    @Test
    fun findUserByLogin_ignoresCase() = runBlocking {
        assertNotNull(dao.findUserByLogin("MEH1"))
    }
}
