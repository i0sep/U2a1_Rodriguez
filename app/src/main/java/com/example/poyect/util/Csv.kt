package com.example.poyect.util

import com.example.poyect.data.Categoria
import com.example.poyect.data.Movimiento
import com.example.poyect.data.TipoMovimiento
import java.time.YearMonth
import java.util.Locale

/*
 * Formato CSV del apartado 5: sin cabecera, una línea por movimiento,
 * `fecha;tipo;categoria;concepto;importe`, importe con punto y 2 decimales.
 * Ejemplo: 2026-12-03;GASTO;COMIDA;Mercadona;85.00
 */

/** Convierte un movimiento en una línea del CSV. */
fun Movimiento.aLineaCsv(): String =
    listOf(fecha, tipo.name, categoria.name, concepto, String.format(Locale.US, "%.2f", importe))
        .joinToString(";")

/**
 * Convierte una línea del CSV en movimiento (sin id), o null si no cumple el formato,
 * las validaciones del apartado 7 o su fecha no es del [mes] indicado.
 */
fun parsearLineaCsv(linea: String, mes: YearMonth): Movimiento? {
    val campos = linea.split(';')
    if (campos.size != 5) return null
    val (textoFecha, textoTipo, textoCategoria, concepto, textoImporte) = campos

    val fecha = parsearFechaIso(textoFecha) ?: return null
    if (YearMonth.from(fecha) != mes) return null
    val tipo = TipoMovimiento.entries.firstOrNull { it.name == textoTipo } ?: return null
    val categoria = Categoria.entries.firstOrNull { it.name == textoCategoria } ?: return null
    if (categoria.tipo != tipo) return null
    if (errorConcepto(concepto) != null) return null
    // En el CSV el decimal siempre es punto: no se acepta la coma
    if (textoImporte.contains(',')) return null
    val importe = parsearImporte(textoImporte) ?: return null

    return Movimiento(
        tipo = tipo,
        categoria = categoria,
        concepto = concepto,
        importe = importe,
        fecha = fecha.aTextoIso()
    )
}
