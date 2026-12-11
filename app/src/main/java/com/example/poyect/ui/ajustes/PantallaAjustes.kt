package com.example.poyect.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poyect.R
import com.example.poyect.data.Moneda
import com.example.poyect.ui.AppViewModelProvider

/** P-03 Ajustes: sueldo habitual y moneda. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAjustes(
    onVolver: () -> Unit,
    viewModel: AjustesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado = viewModel.uiState
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it.texto(context)) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_ajustes)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_volver))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // RF-10: sueldo habitual
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = estado.sueldo,
                    onValueChange = viewModel::cambiarSueldo,
                    label = { Text(stringResource(R.string.campo_sueldo)) },
                    isError = estado.errorSueldo != null,
                    supportingText = estado.errorSueldo?.let { { Text(stringResource(it)) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = viewModel::guardarSueldo,
                    enabled = estado.puedeGuardar,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(stringResource(R.string.guardar))
                }
            }

            // RF-11: moneda
            SelectorMoneda(estado.moneda, viewModel::cambiarMoneda)
        }
    }
}

/** Desplegable € / $. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorMoneda(moneda: Moneda, onCambio: (Moneda) -> Unit) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
        OutlinedTextField(
            value = stringResource(textoMoneda(moneda)),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.campo_moneda)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Moneda.entries.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(stringResource(textoMoneda(opcion))) },
                    onClick = {
                        onCambio(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}

private fun textoMoneda(moneda: Moneda): Int = when (moneda) {
    Moneda.EUR -> R.string.moneda_eur
    Moneda.USD -> R.string.moneda_usd
}
