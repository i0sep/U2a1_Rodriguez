package com.example.poyect.ui

import android.content.Context
import androidx.annotation.StringRes

/**
 * Mensaje para un Snackbar, independiente del Context (los ViewModel no usan Context).
 * [siguiente] permite encadenar otro texto detrás, por ejemplo
 * «Importados 3 movimientos» + «(1 líneas ignoradas)» en M-06.
 */
data class Mensaje(
    @param:StringRes val id: Int,
    val args: List<Any> = emptyList(),
    val siguiente: Mensaje? = null
) {
    /** Texto final del mensaje, ya con sus argumentos. */
    fun texto(context: Context): String {
        val propio = context.getString(id, *args.toTypedArray())
        return if (siguiente == null) propio else propio + " " + siguiente.texto(context)
    }
}
