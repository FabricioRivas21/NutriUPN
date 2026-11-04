package com.example.sqlite_mynutriupn.data.local.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.sqlite_mynutriupn.data.local.Dao.AguaDao
import com.example.sqlite_mynutriupn.data.local.Dao.PerfilDao
import com.example.sqlite_mynutriupn.data.local.Entity.AguaEntity
import com.example.sqlite_mynutriupn.data.local.Entity.Perfil_Entity

@Database(entities = [Perfil_Entity::class, AguaEntity::class], version = 2, exportSchema = false)
abstract class NutriDatabase: RoomDatabase() {
    abstract fun perfilDao(): PerfilDao
    abstract fun aguaDao(): AguaDao // <-- Añadido el DAO de agua

    companion object{
        @Volatile
        private var INSTANCE: NutriDatabase? = null

        fun getDatabase(context: Context): NutriDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutriDatabase::class.java,
                    "nutriUPN_DB"
                )
                    // Como cambiamos la versión de 1 a 2, por seguridad en desarrollo
                    // podemos usar fallbackToDestructiveMigration() para que recree la BD si detecta cambios
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}