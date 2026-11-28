package com.upchiapas.mathenglishquest.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upchiapas.mathenglishquest.data.local.room.dao.EvidenciaDao
import com.upchiapas.mathenglishquest.data.local.room.dao.UsuarioDao
import com.upchiapas.mathenglishquest.data.local.room.entity.Evidencia
import com.upchiapas.mathenglishquest.data.local.room.entity.Usuario

@Database(entities = [Usuario::class, Evidencia::class], version = 7, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun evidenciaDao(): EvidenciaDao
}
