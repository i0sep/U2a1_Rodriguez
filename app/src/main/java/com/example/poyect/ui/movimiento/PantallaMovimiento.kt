package com.example.poyect.ui.movimiento

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poyect.R
import com.example.poyect.data.Categoria
import com.example.poyect.data.TipoMovimiento
import com.example.poyect.ui.AppViewModelProvider

/** P-02 Movimiento: alta o edición de un movimiento. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMovimiento(
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: MovimientoViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado = viewModel.uiState

    // Al guardar se vuelve a P-01 (que muestra M-01)
    LaunchedEffect(Unit) {
        viewModel.guardado.collect { onGuardado() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (estado.esNuevo) R.string.titulo_nuevo_movimiento
                            else R.string.titulo_editar_movimiento
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_volver))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val conceptoNomina = stringResource(R.string.concepto_nomina)
            SelectorTipo(estado.tipo) { viewModel.cambiarTipo(it, conceptoNomina) }

            SelectorCategoria(estado.categoria, estado.categorias, viewModel::cambiarCategoria)

            CampoTexto(
                valor = estado.concepto,
                onCambio = viewModel::cambiarConcepto,
                etiqueta = R.string.campo_concepto,
                error = estado.errorConcepto
            )
            CampoTexto(
                valor = estado.importe,
                onCambio = viewModel::cambiarImporte,
                etiqueta = R.string.campo_importe,
                error = estado.errorImporte,
                teclado = KeyboardType.Decimal
            )
            CampoTexto(
                valor = estado.fecha,
                onCambio = viewModel::cambiarFecha,
                etiqueta = R.string.campo_fecha,
                error = estado.errorFecha
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onVolver, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.cancelar))
                }
                Button(
                    onClick = viewModel::guardar,
                    enabled = estado.puedeGuardar,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.guardar))
                }
            }
        }
    }
}

/** Selector Ingreso / Gasto. */
@Composable
private fun SelectorTipo(tipo: TipoMovimiento, onCambio: (TipoMovimiento) -> Unit) {
    val opciones = TipoMovimiento.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        opciones.forEachIndexed { i, opcion ->
            SegmentedButton(
                selected = opcion == tipo,
                onClick = { onCambio(opcion) },
                shape = SegmentedButtonDefaults.itemShape(i, opciones.size)
            ) {
                Text(stringResource(opcion.texto))
            }
        }
    }
}

/** Desplegable con las categorías del tipo elegido. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorCategoria(
    categoria: Categoria,
    categorias: List<Categoria>,
    onCambio: (Categoria) -> Unit
) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
        OutlinedTextField(
            value = stringResource(categoria.texto),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.campo_categoria)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            categorias.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(stringResource(opcion.texto)) },
                    onClick = {
                        onCambio(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}

/** Campo de texto con el mensaje de error debajo (apartado 7). */
@Composable
private fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    @StringRes etiqueta: Int,
    @StringRes error: Int?,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(stringResource(etiqueta)) },
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it)) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}
