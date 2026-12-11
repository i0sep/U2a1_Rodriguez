package com.example.poyect.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Acceso a la tabla `movimientos`. Las fechas `desde`/`hasta` van en formato `AAAA-MM-DD`. */
@Dao
interface MovimientoDao {

    @Insert
    suspend fun insertar(movimiento: Movimiento): Long

    @Insert
    suspend fun insertarTodos(movimientos: List<Movimiento>)

    @Update
    suspend fun actualizar(movimiento: Movimiento)

    @Delete
    suspend fun borrar(movimiento: Movimiento)

    @Query("SELECT * FROM movimientos WHERE id = :id")
    suspend fun obtener(id: Long): Movimiento?

    /** Movimientos de un rango de fechas, del más reciente al más antiguo (se actualiza solo). */
    @Query("SELECT * FROM movimientos WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha DESC, id DESC")
    fun movimientosEntre(desde: String, hasta: String): Flow<List<Movimiento>>

    /** Igual que [movimientosEntre] pero leído una sola vez (para exportar). */
    @Query("SELECT * FROM movimientos WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha DESC, id DESC")
    suspend fun listaEntre(desde: String, hasta: String): List<Movimiento>

    @Query("DELETE FROM movimientos WHERE fecha BETWEEN :desde AND :hasta")
    suspend fun borrarEntre(desde: String, hasta: String)

    /** Sustituye los movimientos del rango por los nuevos en una sola transacción (importar). */
    @Transaction
    suspend fun sustituir(desde: String, hasta: String, nuevos: List<Movimiento>) {
        borrarEntre(desde, hasta)
        insertarTodos(nuevos)
    }
}
