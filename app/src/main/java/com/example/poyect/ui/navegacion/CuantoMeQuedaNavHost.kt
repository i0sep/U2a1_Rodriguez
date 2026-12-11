package com.example.poyect.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.poyect.ui.mes.PantallaMes

/** Rutas y argumentos de navegación de la app. */
object Rutas {
    const val ARG_ANIO = "anio"
    const val ARG_MES = "mes"

    /** P-01. Año y mes opcionales: si faltan (-1) se muestra el mes actual. */
    const val MES = "mes?$ARG_ANIO={$ARG_ANIO}&$ARG_MES={$ARG_MES}"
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
        ) {
            PantallaMes()
        }
    }
}
