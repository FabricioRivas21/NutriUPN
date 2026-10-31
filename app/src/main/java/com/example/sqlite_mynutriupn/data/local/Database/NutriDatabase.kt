package com.example.sqlite_mynutriupn.data.local.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.sqlite_mynutriupn.data.local.Dao.PerfilDao
import com.example.sqlite_mynutriupn.data.local.Entity.Perfil_Entity


@Database(entities = [Perfil_Entity::class], version = 1, exportSchema = false)
abstract class NutriDatabase: RoomDatabase() {
    abstract fun  perfilDao(): PerfilDao

    companion object{
        @Volatile
        private var INSTANCE: NutriDatabase? = null

        fun getDatabase(context: Context): NutriDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutriDatabase::class.java,
                    "nutriUPN_DB"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }

}