package com.verdia.app

import android.app.Application
import com.verdia.app.notifications.NotificationHelper
import dagger.hilt.android.HiltAndroidApp

/** Punto de entrada de Hilt: genera el contenedor de dependencias de la aplicación. */
@HiltAndroidApp
class VerdiaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
