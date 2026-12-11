package com.example.poyect.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Moneda elegida en Ajustes. Solo cambia el símbolo, nunca convierte importes. */
enum class Moneda(val simbolo: String) {
    EUR("€"),
    USD("$");

    companion object {
        /** Convierte el texto guardado en DataStore; si no es válido, EUR. */
        fun deCodigo(codigo: String?): Moneda = entries.firstOrNull { it.name == codigo } ?: EUR
    }
}

/** Preferencias del usuario guardadas en DataStore: sueldo habitual y moneda. */
class PreferenciasRepositorio(private val dataStore: DataStore<Preferences>) {

    private companion object {
        val SUELDO = doublePreferencesKey("sueldo_habitual")
        val MONEDA = stringPreferencesKey("moneda")
    }

    /** Sueldo habitual (0.0 si no se ha guardado nunca). */
    val sueldo: Flow<Double> = dataStore.data.map { it[SUELDO] ?: 0.0 }

    /** Moneda elegida (EUR por defecto). */
    val moneda: Flow<Moneda> = dataStore.data.map { Moneda.deCodigo(it[MONEDA]) }

    suspend fun guardarSueldo(valor: Double) {
        dataStore.edit { it[SUELDO] = valor }
    }

    suspend fun guardarMoneda(moneda: Moneda) {
        dataStore.edit { it[MONEDA] = moneda.name }
    }
}
