package ru.sklad.scb.data

import ru.sklad.scb.util.PasswordHasher
import java.util.Calendar

/** Начальные данные, создаются при первом запуске приложения. */
object SeedData {

    private fun date(day: Int, month: Int, hour: Int = 9, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            set(2026, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    suspend fun fillIfEmpty(dao: SkladDao) {
        if (dao.countUsers() > 0) return

        val mech = PasswordHasher.hash("meh123")
        dao.insertUsers(listOf(
            User(1, "Соколов", "Игорь", "Петрович", "Инженер", "admin", PasswordHasher.hash("admin123"), Roles.ADMIN),
            User(2, "Морозова", "Елена", "Викторовна", "Кладовщик", "sklad", PasswordHasher.hash("sklad123"), Roles.STOREKEEPER),
            User(3, "Кузьмин", "Алексей", "Сергеевич", "Электромеханик", "meh1", mech, Roles.MECHANIC),
            User(4, "Новиков", "Дмитрий", "Андреевич", "Старший электромеханик", "meh2", mech, Roles.MECHANIC),
            User(5, "Фролов", "Сергей", "Николаевич", "Электромонтёр", "meh3", mech, Roles.MECHANIC)
        ))

        dao.insertMaterials(listOf(
            Material(1, "Реле НМШ1-1440", "шт", 5.0),
            Material(2, "Реле АНШ2-1230", "шт", 3.0),
            Material(3, "Лампа светофорная ЖС12-15+15", "шт", 20.0),
            Material(4, "Предохранитель ПК-30-2А", "шт", 30.0),
            Material(5, "Предохранитель ПК-30-5А", "шт", 30.0),
            Material(6, "Кабель СЦБ СБПу 7х1,0", "м", 100.0),
            Material(7, "Провод монтажный ПВ1 1,5", "м", 50.0),
            Material(8, "Дроссель-трансформатор ДТ-0,6-500", "шт", 1.0),
            Material(9, "Трансформатор сигнальный СТ-4", "шт", 2.0),
            Material(10, "Болт стыковой М24 с гайкой", "упак", 4.0),
            Material(11, "Смазка ЦИАТИМ-201", "кг", 2.0),
            Material(12, "Изолента ПВХ", "шт", 10.0),
            Material(13, "Трубка термоусадочная 10 мм", "м", 20.0),
            Material(14, "Масло трансформаторное", "л", 5.0),
            Material(15, "Изолирующая прокладка стыка", "шт", 10.0)
        ))

        // материал, количество, день ноября
        val receipts = listOf(
            Triple(1L, 12.0, 2), Triple(2L, 6.0, 2), Triple(3L, 60.0, 5), Triple(4L, 80.0, 5), Triple(5L, 50.0, 5),
            Triple(6L, 500.0, 10), Triple(7L, 200.0, 10), Triple(8L, 2.0, 12), Triple(9L, 4.0, 12), Triple(10L, 6.0, 15),
            Triple(11L, 5.0, 15), Triple(12L, 30.0, 15), Triple(13L, 40.0, 18), Triple(14L, 20.0, 18), Triple(15L, 25.0, 18)
        )
        dao.insertReceipts(receipts.map { (material, quantity, day) ->
            Receipt(materialId = material, quantity = quantity, date = date(day, 11), document = "Накладная")
        })

        dao.insertRequests(listOf(
            Request(1, 3, 3, 6.0, date(1, 12, 8, 15), RequestStatus.ISSUED),
            Request(2, 1, 4, 2.0, date(2, 12, 9, 40), RequestStatus.ISSUED),
            Request(3, 8, 5, 2.0, date(3, 12, 10, 5), RequestStatus.REJECTED, "Недостаточно на складе, ожидается поставка"),
            Request(4, 6, 3, 120.0, date(8, 12, 7, 50)),
            Request(5, 4, 4, 10.0, date(9, 12, 13, 20)),
            Request(6, 7, 5, 30.0, date(3, 12, 14, 10), RequestStatus.ISSUED),
            Request(7, 12, 3, 5.0, date(4, 12, 8, 30), RequestStatus.ISSUED),
            Request(8, 15, 4, 4.0, date(5, 12, 9, 0), RequestStatus.ISSUED),
            Request(9, 9, 5, 5.0, date(6, 12, 11, 45), RequestStatus.REJECTED, "На складе только 4 шт, заявку подать повторно после поставки"),
            Request(10, 2, 3, 2.0, date(7, 12, 10, 20), RequestStatus.REJECTED, "Заявка подана повторно, материал уже выдан по заявке № 2"),
            Request(11, 5, 5, 10.0, date(9, 12, 7, 40)),
            Request(12, 13, 3, 8.0, date(9, 12, 15, 5)),
            Request(13, 14, 4, 4.0, date(10, 12, 8, 25)),
            Request(14, 10, 5, 2.0, date(10, 12, 11, 0)),
            Request(15, 3, 3, 10.0, date(10, 12, 16, 30)),
            Request(16, 7, 4, 25.0, date(11, 12, 9, 15)),
            Request(17, 1, 5, 2.0, date(11, 12, 10, 50)),
            Request(18, 11, 3, 1.0, date(11, 12, 13, 35))
        ))

        dao.insertIssues(listOf(
            Issue(0, 3, 3, 6.0, date(1, 12), 1), Issue(0, 1, 4, 2.0, date(2, 12), 2),
            Issue(0, 1, 5, 7.0, date(20, 11)), Issue(0, 3, 4, 40.0, date(22, 11)),
            Issue(0, 4, 3, 55.0, date(24, 11)), Issue(0, 6, 5, 380.0, date(26, 11)),
            Issue(0, 8, 4, 1.0, date(27, 11)), Issue(0, 11, 3, 4.0, date(28, 11)),
            Issue(0, 12, 5, 12.0, date(4, 12)), Issue(0, 13, 4, 15.0, date(5, 12)),
            Issue(0, 7, 5, 30.0, date(3, 12), 6), Issue(0, 12, 3, 5.0, date(4, 12), 7),
            Issue(0, 15, 4, 4.0, date(5, 12), 8)
        ))
    }
}
