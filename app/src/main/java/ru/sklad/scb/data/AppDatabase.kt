package ru.sklad.scb.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** База данных приложения (Room). */
@Database(
    entities = [User::class, Material::class, Receipt::class, Issue::class, Request::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dao(): SkladDao

    companion object {
        const val NAME = "sklad_scb.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME).build()
    }
}
