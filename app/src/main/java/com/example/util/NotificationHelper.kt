package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Channel for Order Updates (High Importance for real-time status changes)
            val orderChannel = NotificationChannel(
                CHANNEL_ORDER_UPDATES,
                "Order Status Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time updates regarding your food order status"
                enableVibration(true)
            }

            // Channel for Offers & General Alerts
            val alertChannel = NotificationChannel(
                CHANNEL_DELIVERY_ALERTS,
                "Delivery & Promo Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General notifications and promotional alerts"
            }

            notificationManager.createNotificationChannel(orderChannel)
            notificationManager.createNotificationChannel(alertChannel)
        }
    }

    fun showOrderUpdateNotification(
        title: String,
        message: String,
        orderId: String? = null,
        channelId: String = CHANNEL_ORDER_UPDATES
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            orderId?.let { putExtra("order_id", it) }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (orderId?.hashCode() ?: System.currentTimeMillis().toInt()),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        val notificationId = orderId?.hashCode() ?: System.currentTimeMillis().toInt()
        notificationManager.notify(notificationId, builder.build())
    }

    companion object {
        const val CHANNEL_ORDER_UPDATES = "order_updates_channel"
        const val CHANNEL_DELIVERY_ALERTS = "delivery_alerts_channel"
    }
}

