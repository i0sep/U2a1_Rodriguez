package com.example.poyect.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Base de datos Room de la app. Los enum se guardan como texto con su nombre. */
@Database(entities = [Movimiento::class], version = 1, exportSchema = false)
abstract class CuentasDatabase : RoomDatabase() {

    abstract fun movimientoDao(): MovimientoDao

    companion object {
        @Volatile
        private var instancia: CuentasDatabase? = null

        /** Devuelve la única instancia de la base de datos, creándola si hace falta. */
        fun obtener(context: Context): CuentasDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(context, CuentasDatabase::class.java, "cuentas_database")
                    .build()
                    .also { instancia = it }
            }
    }
}
