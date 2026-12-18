package com.showstream.app

import android.app.Application
import com.showstream.app.di.AppContainer

/**
 * Clase Application: se crea una sola vez al arrancar la app.
 * Aquí creamos el AppContainer, que guarda las dependencias compartidas
 * (base de datos, APIs, repositorios). Es inyección de dependencias "manual".
 */
class ShowStreamApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
