package com.example.poyect.data

import com.example.poyect.util.aLineaCsv
import com.example.poyect.util.parsearLineaCsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.YearMonth

/** Resultado de leer el CSV de un mes. */
sealed interface ResultadoLectura {
    /** No existe `movimientos_AAAA_MM.csv` (M-07). */
    data object NoExiste : ResultadoLectura

    /** No se ha podido leer el archivo. */
    data object Error : ResultadoLectura

    /** Movimientos válidos y número de líneas ignoradas. */
    data class Leido(val validos: List<Movimiento>, val ignoradas: Int) : ResultadoLectura
}

/**
 * Exportar e importar los movimientos de un mes en CSV (RF-12, RF-13).
 * [carpeta] devuelve `context.filesDir`, la carpeta privada de la app. Se llama dentro de
 * withContext(Dispatchers.IO) porque obtenerla puede tocar el disco: que la función sea `suspend`
 * no la saca del hilo principal, lo que la saca es el withContext.
 */
class FicherosRepositorio(private val carpeta: () -> File?) {

    companion object {
        /** `movimientos_AAAA_MM.csv`, por ejemplo `movimientos_2026_12.csv`. */
        fun nombreArchivo(mes: YearMonth): String =
            "movimientos_%04d_%02d.csv".format(mes.year, mes.monthValue)
    }

    private fun archivo(mes: YearMonth): File? = carpeta()?.let { File(it, nombreArchivo(mes)) }

    /** Escribe (sobrescribiendo) el CSV del mes. Devuelve false si falla. */
    suspend fun exportar(mes: YearMonth, movimientos: List<Movimiento>): Boolean =
        withContext(Dispatchers.IO) {
            val destino = archivo(mes) ?: return@withContext false
            runCatching {
                destino.writeText(movimientos.joinToString("") { it.aLineaCsv() + "\n" })
            }.isSuccess
        }

    /**
     * Lee el CSV del mes. Las líneas en blanco se saltan sin contarlas;
     * el resto que no sea válido cuenta como ignorada.
     */
    suspend fun leer(mes: YearMonth): ResultadoLectura = withContext(Dispatchers.IO) {
        val origen = archivo(mes)
        if (origen == null || !origen.exists()) return@withContext ResultadoLectura.NoExiste
        val lineas = runCatching { origen.readLines() }.getOrElse { return@withContext ResultadoLectura.Error }
            .filter { it.isNotBlank() }
        val validos = lineas.mapNotNull { parsearLineaCsv(it, mes) }
        ResultadoLectura.Leido(validos, lineas.size - validos.size)
    }
}
