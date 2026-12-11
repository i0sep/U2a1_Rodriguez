package com.example.poyect.ui.resumen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.poyect.R

/**
 * P-04 Resumen anual (RF-14, [A MANO]).
 *
 * TODO RF-14: por hacer a mano.
 *  - ResumenViewModel + ResumenUiState (añadir su initializer en AppViewModelProvider).
 *  - Los totales se calculan en el ViewModel a partir del Flow de Room: los movimientos del año
 *    salen de MovimientoDao.movimientosEntre("AAAA-01-01", "AAAA-12-31") (añadir la función en
 *    MovimientosRepositorio) y se agrupan por mes. Sumar con sumarImportes() (util/Formato.kt),
 *    que suma en céntimos para no arrastrar errores de redondeo.
 *  - Cabecera `<  2026  >` para cambiar de año (descripciones cd_anio_anterior / cd_anio_siguiente).
 *  - Una fila por mes con ingresos, gastos y balance, fila «Total del año» y
 *    «Superávit» / «Déficit» / «Equilibrio» con colorSaldo() (ui/theme/Theme.kt).
 *  - Los textos ya están en strings.xml (titulo_resumen, balance, total_anio, superavit, deficit, equilibrio)
 *    y los nombres de los meses en el array R.array.meses.
 *
 * RF-15 ya está conectado en la navegación: al tocar la fila de un mes basta con llamar a
 * `onMesClick(anio, mes)` (mes de 1 a 12) y se abre P-01 en ese mes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaResumen(
    onVolver: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onMesClick: (anio: Int, mes: Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_resumen)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_volver))
                    }
                }
            )
        }
    ) { padding ->
        // TODO RF-14: contenido del resumen anual
        Box(Modifier.padding(padding).fillMaxSize())
    }
}
