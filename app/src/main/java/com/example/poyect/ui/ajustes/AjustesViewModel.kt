package com.example.poyect.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.example.poyect.R
import com.example.poyect.data.Moneda
import com.example.poyect.data.PreferenciasRepositorio
import com.example.poyect.ui.Mensaje
import com.example.poyect.util.errorSueldo
import com.example.poyect.util.importeParaCampo
import com.example.poyect.util.parsearSueldo
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Estado de P-03: sueldo tal como se escribe y moneda elegida. */
data class AjustesUiState(
    val sueldo: String = "",
    val moneda: Moneda = Moneda.EUR,
    val cargado: Boolean = false
) {
    @StringRes val errorSueldo: Int? = errorSueldo(sueldo)
    val puedeGuardar: Boolean = cargado && errorSueldo == null
}

@OptIn(SavedStateHandleSaveableApi::class)
class AjustesViewModel(
    savedStateHandle: SavedStateHandle,
    private val preferenciasRepositorio: PreferenciasRepositorio
) : ViewModel() {

    /** Texto del campo sueldo: se guarda en el SavedStateHandle para no perderlo al girar. */
    private var sueldo by savedStateHandle.saveable { mutableStateOf("") }
    private var cargado by savedStateHandle.saveable { mutableStateOf(false) }

    /** Moneda actual, siempre la que hay en DataStore. */
    private var moneda by mutableStateOf(Moneda.EUR)

    val uiState: AjustesUiState
        get() = AjustesUiState(sueldo, moneda, cargado)

    private val _mensajes = Channel<Mensaje>(Channel.BUFFERED)
    val mensajes: Flow<Mensaje> = _mensajes.receiveAsFlow()

    init {
        // El campo se rellena una sola vez con el sueldo guardado (vacío si es 0)
        if (!cargado) {
            viewModelScope.launch {
                val guardado = preferenciasRepositorio.sueldo.first()
                sueldo = if (guardado > 0) importeParaCampo(guardado) else ""
                cargado = true
            }
        }
        viewModelScope.launch {
            preferenciasRepositorio.moneda.collect { moneda = it }
        }
    }

    fun cambiarSueldo(texto: String) { sueldo = texto }

    /** RF-10: guarda el sueldo en DataStore (vacío = 0) y avisa con M-02. */
    fun guardarSueldo() {
        val valor = parsearSueldo(sueldo) ?: return
        viewModelScope.launch {
            preferenciasRepositorio.guardarSueldo(valor)
            _mensajes.send(Mensaje(R.string.m02_sueldo_guardado))
        }
    }

    /** RF-11: la moneda se guarda en cuanto se elige. */
    fun cambiarMoneda(nueva: Moneda) {
        viewModelScope.launch { preferenciasRepositorio.guardarMoneda(nueva) }
    }
}
