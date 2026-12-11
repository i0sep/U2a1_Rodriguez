package com.example.poyect.ui.movimiento

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.example.poyect.data.Categoria
import com.example.poyect.data.Movimiento
import com.example.poyect.data.MovimientosRepositorio
import com.example.poyect.data.PreferenciasRepositorio
import com.example.poyect.data.TipoMovimiento
import com.example.poyect.ui.navegacion.Rutas
import com.example.poyect.util.aTextoCampo
import com.example.poyect.util.aTextoIso
import com.example.poyect.util.errorConcepto
import com.example.poyect.util.errorFecha
import com.example.poyect.util.errorImporte
import com.example.poyect.util.importeParaCampo
import com.example.poyect.util.parsearFechaCampo
import com.example.poyect.util.parsearFechaIso
import com.example.poyect.util.parsearImporte
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/** Estado de P-02. Los campos son texto tal como los escribe el usuario; los errores se calculan. */
data class MovimientoUiState(
    val esNuevo: Boolean = true,
    val cargado: Boolean = false,
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val categoria: Categoria = Categoria.deTipo(TipoMovimiento.GASTO).first(),
    val concepto: String = "",
    val importe: String = "",
    val fecha: String = ""
) {
    /** Categorías que se ofrecen en el desplegable: solo las del tipo elegido. */
    val categorias: List<Categoria> = Categoria.deTipo(tipo)

    @StringRes val errorConcepto: Int? = errorConcepto(concepto)
    @StringRes val errorImporte: Int? = errorImporte(importe)
    @StringRes val errorFecha: Int? = errorFecha(fecha)

    /** Guardar solo se activa si todo es válido (apartado 7). */
    val puedeGuardar: Boolean = cargado && errorConcepto == null && errorImporte == null && errorFecha == null
}

@OptIn(SavedStateHandleSaveableApi::class)
class MovimientoViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val movimientosRepositorio: MovimientosRepositorio,
    private val preferenciasRepositorio: PreferenciasRepositorio
) : ViewModel() {

    /** Id del movimiento que se edita, o -1 si es nuevo. */
    private val id: Long = savedStateHandle[Rutas.ARG_ID] ?: -1L
    private val esNuevo = id < 0

    /*
     * Los campos del formulario son estado de Compose guardado en el SavedStateHandle:
     * la pantalla se actualiza al instante al escribir y no se pierde nada al girar (PA-32).
     */
    private var tipo by savedStateHandle.saveable { mutableStateOf(TipoMovimiento.GASTO) }
    private var categoria by savedStateHandle.saveable { mutableStateOf(Categoria.deTipo(TipoMovimiento.GASTO).first()) }
    private var concepto by savedStateHandle.saveable { mutableStateOf("") }
    private var importe by savedStateHandle.saveable { mutableStateOf("") }
    private var fecha by savedStateHandle.saveable { mutableStateOf("") }
    private var cargado by savedStateHandle.saveable { mutableStateOf(false) }

    /** Estado actual del formulario (Compose se recompone cuando cambia cualquier campo). */
    val uiState: MovimientoUiState
        get() = MovimientoUiState(esNuevo, cargado, tipo, categoria, concepto, importe, fecha)

    private var guardando = false

    /** Aviso de que se ha guardado, para volver a P-01. */
    private val _guardado = Channel<Unit>(Channel.CONFLATED)
    val guardado: Flow<Unit> = _guardado.receiveAsFlow()

    init {
        // Solo se rellena la primera vez; tras un giro ya está todo en el SavedStateHandle.
        if (!cargado) {
            if (esNuevo) {
                fecha = fechaPropuesta().aTextoCampo()
                cargado = true
            } else {
                viewModelScope.launch {
                    movimientosRepositorio.obtener(id)?.let { m ->
                        tipo = m.tipo
                        categoria = m.categoria
                        concepto = m.concepto
                        importe = importeParaCampo(m.importe)
                        fecha = parsearFechaIso(m.fecha)?.aTextoCampo() ?: ""
                    }
                    cargado = true
                }
            }
        }
    }

    /** RF-07: hoy si se ve el mes actual; si no, el día 1 del mes que se está viendo. */
    private fun fechaPropuesta(): LocalDate {
        val hoy = LocalDate.now()
        val anio: Int = savedStateHandle[Rutas.ARG_ANIO] ?: -1
        val mes: Int = savedStateHandle[Rutas.ARG_MES] ?: -1
        if (anio < 0 || mes < 0) return hoy
        val visto = YearMonth.of(anio, mes)
        return if (visto == YearMonth.from(hoy)) hoy else visto.atDay(1)
    }

    /**
     * Al cambiar el tipo, la categoría pasa a la primera de ese tipo.
     * RF-06: al elegir Ingreso en un movimiento nuevo, si hay sueldo habitual (> 0),
     * se rellenan el importe y el concepto que estén vacíos ([conceptoNomina] viene de strings.xml).
     */
    fun cambiarTipo(nuevo: TipoMovimiento, conceptoNomina: String) {
        if (nuevo == tipo) return
        tipo = nuevo
        categoria = Categoria.deTipo(nuevo).first()
        if (esNuevo && nuevo == TipoMovimiento.INGRESO) {
            viewModelScope.launch {
                val sueldo = preferenciasRepositorio.sueldo.first()
                if (sueldo > 0 && tipo == TipoMovimiento.INGRESO) {
                    categoria = Categoria.NOMINA
                    if (importe.isBlank()) importe = importeParaCampo(sueldo)
                    if (concepto.isBlank()) concepto = conceptoNomina
                }
            }
        }
    }

    fun cambiarCategoria(nueva: Categoria) { categoria = nueva }
    fun cambiarConcepto(texto: String) { concepto = texto }
    fun cambiarImporte(texto: String) { importe = texto }
    fun cambiarFecha(texto: String) { fecha = texto }

    /** Inserta o actualiza en Room y avisa a la pantalla para volver a P-01. */
    fun guardar() {
        val estado = uiState
        // Evita guardar dos veces si se pulsa Guardar muy rápido
        if (!estado.puedeGuardar || guardando) return
        guardando = true
        val movimiento = Movimiento(
            id = if (esNuevo) 0 else id,
            tipo = estado.tipo,
            categoria = estado.categoria,
            concepto = estado.concepto.trim(),
            importe = parsearImporte(estado.importe)!!,
            fecha = parsearFechaCampo(estado.fecha)!!.aTextoIso()
        )
        viewModelScope.launch {
            if (esNuevo) movimientosRepositorio.insertar(movimiento)
            else movimientosRepositorio.actualizar(movimiento)
            _guardado.send(Unit)
        }
    }
}
