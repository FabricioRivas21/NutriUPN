package com.upn.nutriupn.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.upn.nutriupn.data.local.dao.ComidaDao
import com.upn.nutriupn.data.local.dao.FavoritoDao
import com.upn.nutriupn.data.local.dao.HidratacionDao
import com.upn.nutriupn.data.local.dao.UsuarioDao
import com.upn.nutriupn.data.local.entity.ComidaEntity
import com.upn.nutriupn.data.local.entity.FavoritoEntity
import com.upn.nutriupn.data.local.entity.HidratacionEntity
import com.upn.nutriupn.data.local.entity.UsuarioEntity

@Database(
    entities = [UsuarioEntity::class, ComidaEntity::class, HidratacionEntity::class, FavoritoEntity::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun comidaDao(): ComidaDao
    abstract fun hidratacionDao(): HidratacionDao
    abstract fun favoritoDao(): FavoritoDao

    companion object {
        @Volatile
        private var INSTANCIA: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutriupn_database"
                )
                    // En desarrollo: al subir la version se recrea la base y se vuelve a sembrar
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            DatosIniciales.sembrar(db)
                        }
                    }).build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}
