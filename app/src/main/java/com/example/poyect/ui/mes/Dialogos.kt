package com.example.poyect.ui.mes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.poyect.R
import com.example.poyect.data.Moneda
import com.example.poyect.data.Movimiento
import com.example.poyect.util.formatearImporte

/** D-01: confirmación antes de borrar un movimiento. */
@Composable
fun DialogoBorrar(
    movimiento: Movimiento,
    moneda: Moneda,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        text = {
            Text(
                stringResource(
                    R.string.dialogo_borrar,
                    movimiento.concepto,
                    formatearImporte(movimiento.importe, moneda)
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text(stringResource(R.string.borrar)) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text(stringResource(R.string.cancelar)) }
        }
    )
}

/** D-02: confirmación antes de importar el CSV del mes (sustituye los movimientos). */
@Composable
fun DialogoImportar(
    textoMes: String,
    nombreArchivo: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        text = { Text(stringResource(R.string.dialogo_importar, textoMes, nombreArchivo)) },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text(stringResource(R.string.importar)) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text(stringResource(R.string.cancelar)) }
        }
    )
}
