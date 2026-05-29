package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity

class DailyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "univer_daily_reminders"

        try {
            // Create notification channel if Android O or above
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "Rappels Quotidiens Univer",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notification quotidienne pour vous rappeler d'atteindre vos objectifs"
                }
                notificationManager.createNotificationChannel(channel)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // List of encouraging messages in French
        val messages = listOf(
            "Prêt à atteindre vos étoiles aujourd'hui ? Enregistrez vos progrès !",
            "Chaque petit pas compte. Qu'avez-vous accompli aujourd'hui ?",
            "Restez concentré sur vos objectifs. Un univers de possibilités s'offre à vous !",
            "Avez-vous fait un pas de plus vers vos rêves ? C'est le moment de le noter !",
            "La discipline est le pont entre vos buts et vos accomplissements."
        )
        val selectedMessage = messages.random()

        // Intent to open MainActivity when clicked
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(com.example.R.drawable.ic_launcher_foreground) // Safer local app icon drawable
            .setContentTitle("🌌 Univer - Votre objectif vous attend !")
            .setContentText(selectedMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(selectedMessage))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(4001, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
