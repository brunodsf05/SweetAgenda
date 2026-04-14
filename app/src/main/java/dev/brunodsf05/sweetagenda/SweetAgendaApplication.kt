package dev.brunodsf05.sweetagenda

import android.app.Application
import dev.brunodsf05.sweetagenda.di.AppContainer

class SweetAgendaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(this)
    }
}