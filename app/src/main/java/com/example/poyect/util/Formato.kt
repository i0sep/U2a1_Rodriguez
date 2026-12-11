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
