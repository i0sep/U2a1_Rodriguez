package com.example.poyect.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poyect.CuantoMeQuedaApplication
import com.example.poyect.ui.ajustes.AjustesViewModel
import com.example.poyect.ui.mes.MesViewModel
import com.example.poyect.ui.movimiento.MovimientoViewModel

/** Fábrica de todos los ViewModel de la app: les pasa los repositorios del AppContainer. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val container = aplicacion().container
            MesViewModel(
                createSavedStateHandle(),
                container.movimientosRepositorio,
                container.preferenciasRepositorio,
                container.ficherosRepositorio
            )
        }
        initializer {
            val container = aplicacion().container
            MovimientoViewModel(
                createSavedStateHandle(),
                container.movimientosRepositorio,
                container.preferenciasRepositorio
            )
        }
        initializer {
            AjustesViewModel(createSavedStateHandle(), aplicacion().container.preferenciasRepositorio)
        }
    }
}

/** Obtiene la Application de la app desde los extras de creación del ViewModel. */
fun CreationExtras.aplicacion(): CuantoMeQuedaApplication =
    this[APPLICATION_KEY] as CuantoMeQuedaApplication
