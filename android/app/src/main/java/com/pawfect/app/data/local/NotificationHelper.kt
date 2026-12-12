package com.pawfect.app.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pawfect.app.R
import com.pawfect.app.data.model.NotificationDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Posts local system notifications for newly arrived unread adopter updates
 * (for example, shelter adoption approvals), deduplicated by notification ID.
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun notifyUnreadAdopterUpdates(notifications: List<NotificationDto>) {
        val unread = notifications.filter {
            !it.read && it.title.contains("Approved", ignoreCase = true)
        }
        if (unread.isEmpty()) return

        ensureChannel()
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return

        val alreadyPosted = prefs.getStringSet(KEY_POSTED_IDS, emptySet()).orEmpty().toMutableSet()
        var changed = false
        val manager = NotificationManagerCompat.from(context)

        for (notif in unread) {
            if (notif.id in alreadyPosted) continue
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(notif.title)
                .setContentText(notif.message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(notif.message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

            runCatching {
                manager.notify(notif.id.hashCode(), builder.build())
                alreadyPosted.add(notif.id)
                changed = true
            }
        }

        if (changed) {
            prefs.edit().putStringSet(KEY_POSTED_IDS, alreadyPosted).apply()
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Adoption Updates",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications when shelters review or approve your adoption applications."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private companion object {
        const val PREFS_NAME = "pawfect_notifs"
        const val KEY_POSTED_IDS = "posted_ids"
        const val CHANNEL_ID = "pawfect_adoption_updates"
    }
}
