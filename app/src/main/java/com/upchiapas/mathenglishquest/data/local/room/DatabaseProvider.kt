package com.upchiapas.mathenglishquest.data.local.room

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "math_english_quest.db"
            )
                // De la 2 a la 3, de la 3 a la 4, de la 4 a la 5 y de la 5 a la 6 se conservan los datos. Solo si
                // alguien viene de la versión 1 (que ya no existe en ningún celular real) se recrea.
                // Cada cambio futuro necesita su migración.
                .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
            INSTANCE = instance
            instance
        }
    }
}
