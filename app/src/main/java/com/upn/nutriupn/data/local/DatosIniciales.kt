package com.upn.nutriupn.data.local

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Cuenta de demostracion y sus datos de Inicio (sin backend todavia), documentada en el README.
 * Se insertan al abrir la base, solo si la cuenta todavia no existe.
 */
object DatosIniciales {
    private const val CORREO_DEMO = "estudiante@upn.pe"
    private const val PASSWORD_DEMO = "NutriUPN2026"
    private const val SAL_DEMO = "nutriupn-demo"

    fun sembrar(db: SupportSQLiteDatabase) {
        val existe = db.query("SELECT COUNT(*) FROM usuarios WHERE id = 1").use { it.moveToFirst() && it.getInt(0) > 0 }
        if (existe) return

        db.execSQL(
            """INSERT INTO usuarios (id, nombre, correo, passwordHash, passwordSal, metaAguaMl, metaKcal, avatar, sesionActiva, peso, altura, edad, nivelActividad)
               VALUES (1, ?, ?, ?, ?, 2500, 2100, ?, 0, 70.0, 170.0, 25, 'Sedentario')""",
            arrayOf<Any>(
                "Fabricio Rivas", CORREO_DEMO, Seguridad.hash(PASSWORD_DEMO, SAL_DEMO), SAL_DEMO, "img_avatar_fabricio"
            )
        )
        comida(db, "DESAYUNO", "Tazón de avena con plátano y leche descremada", "Avena con manzana y chía",
            495, 420, 14, 66, 8, "Fibra alta", "img_comida_avena_platano", "img_comida_avena_manzana")
        comida(db, "SNACKS", "Manzana verde con almendras", "1 barra de frutos secos",
            660, 180, 4, 22, 10, "Snack cognitivo", "img_comida_manzana_almendras", "img_comida_barra_frutos")
        comida(db, "ALMUERZO", "Pechuga de pollo a la plancha con quinua y palta", "Pollo con quinua y ensalada",
            815, 680, 42, 54, 18, "Alimento balanceado campus UPN", "img_comida_pechuga_quinua", "img_comida_pollo_quinua")
        db.execSQL(
            """INSERT INTO comidas (usuarioId, tipo, nombre, resumen, horaMinutos, kcal, proteinasG, carbosG,
                grasasG, detalle, imagen, imagenResumen, completada, metaKcal)
               VALUES (1, 'CENA', 'Cena Programada', 'Ensalada tibia con atún', 1170, 0, 0, 0, 0, '', NULL, NULL, 0, 450)"""
        )
        db.execSQL("INSERT OR IGNORE INTO hidratacion (usuarioId, consumoMl) VALUES (1, 1250)")
        // Las 2 guias favoritas del diseno
        db.execSQL("INSERT OR IGNORE INTO favoritos (usuarioId, guiaId) VALUES (1, 2), (1, 3)")
    }

    private fun comida(
        db: SupportSQLiteDatabase, tipo: String, nombre: String, resumen: String, hora: Int, kcal: Int,
        proteinas: Int, carbos: Int, grasas: Int, detalle: String, imagen: String, imagenResumen: String
    ) {
        db.execSQL(
            """INSERT INTO comidas (usuarioId, tipo, nombre, resumen, horaMinutos, kcal, proteinasG, carbosG,
                grasasG, detalle, imagen, imagenResumen, completada, metaKcal)
               VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 0)""",
            arrayOf<Any>(tipo, nombre, resumen, hora, kcal, proteinas, carbos, grasas, detalle, imagen, imagenResumen)
        )
    }
}
