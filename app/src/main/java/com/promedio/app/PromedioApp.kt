package com.promedio.app

import android.app.Application
import com.promedio.app.widget.ActualizadorWidgets
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject

@HiltAndroidApp
class PromedioApp : Application() {
    @Inject lateinit var widgets: ActualizadorWidgets

    override fun onCreate() {
        super.onCreate()
        widgets.iniciar(CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }
}
