package com.moveup.app

import android.app.Application
import com.moveup.app.data.AppDatabase
import com.moveup.app.data.SettingsRepository
import com.moveup.app.data.TrainingRepository

/** Conteneur de dépendances minimal. */
class MoveUpApp : Application() {
    lateinit var settings: SettingsRepository; private set
    lateinit var training: TrainingRepository; private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        training = TrainingRepository(AppDatabase.create(this).trainingDao())
    }
}
