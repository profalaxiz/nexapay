package com.nexapay.app

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

object TransactionNotifications {

    private const val CHANNEL_ID = "transactions"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Wallet transactions",
            NotificationManager.IMPORTANCE_DEFAULT
        )

        channel.description = "Notifications for wallet activity"

        val manager = context.getSystemService(
            NotificationManager::class.java
        ) ?: return

        manager.createNotificationChannel(channel)
    }

    fun show(context: Context, tx: Tx) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val manager = context.getSystemService(
            NotificationManager::class.java
        ) ?: return

        if (!manager.areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val amount = if (tx.amount > 0) {
            "+${money(tx.amount)}"
        } else {
            money(tx.amount)
        }

        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_nexapay)
            .setContentTitle("NexaPay - Transaction completed")
            .setContentText("${tx.title}: $amount")
            .setContentIntent(pendingIntent)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .build()

        manager.notify(tx.id, 1, notification)
    }
}
