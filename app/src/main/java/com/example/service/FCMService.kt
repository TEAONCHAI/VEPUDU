package com.example.service

import android.util.Log
import com.example.util.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FCMService : FirebaseMessagingService() {
    
    private val notificationHelper by lazy { NotificationHelper(applicationContext) }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        Log.d(TAG, "From: ${remoteMessage.from}")

        // Handle notification and data payloads smoothly without duplication
        val notificationTitle = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Order Update"
        val notificationMessage = remoteMessage.notification?.body ?: remoteMessage.data["message"] ?: remoteMessage.data["status"]?.let { "Your order status is now: $it" } ?: "Your order status has changed."
        val orderId = remoteMessage.data["orderId"] ?: remoteMessage.data["order_id"]
        val channelId = remoteMessage.data["channelId"] ?: NotificationHelper.CHANNEL_ORDER_UPDATES

        notificationHelper.showOrderUpdateNotification(
            title = notificationTitle,
            message = notificationMessage,
            orderId = orderId,
            channelId = channelId
        )
    }
    
    private fun handleNow(data: Map<String, String>) {
        val title = data["title"] ?: "Order Update"
        val message = data["message"] ?: "Your order status has changed."
        val orderId = data["orderId"]
        
        notificationHelper.showOrderUpdateNotification(title, message, orderId)
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        sendRegistrationToServer(token)
    }

    private fun sendRegistrationToServer(token: String?) {
        // Implement this method to send token to your app server.
        Log.d(TAG, "sendRegistrationTokenToServer($token)")
    }

    companion object {
        private const val TAG = "FCMService"
    }
}
