package com.yigitokero.evtakip.notifications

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
import com.yigitokero.evtakip.MainActivity
import com.yigitokero.evtakip.R
import com.yigitokero.evtakip.domain.NotificationInfo
import com.yigitokero.evtakip.domain.NotificationPlanner
import com.yigitokero.evtakip.domain.NotificationChannelType

object NotificationHelper {

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        NotificationChannelType.entries.forEach { type ->
            val channel = NotificationChannel(
                type.channelId,
                type.channelName,
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "EvTakip yerel hatırlatmaları"
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun post(context: Context, info: NotificationInfo) {
        if (!canPostNotifications(context)) return
        createChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NotificationPlanner.notificationId(info.key),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, info.channel.channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(info.title)
            .setContentText(info.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(info.message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching {
            NotificationManagerCompat.from(context)
                .notify(NotificationPlanner.notificationId(info.key), notification)
        }
    }
}
