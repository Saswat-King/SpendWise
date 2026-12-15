package com.kingstudio.spendwise

import android.app.Application
import android.util.Log
import com.google.android.material.color.DynamicColors
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SpendWiseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)

        if (FirebaseApp.getApps(this).isNotEmpty()) {
            AppCheckInstaller.install()
        }
    }
}