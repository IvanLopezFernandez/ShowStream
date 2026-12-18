package com.showstream.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ShowEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun showDao(): ShowDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /** Singleton: una sola instancia de la base de datos en toda la app. */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "showstream.db"
                ).build().also { instance = it }
            }
    }
}
