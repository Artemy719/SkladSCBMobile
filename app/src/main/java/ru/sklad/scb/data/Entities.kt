package ru.sklad.scb.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Роли пользователей (как в десктопном приложении). */
object Roles {
    const val ADMIN = 1
    const val STOREKEEPER = 2
    const val MECHANIC = 3
}

/** Состояния заявок. */
object RequestStatus {
    const val NEW = 1
    const val ISSUED = 2
    const val REJECTED = 3

    fun name(status: Int): String = when (status) {
        NEW -> "Новая"
        ISSUED -> "Выдана"
        REJECTED -> "Отклонена"
        else -> "—"
    }
}

/** Сотрудник (пользователь системы). */
@Entity(tableName = "users", indices = [Index(value = ["login"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lastName: String,
    val firstName: String,
    val middleName: String,
    val position: String,
    val login: String,
    val passwordHash: String,
    val role: Int,
    val isBlocked: Boolean = false
) {
    /** Фамилия И. О. */
    fun shortName(): String {
        val sb = StringBuilder(lastName)
        firstName.firstOrNull()?.let { sb.append(' ').append(it).append('.') }
        middleName.firstOrNull()?.let { sb.append(' ').append(it).append('.') }
        return sb.toString()
    }
}

/** Материал или запасная часть. */
@Entity(tableName = "materials")
data class Material(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val unit: String,
    val minStock: Double,
    val isActive: Boolean = true
)

/** Операция прихода материала на склад. */
@Entity(
    tableName = "receipts",
    foreignKeys = [ForeignKey(entity = Material::class, parentColumns = ["id"], childColumns = ["materialId"])],
    indices = [Index("materialId")]
)
data class Receipt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val materialId: Long,
    val quantity: Double,
    val date: Long,
    val document: String
)

/** Операция выдачи материала сотруднику. */
@Entity(
    tableName = "issues",
    foreignKeys = [
        ForeignKey(entity = Material::class, parentColumns = ["id"], childColumns = ["materialId"]),
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["employeeId"])
    ],
    indices = [Index("materialId"), Index("employeeId"), Index("requestId")]
)
data class Issue(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val materialId: Long,
    val employeeId: Long,
    val quantity: Double,
    val date: Long,
    val requestId: Long? = null
)

/** Заявка электромеханика на получение материала. */
@Entity(
    tableName = "requests",
    foreignKeys = [
        ForeignKey(entity = Material::class, parentColumns = ["id"], childColumns = ["materialId"]),
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["employeeId"])
    ],
    indices = [Index("materialId"), Index("employeeId")]
)
data class Request(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val materialId: Long,
    val employeeId: Long,
    val quantity: Double,
    val createdAt: Long,
    val status: Int = RequestStatus.NEW,
    val rejectReason: String? = null
)

/** Строка списка остатков (результат запроса). */
data class StockItem(
    val materialId: Long,
    val name: String,
    val unit: String,
    val minStock: Double,
    val stock: Double
)

/** Строка списка заявок сотрудника (результат запроса). */
data class RequestItem(
    val id: Long,
    val materialName: String,
    val unit: String,
    val quantity: Double,
    val createdAt: Long,
    val status: Int,
    val rejectReason: String?
)
