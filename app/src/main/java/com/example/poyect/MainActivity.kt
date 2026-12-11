package com.example.poyect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.poyect.ui.navegacion.CuantoMeQuedaNavHost
import com.example.poyect.ui.theme.PoyectTheme

/** Única Activity: contiene el grafo de navegación de Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoyectTheme {
                CuantoMeQuedaNavHost()
            }
        }
    }
}
