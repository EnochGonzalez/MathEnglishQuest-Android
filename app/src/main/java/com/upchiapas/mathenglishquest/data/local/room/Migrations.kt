package com.upchiapas.mathenglishquest.data.local.room

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Versión 2 -> 3: agrega la tabla de evidencias SIN tocar las cuentas que ya existen. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `evidencias` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`usuarioId` INTEGER NOT NULL, " +
                "`rutaImagen` TEXT NOT NULL, " +
                "`fecha` INTEGER NOT NULL, " +
                "`dificultad` TEXT NOT NULL, " +
                "`categorias` TEXT NOT NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_evidencias_usuarioId` ON `evidencias` (`usuarioId`)")
    }
}

/**
 * Versión 3 -> 4: cada evidencia guarda el ejercicio. La tabla se reconstruye (en vez de usar ALTER TABLE con DEFAULT)
 * para que el esquema quede exactamente como Room lo espera. Las fotos ya guardadas se conservan.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE `evidencias_nueva` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`usuarioId` INTEGER NOT NULL, " +
                "`rutaImagen` TEXT NOT NULL, " +
                "`fecha` INTEGER NOT NULL, " +
                "`dificultad` TEXT NOT NULL, " +
                "`categorias` TEXT NOT NULL, " +
                "`ejercicio` TEXT NOT NULL)"
        )
        db.execSQL(
            "INSERT INTO `evidencias_nueva` (`id`, `usuarioId`, `rutaImagen`, `fecha`, `dificultad`, `categorias`, `ejercicio`) " +
                "SELECT `id`, `usuarioId`, `rutaImagen`, `fecha`, `dificultad`, `categorias`, '' FROM `evidencias`"
        )
        db.execSQL("DROP TABLE `evidencias`")
        db.execSQL("ALTER TABLE `evidencias_nueva` RENAME TO `evidencias`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_evidencias_usuarioId` ON `evidencias` (`usuarioId`)")
    }
}

/**
 * Versión 4 -> 5: cada cuenta guarda el UID de Firebase Auth.
 * Las cuentas que ya existían se quedan con `firebaseUid` en null hasta que vuelvan a entrar.
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `firebaseUid` TEXT")
    }
}

/**
 * Versión 5 -> 6: las evidencias se sincronizan con Firebase (id del documento y ruta en
 * Storage) y el perfil guarda el contador de evidencias que ve el maestro.
 */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `evidencias` ADD COLUMN `firebaseId` TEXT")
        db.execSQL("ALTER TABLE `evidencias` ADD COLUMN `storagePath` TEXT")
        db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `totalEvidencias` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `ultimaEvidencia` INTEGER")
    }
}

/**
 * Versión 6 -> 7: agrega índices en columnas de búsqueda frecuente (`claseId`, `firebaseUid`,
 * `firebaseId` y `(usuarioId, fecha)`) para mantener consultas rápidas al escalar usuarios y evidencias.
 */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_usuarios_claseId` ON `usuarios` (`claseId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_usuarios_firebaseUid` ON `usuarios` (`firebaseUid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_evidencias_firebaseId` ON `evidencias` (`firebaseId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_evidencias_usuarioId_fecha` ON `evidencias` (`usuarioId`, `fecha`)")
    }
}
