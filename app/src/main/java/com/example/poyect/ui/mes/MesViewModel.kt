package com.example.poyect.ui.mes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poyect.R
import com.example.poyect.data.FicherosRepositorio
import com.example.poyect.data.Moneda
import com.example.poyect.data.Movimiento
import com.example.poyect.data.MovimientosRepositorio
import com.example.poyect.data.PreferenciasRepositorio
import com.example.poyect.data.ResultadoLectura
import com.example.poyect.data.TipoMovimiento
import com.example.poyect.ui.Mensaje
import com.example.poyect.ui.navegacion.Rutas
import com.example.poyect.util.aCentimos
import com.example.poyect.util.sumarImportes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

/** Estado de P-01: el mes que se ve, sus movimientos y la moneda. Los totales se calculan. */
data class MesUiState(
    val mes: YearMonth,
    val movimientos: List<Movimiento> = emptyList(),
    val moneda: Moneda = Moneda.EUR
) {
    // Las sumas se hacen en céntimos para no arrastrar errores de redondeo del Double
    val ingresos: Double = sumarImportes(movimientos.filter { it.tipo == TipoMovimiento.INGRESO }.map { it.importe })
    val gastos: Double = sumarImportes(movimientos.filter { it.tipo == TipoMovimiento.GASTO }.map { it.importe })
    val teQuedan: Double = (aCentimos(ingresos) - aCentimos(gastos)) / 100.0
}

class MesViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val movimientosRepositorio: MovimientosRepositorio,
    preferenciasRepositorio: PreferenciasRepositorio,
    private val ficherosRepositorio: FicherosRepositorio
) : ViewModel() {

    init {
        // Si no llega un mes por la navegación (RF-15) se muestra el mes actual.
        // Año y mes se guardan en el SavedStateHandle: sobreviven al giro (PA-33) pero no al cierre (PA-34).
        if ((savedStateHandle.get<Int>(Rutas.ARG_ANIO) ?: SIN_VALOR) == SIN_VALOR) {
            val hoy = YearMonth.now()
            savedStateHandle[Rutas.ARG_ANIO] = hoy.year
            savedStateHandle[Rutas.ARG_MES] = hoy.monthValue
        }
    }

    /** Mes que se está viendo. */
    private val mesVisto: Flow<YearMonth> = combine(
        savedStateHandle.getStateFlow(Rutas.ARG_ANIO, 0),
        savedStateHandle.getStateFlow(Rutas.ARG_MES, 1)
    ) { anio, mes -> YearMonth.of(anio, mes) }

    private val mesActual: YearMonth
        get() = YearMonth.of(savedStateHandle[Rutas.ARG_ANIO]!!, savedStateHandle.get<Int>(Rutas.ARG_MES)!!)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MesUiState> = mesVisto
        .flatMapLatest { mes ->
            // Room avisa solo cuando cambian los movimientos; DataStore cuando cambia la moneda
            combine(
                movimientosRepositorio.movimientosDelMes(mes),
                preferenciasRepositorio.moneda
            ) { lista, moneda -> MesUiState(mes, lista, moneda) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MesUiState(mesActual))

    /** Mensajes para el Snackbar (se consumen una sola vez). */
    private val _mensajes = Channel<Mensaje>(Channel.BUFFERED)
    val mensajes: Flow<Mensaje> = _mensajes.receiveAsFlow()

    /** RF-02: mes anterior. */
    fun mesAnterior() = cambiarMes(mesActual.minusMonths(1))

    /** RF-02: mes siguiente. */
    fun mesSiguiente() = cambiarMes(mesActual.plusMonths(1))

    private fun cambiarMes(nuevo: YearMonth) {
        savedStateHandle[Rutas.ARG_ANIO] = nuevo.year
        savedStateHandle[Rutas.ARG_MES] = nuevo.monthValue
    }

    /** RF-09: borra el movimiento (ya confirmado en D-01) y avisa con M-03. */
    fun borrar(movimiento: Movimiento) {
        viewModelScope.launch {
            movimientosRepositorio.borrar(movimiento)
            _mensajes.send(Mensaje(R.string.m03_borrado))
        }
    }

    /** RF-12: escribe el CSV del mes que se ve (M-04 o M-05). */
    fun exportar() {
        val mes = mesActual
        viewModelScope.launch {
            val lista = movimientosRepositorio.listaDelMes(mes)
            val nombre = FicherosRepositorio.nombreArchivo(mes)
            val mensaje = if (ficherosRepositorio.exportar(mes, lista)) Mensaje(R.string.m04_exportado, listOf(nombre))
            else Mensaje(R.string.m05_error_exportar)
            _mensajes.send(mensaje)
        }
    }

    /**
     * RF-13: sustituye los movimientos del mes por los del CSV (ya confirmado en D-02).
     * Si no hay archivo (M-07) o no tiene líneas válidas (M-08) no se borra nada.
     */
    fun importar() {
        val mes = mesActual
        viewModelScope.launch {
            val mensaje = when (val resultado = ficherosRepositorio.leer(mes)) {
                ResultadoLectura.NoExiste ->
                    Mensaje(R.string.m07_sin_archivo, listOf(FicherosRepositorio.nombreArchivo(mes)))
                ResultadoLectura.Error -> Mensaje(R.string.m08_sin_validos)
                is ResultadoLectura.Leido -> {
                    if (resultado.validos.isEmpty()) {
                        Mensaje(R.string.m08_sin_validos)
                    } else {
                        // Se insertan al revés para que los ids sigan el orden original del archivo
                        // (el CSV va del más reciente al más antiguo)
                        movimientosRepositorio.sustituirMes(mes, resultado.validos.reversed())
                        Mensaje(
                            R.string.m06_importados,
                            listOf(resultado.validos.size),
                            siguiente = if (resultado.ignoradas > 0)
                                Mensaje(R.string.m06_ignoradas, listOf(resultado.ignoradas)) else null
                        )
                    }
                }
            }
            _mensajes.send(mensaje)
        }
    }

    private companion object {
        const val SIN_VALOR = -1
    }
}

