package com.example.poyect.data

import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

/** Repositorio de movimientos: traduce "mes" a rango de fechas y delega en el DAO. */
class MovimientosRepositorio(private val dao: MovimientoDao) {

    /** Primer día del mes en formato `AAAA-MM-01`. */
    private fun desde(mes: YearMonth) = "%04d-%02d-01".format(mes.year, mes.monthValue)

    /** Último día posible del mes (`AAAA-MM-31`), como dice la especificación. */
    private fun hasta(mes: YearMonth) = "%04d-%02d-31".format(mes.year, mes.monthValue)

    fun movimientosDelMes(mes: YearMonth): Flow<List<Movimiento>> =
        dao.movimientosEntre(desde(mes), hasta(mes))

    suspend fun listaDelMes(mes: YearMonth): List<Movimiento> =
        dao.listaEntre(desde(mes), hasta(mes))

    suspend fun obtener(id: Long): Movimiento? = dao.obtener(id)

    suspend fun insertar(movimiento: Movimiento) = dao.insertar(movimiento)

    suspend fun actualizar(movimiento: Movimiento) = dao.actualizar(movimiento)

    suspend fun borrar(movimiento: Movimiento) = dao.borrar(movimiento)

    /** Sustituye los movimientos del mes por los indicados (importar CSV). */
    suspend fun sustituirMes(mes: YearMonth, nuevos: List<Movimiento>) =
        dao.sustituir(desde(mes), hasta(mes), nuevos)
}
