package com.upn.nutriupn.data.local

import androidx.sqlite.db.SupportSQLiteDatabase

/** Cuenta de demostracion (sin backend todavia), documentada en el README. Se inserta al abrir la base, solo si no existe. */
object DatosIniciales {
    private const val CORREO_DEMO = "estudiante@upn.pe"
    private const val PASSWORD_DEMO = "NutriUPN2026"
    private const val SAL_DEMO = "nutriupn-demo"

    fun sembrar(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT OR IGNORE INTO usuarios (id, nombre, correo, passwordHash, passwordSal, sesionActiva) VALUES (1, ?, ?, ?, ?, 0)",
            arrayOf<Any>("Fabricio Rivas", CORREO_DEMO, Seguridad.hash(PASSWORD_DEMO, SAL_DEMO), SAL_DEMO)
        )
    }
}
