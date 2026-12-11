package com.example.poyect.util

import androidx.annotation.StringRes
import com.example.poyect.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/*
 * Validaciones del apartado 7 de la especificación.
 * Las funciones error*() devuelven el id del texto de error o null si el valor es válido.
 * Las funciones parsear*() devuelven el valor ya convertido o null si no es válido.
 */

const val CONCEPTO_MAX = 30
const val IMPORTE_MAX = 999_999.99

/** Número positivo con `,` o `.` como separador decimal y como mucho 2 decimales. */
private val REGEX_NUMERO = Regex("""^\d+([.,]\d{1,2})?$""")

/** Número con cualquier cantidad de decimales (para distinguir el error de "demasiados decimales"). */
private val REGEX_NUMERO_LIBRE = Regex("""^\d+([.,]\d+)?$""")

/** Fecha `dd/mm/aaaa` estricta: rechaza 31/02/2026. */
private val FORMATO_CAMPO: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)

/** Fecha `AAAA-MM-DD` estricta (la que se guarda en Room y en el CSV). */
private val FORMATO_ISO: DateTimeFormatter =
    DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT)

// ---------- Concepto ----------

@StringRes
fun errorConcepto(texto: String): Int? = when {
    texto.isBlank() -> R.string.error_concepto_vacio
    texto.length > CONCEPTO_MAX -> R.string.error_concepto_largo
    texto.contains(';') -> R.string.error_concepto_punto_coma
    else -> null
}

// ---------- Importe ----------

@StringRes
fun errorImporte(texto: String): Int? {
    val limpio = texto.trim()
    if (!REGEX_NUMERO_LIBRE.matches(limpio)) return R.string.error_importe_numero
    if (!REGEX_NUMERO.matches(limpio)) return R.string.error_importe_decimales
    val valor = limpio.replace(',', '.').toDouble()
    return when {
        valor <= 0.0 -> R.string.error_importe_cero
        valor > IMPORTE_MAX -> R.string.error_importe_maximo
        else -> null
    }
}

/** Importe ya validado (0.01 a 999999.99) y redondeado a céntimos, o null. */
fun parsearImporte(texto: String): Double? =
    if (errorImporte(texto) == null) aCentimos(texto.trim().replace(',', '.').toDouble()) / 100.0 else null

// ---------- Sueldo habitual ----------

/** Igual que el importe, pero se admite vacío (se guarda 0) y el 0. */
@StringRes
fun errorSueldo(texto: String): Int? {
    val limpio = texto.trim()
    if (limpio.isEmpty()) return null
    if (!REGEX_NUMERO_LIBRE.matches(limpio)) return R.string.error_importe_numero
    if (!REGEX_NUMERO.matches(limpio)) return R.string.error_importe_decimales
    return if (limpio.replace(',', '.').toDouble() > IMPORTE_MAX) R.string.error_importe_maximo else null
}

/** Sueldo ya validado (vacío = 0.0) o null. */
fun parsearSueldo(texto: String): Double? = when {
    errorSueldo(texto) != null -> null
    texto.isBlank() -> 0.0
    else -> texto.trim().replace(',', '.').toDouble()
}

// ---------- Fecha ----------

private fun anioValido(fecha: LocalDate) = fecha.year in 2000..2099

/** Convierte `dd/mm/aaaa` en fecha real con año 2000-2099, o null. */
fun parsearFechaCampo(texto: String): LocalDate? =
    runCatching { LocalDate.parse(texto.trim(), FORMATO_CAMPO) }.getOrNull()?.takeIf(::anioValido)

/** Convierte `AAAA-MM-DD` en fecha real con año 2000-2099, o null. */
fun parsearFechaIso(texto: String): LocalDate? =
    runCatching { LocalDate.parse(texto.trim(), FORMATO_ISO) }.getOrNull()?.takeIf(::anioValido)

@StringRes
fun errorFecha(texto: String): Int? =
    if (parsearFechaCampo(texto) == null) R.string.error_fecha else null

/** Fecha en formato del campo de texto: `dd/mm/aaaa`. */
fun LocalDate.aTextoCampo(): String = format(FORMATO_CAMPO)

/** Fecha en formato de Room y CSV: `AAAA-MM-DD`. */
fun LocalDate.aTextoIso(): String = format(FORMATO_ISO)
