package com.ecofacts.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Main Application class for Eco-Facts app.
 * @author Irtiza Aziz
 */
@HiltAndroidApp
class EcoFactsApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        com.google.firebase.FirebaseApp.initializeApp(this)
        // Initialize any app-wide configurations here
    }
}
