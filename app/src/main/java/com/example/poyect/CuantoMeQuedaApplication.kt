package com.example.poyect

import android.app.Application
import com.example.poyect.data.AppContainer

/** Application de la app: crea el contenedor de dependencias al arrancar. */
class CuantoMeQuedaApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
