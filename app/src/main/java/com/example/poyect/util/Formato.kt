package com.example.poyect.util

import com.example.poyect.data.Moneda
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

/** Símbolos españoles fijos: miles con `.` y decimales con `,`, sea cual sea el idioma del móvil. */
private val SIMBOLOS = DecimalFormatSymbols().apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}

/**
 * Importe para mostrar en pantalla: `1.400,00 €`.
 * Se crea un DecimalFormat por llamada porque no es seguro compartirlo entre hilos.
 */
fun formatearImporte(valor: Double, moneda: Moneda): String =
    DecimalFormat("#,##0.00", SIMBOLOS).format(valor) + " " + moneda.simbolo

/** Importe para rellenar un campo de texto editable: `1400,00` (sin miles ni símbolo). */
fun importeParaCampo(valor: Double): String =
    DecimalFormat("0.00", SIMBOLOS).format(valor)

/**
 * Importe en céntimos enteros: 12.5 → 1250.
 * Un Double no guarda exacto 0,10 ni 0,20; redondeando a céntimos se quita ese error.
 */
fun aCentimos(importe: Double): Long = Math.round(importe * 100)

/**
 * Suma de importes sin errores de redondeo: se suma en céntimos (Long, exacto)
 * y solo al final se pasa a euros. Sumar los Double directamente puede dar,
 * por ejemplo, 0,1 + 0,2 = 0,30000000000000004.
 */
fun sumarImportes(importes: Iterable<Double>): Double = importes.sumOf { aCentimos(it) } / 100.0
