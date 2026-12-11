package com.example.poyect.ui.mes

import androidx.annotation.StringRes
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poyect.R
import com.example.poyect.data.FicherosRepositorio
import com.example.poyect.data.Moneda
import com.example.poyect.data.Movimiento
import com.example.poyect.data.TipoMovimiento
import com.example.poyect.ui.AppViewModelProvider
import com.example.poyect.ui.theme.colorSaldo
import com.example.poyect.util.formatearImporte
import kotlinx.coroutines.launch
import java.time.YearMonth

/** P-01 Mes: totales del mes, lista de movimientos y acciones. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMes(
    onNuevo: (YearMonth) -> Unit,
    onEditar: (Long) -> Unit,
    @StringRes mensajeExterno: Int,
    onMensajeExternoMostrado: () -> Unit,
    onAjustes: () -> Unit,
    onResumen: () -> Unit,
    viewModel: MesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    // Id del movimiento pendiente de confirmar en D-01 (se guarda para sobrevivir al giro)
    var idABorrar by rememberSaveable { mutableStateOf<Long?>(null) }
    // D-02 abierto o no
    var confirmarImportar by rememberSaveable { mutableStateOf(false) }

    // Mensajes que manda el ViewModel (borrar, exportar, importar…)
    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it.texto(context)) }
    }
    // Mensaje que llega de otra pantalla (M-01 al guardar en P-02). Se marca como mostrado
    // para que no se repita al girar. El Snackbar se lanza en otro scope porque al marcarlo
    // cambia la clave del LaunchedEffect y se cancelaría.
    val scope = rememberCoroutineScope()
    LaunchedEffect(mensajeExterno) {
        if (mensajeExterno != 0) {
            val texto = context.getString(mensajeExterno)
            scope.launch { snackbar.showSnackbar(texto) }
            onMensajeExternoMostrado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    MenuMes(
                        onExportar = viewModel::exportar,
                        onImportar = { confirmarImportar = true },
                        onResumen = onResumen,
                        onAjustes = onAjustes
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNuevo(estado.mes) }) {
                Icon(Icons.Filled.Add, stringResource(R.string.cd_nuevo_movimiento))
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            CabeceraMes(
                mes = estado.mes,
                onAnterior = viewModel::mesAnterior,
                onSiguiente = viewModel::mesSiguiente
            )
            Totales(estado)
            HorizontalDivider()
            if (estado.movimientos.isEmpty()) {
                // RF-04
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopCenter) {
                    Text(
                        stringResource(R.string.sin_movimientos),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(estado.movimientos, key = { it.id }) { movimiento ->
                        FilaMovimiento(
                            movimiento,
                            estado.moneda,
                            onBorrar = { idABorrar = movimiento.id },
                            Modifier.combinedClickable(
                                onClick = { onEditar(movimiento.id) },
                                onLongClick = { idABorrar = movimiento.id }
                            )
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    // D-01 (RF-09)
    estado.movimientos.firstOrNull { it.id == idABorrar }?.let { movimiento ->
        DialogoBorrar(
            movimiento = movimiento,
            moneda = estado.moneda,
            onConfirmar = {
                viewModel.borrar(movimiento)
                idABorrar = null
            },
            onCancelar = { idABorrar = null }
        )
    }

    // D-02 (RF-13)
    if (confirmarImportar) {
        DialogoImportar(
            textoMes = textoMes(estado.mes),
            nombreArchivo = FicherosRepositorio.nombreArchivo(estado.mes),
            onConfirmar = {
                viewModel.importar()
                confirmarImportar = false
            },
            onCancelar = { confirmarImportar = false }
        )
    }
}

/** Menú ⋮ de la barra superior de P-01. */
@Composable
private fun MenuMes(
    onExportar: () -> Unit,
    onImportar: () -> Unit,
    onResumen: () -> Unit,
    onAjustes: () -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    IconButton(onClick = { abierto = true }) {
        Icon(Icons.Filled.MoreVert, stringResource(R.string.cd_menu))
    }
    DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
        // Cada opción cierra el menú antes de hacer su acción
        @Composable
        fun Opcion(@StringRes texto: Int, accion: () -> Unit) = DropdownMenuItem(
            text = { Text(stringResource(texto)) },
            onClick = {
                abierto = false
                accion()
            }
        )
        Opcion(R.string.menu_exportar, onExportar)
        Opcion(R.string.menu_importar, onImportar)
        Opcion(R.string.menu_resumen, onResumen)
        Opcion(R.string.menu_ajustes, onAjustes)
    }
}

/** Nombre del mes y año, por ejemplo «Diciembre 2026». */
@Composable
fun textoMes(mes: YearMonth): String {
    val meses = stringArrayResource(R.array.meses)
    return stringResource(R.string.mes_anio, meses[mes.monthValue - 1], mes.year)
}

/** Cabecera `<  Diciembre 2026  >` (RF-02). */
@Composable
private fun CabeceraMes(mes: YearMonth, onAnterior: () -> Unit, onSiguiente: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onAnterior) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.cd_mes_anterior))
        }
        Text(textoMes(mes), style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onSiguiente) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.cd_mes_siguiente))
        }
    }
}

/** Ingresos, gastos y «Te quedan» del mes (RF-01, RF-03). */
@Composable
private fun Totales(estado: MesUiState) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilaTotal(stringResource(R.string.ingresos), formatearImporte(estado.ingresos, estado.moneda))
            FilaTotal(stringResource(R.string.gastos), formatearImporte(estado.gastos, estado.moneda))
            FilaTotal(
                etiqueta = stringResource(R.string.te_quedan),
                valor = formatearImporte(estado.teQuedan, estado.moneda),
                color = colorSaldo(estado.teQuedan),
                destacado = true
            )
        }
    }
}

@Composable
private fun FilaTotal(
    etiqueta: String,
    valor: String,
    color: Color = Color.Unspecified,
    destacado: Boolean = false
) {
    val estilo = if (destacado) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = estilo)
        Text(
            valor,
            style = estilo,
            color = color,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/** Una fila de la lista: signo, concepto, categoría y fecha, importe y papelera (RF-09). */
@Composable
private fun FilaMovimiento(
    movimiento: Movimiento,
    moneda: Moneda,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val signo = stringResource(
        if (movimiento.tipo == TipoMovimiento.INGRESO) R.string.signo_ingreso else R.string.signo_gasto
    )
    // La fecha se guarda AAAA-MM-DD; en la lista se muestra DD/MM
    val diaMes = movimiento.fecha.substring(8, 10) + "/" + movimiento.fecha.substring(5, 7)
    Row(
        modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "$signo ${movimiento.concepto}",
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "$diaMes · ${stringResource(movimiento.categoria.texto)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(formatearImporte(movimiento.importe, moneda), style = MaterialTheme.typography.bodyLarge)
        IconButton(onClick = onBorrar) {
            Icon(Icons.Filled.Delete, stringResource(R.string.cd_borrar_movimiento, movimiento.concepto))
        }
    }
}
