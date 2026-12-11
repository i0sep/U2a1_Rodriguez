package com.example.poyect.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.poyect.R
import com.example.poyect.ui.ajustes.PantallaAjustes
import com.example.poyect.ui.mes.PantallaMes
import com.example.poyect.ui.movimiento.PantallaMovimiento
import com.example.poyect.ui.resumen.PantallaResumen
import java.time.YearMonth

/** Rutas y argumentos de navegación de la app. */
object Rutas {
    const val ARG_ANIO = "anio"
    const val ARG_MES = "mes"

    /** P-01. Año y mes opcionales: si faltan (-1) se muestra el mes actual. */
    const val MES = "mes?$ARG_ANIO={$ARG_ANIO}&$ARG_MES={$ARG_MES}"

    const val ARG_ID = "id"

    /** P-02. Id -1 = nuevo; año y mes = mes que se estaba viendo (para RF-07). */
    const val MOVIMIENTO = "movimiento?$ARG_ID={$ARG_ID}&$ARG_ANIO={$ARG_ANIO}&$ARG_MES={$ARG_MES}"

    fun nuevoMovimiento(mes: YearMonth) = "movimiento?$ARG_ANIO=${mes.year}&$ARG_MES=${mes.monthValue}"
    fun editarMovimiento(id: Long) = "movimiento?$ARG_ID=$id"

    /** P-01 abierta en un mes concreto (RF-15). */
    fun mes(anio: Int, mes: Int) = "mes?$ARG_ANIO=$anio&$ARG_MES=$mes"

    /** P-03. */
    const val AJUSTES = "ajustes"

    /** P-04. */
    const val RESUMEN = "resumen"

    /** Clave para pasar a P-01 el mensaje que debe mostrar al volver (M-01). */
    const val MENSAJE = "mensaje"
}

/** Grafo de navegación entre P-01 … P-04. */
@Composable
fun CuantoMeQuedaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Rutas.MES, modifier = modifier) {

        // P-01 Mes
        composable(
            route = Rutas.MES,
            arguments = listOf(
                navArgument(Rutas.ARG_ANIO) { type = NavType.IntType; defaultValue = -1 },
                navArgument(Rutas.ARG_MES) { type = NavType.IntType; defaultValue = -1 }
            )
        ) { entrada ->
            // Mensaje que deja P-02 al guardar (0 = ninguno)
            val mensaje by entrada.savedStateHandle.getStateFlow(Rutas.MENSAJE, 0).collectAsState()
            PantallaMes(
                onNuevo = { mes -> navController.navegarDesde(entrada, Rutas.nuevoMovimiento(mes)) },
                onEditar = { id -> navController.navegarDesde(entrada, Rutas.editarMovimiento(id)) },
                mensajeExterno = mensaje,
                onMensajeExternoMostrado = { entrada.savedStateHandle[Rutas.MENSAJE] = 0 },
                onAjustes = { navController.navegarDesde(entrada, Rutas.AJUSTES) },
                onResumen = { navController.navegarDesde(entrada, Rutas.RESUMEN) }
            )
        }

        // P-02 Movimiento
        composable(
            route = Rutas.MOVIMIENTO,
            arguments = listOf(
                navArgument(Rutas.ARG_ID) { type = NavType.LongType; defaultValue = -1L },
                navArgument(Rutas.ARG_ANIO) { type = NavType.IntType; defaultValue = -1 },
                navArgument(Rutas.ARG_MES) { type = NavType.IntType; defaultValue = -1 }
            )
        ) {
            PantallaMovimiento(
                // dropUnlessResumed: ignora una segunda pulsación mientras ya se está saliendo
                onVolver = dropUnlessResumed { navController.popBackStack() },
                onGuardado = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(Rutas.MENSAJE, R.string.m01_guardado)
                    navController.popBackStack()
                }
            )
        }

        // P-03 Ajustes
        composable(Rutas.AJUSTES) {
            PantallaAjustes(onVolver = dropUnlessResumed { navController.popBackStack() })
        }

        // P-04 Resumen anual
        composable(Rutas.RESUMEN) { entrada ->
            PantallaResumen(
                onVolver = dropUnlessResumed { navController.popBackStack() },
                // RF-15: abre P-01 en el mes tocado, sustituyendo a la P-01 que había
                // (así Atrás desde ese mes sale de la app y no vuelve a otro P-01)
                onMesClick = { anio, mes ->
                    if (entrada.lifecycle.currentState == Lifecycle.State.RESUMED) {
                        navController.navigate(Rutas.mes(anio, mes)) {
                            popUpTo(Rutas.MES) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

/**
 * Navega solo si la pantalla de origen sigue activa: evita abrir dos veces
 * la misma pantalla si se pulsa dos veces seguidas.
 */
private fun NavHostController.navegarDesde(origen: NavBackStackEntry, ruta: String) {
    if (origen.lifecycle.currentState == Lifecycle.State.RESUMED) navigate(ruta)
}
