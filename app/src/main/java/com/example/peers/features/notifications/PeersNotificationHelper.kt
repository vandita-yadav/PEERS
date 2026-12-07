package com.example.peers.features.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.peers.MainActivity
import com.example.peers.R

/**
 * Manages categorized Android notification channels and alerts so every PEERS alert
 * appears cleanly in the status bar/shade and opens Notifications directly on tap.
 */
object PeersNotificationHelper {

    const val GROUP_ID = "peers_group_alerts"
    private const val GROUP_NAME = "PEERS Campus Alerts"

    const val CHANNEL_EVENTS = "peers_events"
    const val CHANNEL_HOUSING = "peers_housing"
    const val CHANNEL_FORUM = "peers_forum"
    const val CHANNEL_MARKETPLACE = "peers_marketplace"
    const val CHANNEL_ANNOUNCEMENTS = "peers_announcements"

    const val EXTRA_OPEN_NOTIFICATIONS = "open_notifications"

    private data class ChannelSpec(
        val id: String,
        val name: String,
        val description: String,
        val importance: Int,
        val vibrate: Boolean = true,
    )

    private val channelSpecs = listOf(
        ChannelSpec(
            id = CHANNEL_EVENTS,
            name = "Campus Events & Reminders",
            description = "New university events, club fests, and RSVP reminders",
            importance = NotificationManager.IMPORTANCE_HIGH,
        ),
        ChannelSpec(
            id = CHANNEL_HOUSING,
            name = "Housing & Roommates",
            description = "Roommate requests, matches, and PG availability responses",
            importance = NotificationManager.IMPORTANCE_HIGH,
        ),
        ChannelSpec(
            id = CHANNEL_FORUM,
            name = "Discussions & Direct Replies",
            description = "Replies, quote-mentions, and upvotes in campus discussions",
            importance = NotificationManager.IMPORTANCE_HIGH,
        ),
        ChannelSpec(
            id = CHANNEL_MARKETPLACE,
            name = "Rentals, Exchange & Lost/Found",
            description = "Buyer interest alerts for bikes, exchange items, and lost/found posts",
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            vibrate = false,
        ),
        ChannelSpec(
            id = CHANNEL_ANNOUNCEMENTS,
            name = "Campus Announcements",
            description = "Important student notices and PEERS community broadcasts",
            importance = NotificationManager.IMPORTANCE_HIGH,
        ),
    )

    fun ensureChannel(context: Context) = ensureChannels(context)

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P || manager.notificationChannelGroups.none { it.id == GROUP_ID }) {
            manager.createNotificationChannelGroup(NotificationChannelGroup(GROUP_ID, GROUP_NAME))
        }

        channelSpecs.forEach { spec ->
            val existing = manager.getNotificationChannel(spec.id)
            if (existing == null) {
                val channel = NotificationChannel(spec.id, spec.name, spec.importance).apply {
                    description = spec.description
                    group = GROUP_ID
                    enableVibration(spec.vibrate)
                    setShowBadge(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun resolveChannel(prefKey: String): Pair<String, Int> = when (prefKey) {
        "notif_room" -> CHANNEL_HOUSING to NotificationCompat.PRIORITY_HIGH
        "notif_forum" -> CHANNEL_FORUM to NotificationCompat.PRIORITY_HIGH
        "notif_marketplace" -> CHANNEL_MARKETPLACE to NotificationCompat.PRIORITY_DEFAULT
        "notif_announcements" -> CHANNEL_ANNOUNCEMENTS to NotificationCompat.PRIORITY_HIGH
        else -> CHANNEL_EVENTS to NotificationCompat.PRIORITY_HIGH
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun hasCameraPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    fun showSystemNotification(
        context: Context,
        id: Int,
        title: String,
        body: String,
        prefKey: String = "notif_events",
    ) {
        val prefs = context.getSharedPreferences("peers_settings", Context.MODE_PRIVATE)
        val masterEnabled = prefs.getBoolean("notif_master", true)
        val toggleKey = when (prefKey) {
            "notif_room" -> "notif_room"
            "notif_forum" -> "notif_forum"
            "notif_marketplace" -> "notif_marketplace"
            else -> "notif_events"
        }
        val categoryEnabled = prefs.getBoolean(toggleKey, true)
        if (!masterEnabled || !categoryEnabled) return
        if (!hasNotificationPermission(context)) return

        ensureChannels(context)
        val (channelId, priority) = resolveChannel(prefKey)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_NOTIFICATIONS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val largeBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
        }.getOrNull()

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_peers_notif)
            .setLargeIcon(largeBitmap)
            .setColor(0xFF6366F1.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(priority)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        runCatching {
            NotificationManagerCompat.from(context).notify(id, builder.build())
        }
    }
}
