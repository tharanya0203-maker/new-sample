package com.foodprep.readiness.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.foodprep.readiness.MainActivity
import com.foodprep.readiness.R
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.usecase.ExpiryAlertUseCase

class ExpiryNotificationHelper(private val context: Context) {

    fun ensureChannel() {
        val channel = NotificationChannel(
            context.getString(R.string.notification_channel_id),
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun sendRotationSummary(items: List<FoodItem>, warningDays: Int): Boolean {
        if (!hasNotificationPermission()) return false
        ensureChannel()

        val group = ExpiryAlertUseCase()(items, warningDays)
        val title: String
        val body: String

        if (group.totalUrgentCount == 0) {
            title = "All emergency rations are fresh"
            body = "No items expire within the next $warningDays days."
        } else {
            title = "${group.totalUrgentCount} food item(s) need rotation"
            val parts = buildList {
                if (group.expired.isNotEmpty()) add("${group.expired.size} expired")
                if (group.critical.isNotEmpty()) add("${group.critical.size} within 7 days")
                if (group.rotateSoon.isNotEmpty()) add("${group.rotateSoon.size} within $warningDays days")
            }
            val nextUp = group.priorityQueue.firstOrNull()?.name
            body = buildString {
                append(parts.joinToString(" • "))
                if (nextUp != null) append(". Next up: $nextUp.")
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            context.getString(R.string.notification_channel_id)
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 4201
    }
}
