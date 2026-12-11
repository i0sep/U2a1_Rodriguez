package com.example.poyect.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/** DataStore de preferencias, uno solo para toda la app. */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias")

/** Contenedor de dependencias: crea los repositorios una sola vez para toda la app. */
class AppContainer(context: Context) {

    val movimientosRepositorio: MovimientosRepositorio by lazy {
        MovimientosRepositorio(CuentasDatabase.obtener(context).movimientoDao())
    }

    val preferenciasRepositorio: PreferenciasRepositorio by lazy {
        PreferenciasRepositorio(context.dataStore)
    }

    val ficherosRepositorio: FicherosRepositorio by lazy {
        FicherosRepositorio { context.getExternalFilesDir(null) }
    }
}
