package com.example

import android.app.Application
import com.example.di.AppContainer
import dagger.hilt.android.HiltAndroidApp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

@HiltAndroidApp
class FoodDeliveryApp : Application() {
    lateinit var container: AppContainer
    
    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
            com.google.firebase.messaging.FirebaseMessaging.getInstance().isAutoInitEnabled = false
        } catch (e: Exception) {
            // ignore
        }
        container = AppContainer(this)
        com.example.util.NotificationHelper(this).createNotificationChannels()
    }
}
