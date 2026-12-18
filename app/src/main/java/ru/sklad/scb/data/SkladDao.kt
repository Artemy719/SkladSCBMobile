package ru.sklad.scb.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Текущие остатки: сумма приходов минус сумма выдач по каждому материалу. */
private const val STOCK_QUERY =
    "SELECT m.id AS materialId, m.name AS name, m.unit AS unit, m.minStock AS minStock, " +
        "IFNULL((SELECT SUM(r.quantity) FROM receipts r WHERE r.materialId = m.id), 0) - " +
        "IFNULL((SELECT SUM(i.quantity) FROM issues i WHERE i.materialId = m.id), 0) AS stock " +
        "FROM materials m WHERE m.isActive = 1 ORDER BY m.name"

private const val REQUESTS_QUERY =
    "SELECT q.id AS id, m.name AS materialName, m.unit AS unit, q.quantity AS quantity, " +
        "q.createdAt AS createdAt, q.status AS status, q.rejectReason AS rejectReason " +
        "FROM requests q JOIN materials m ON m.id = q.materialId " +
        "WHERE q.employeeId = :employeeId ORDER BY q.createdAt DESC"

/** Интерфейс доступа к данным склада. */
@Dao
interface SkladDao {

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT * FROM users WHERE login = :login COLLATE NOCASE LIMIT 1")
    suspend fun findUserByLogin(login: String): User?

    @Query(STOCK_QUERY)
    fun observeStock(): Flow<List<StockItem>>

    @Query(STOCK_QUERY)
    suspend fun getStock(): List<StockItem>

    @Query(REQUESTS_QUERY)
    fun observeRequestsOf(employeeId: Long): Flow<List<RequestItem>>

    @Query("SELECT COUNT(*) FROM requests WHERE employeeId = :employeeId AND status = :status")
    fun observeCountRequests(employeeId: Long, status: Int): Flow<Int>

    @Query("SELECT * FROM requests WHERE id = :id")
    suspend fun getRequest(id: Long): Request?

    @Insert
    suspend fun insertUsers(users: List<User>)

    @Insert
    suspend fun insertMaterials(materials: List<Material>)

    @Insert
    suspend fun insertReceipts(receipts: List<Receipt>)

    @Insert
    suspend fun insertIssues(issues: List<Issue>)

    @Insert
    suspend fun insertRequests(requests: List<Request>)

    @Insert
    suspend fun insertRequest(request: Request): Long

    @Update
    suspend fun updateRequest(request: Request)

    @Delete
    suspend fun deleteRequest(request: Request)
}
