package ru.sklad.scb

import android.app.Application
import ru.sklad.scb.data.AppDatabase
import ru.sklad.scb.data.SkladRepository

/**
 * Класс приложения. Создаёт единственный экземпляр базы данных Room
 * и репозитория, через который экраны получают данные.
 */
class SkladApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val repository: SkladRepository by lazy { SkladRepository(database) }
}
