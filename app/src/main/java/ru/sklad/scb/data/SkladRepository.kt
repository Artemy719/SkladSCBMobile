package ru.sklad.scb.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Репозиторий — единая точка доступа экранов (ViewModel) к данным.
 * При первом обращении заполняет пустую базу начальными данными.
 */
class SkladRepository(private val db: AppDatabase) {

    private val dao = db.dao()
    private val seedMutex = Mutex()

    @Volatile
    private var seeded = false

    suspend fun ensureData() {
        if (seeded) return
        seedMutex.withLock {
            if (!seeded) {
                db.withTransaction { SeedData.fillIfEmpty(dao) }
                seeded = true
            }
        }
    }

    suspend fun findUser(login: String): User? {
        ensureData()
        return dao.findUserByLogin(login)
    }

    fun observeStock(): Flow<List<StockItem>> = dao.observeStock()

    suspend fun getStock(): List<StockItem> = dao.getStock()

    fun observeRequests(employeeId: Long): Flow<List<RequestItem>> = dao.observeRequestsOf(employeeId)

    fun observeNewCount(employeeId: Long): Flow<Int> =
        dao.observeCountRequests(employeeId, RequestStatus.NEW)

    suspend fun getRequest(id: Long): Request? = dao.getRequest(id)

    suspend fun addRequest(materialId: Long, employeeId: Long, quantity: Double): Long =
        dao.insertRequest(
            Request(
                materialId = materialId,
                employeeId = employeeId,
                quantity = quantity,
                createdAt = System.currentTimeMillis()
            )
        )

    /** Изменяет заявку, если она ещё не обработана кладовщиком. */
    suspend fun updateRequest(request: Request): Boolean {
        val current = dao.getRequest(request.id) ?: return false
        if (current.status != RequestStatus.NEW) return false
        dao.updateRequest(request)
        return true
    }

    /** Удаляет (отменяет) заявку, если она ещё не обработана кладовщиком. */
    suspend fun deleteRequest(request: Request): Boolean {
        val current = dao.getRequest(request.id) ?: return false
        if (current.status != RequestStatus.NEW) return false
        dao.deleteRequest(current)
        return true
    }
}
