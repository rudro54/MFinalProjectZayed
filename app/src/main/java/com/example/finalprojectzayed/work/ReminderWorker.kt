package com.example.finalprojectzayed.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.finalprojectzayed.MainActivity
import com.example.finalprojectzayed.R

class ReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    companion object {
        private const val CHANNEL_ID = "tm_reminder_channel"
        private const val CHANNEL_NAME = "TM Reminders"
        private const val NOTIFICATION_ID = 1001
    }

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        Log.i("ReminderWorker", "Time for your TM session")

        // Ensure channel exists (no-op on < O)
        createNotificationChannel()

        // Create an intent that opens MainActivity when the user taps the notification
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Time for your TM session")
            .setContentText("Take a few minutes to practice your TM meditation.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // On Android 13+ we must hold POST_NOTIFICATIONS at runtime; check before posting.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                postNotification(notification)
            } else {
                Log.i("ReminderWorker", "POST_NOTIFICATIONS permission not granted; skipping notification")
            }
        } else {
            postNotification(notification)
        }

        // If the WorkRequest included reschedule data, schedule the next occurrence for the same clock time.
        try {
            val resHour = inputData.getInt("reschedule_hour", -1)
            val resMinute = inputData.getInt("reschedule_minute", -1)
            val resUnique = inputData.getString("reschedule_unique")

            if (resHour >= 0 && resMinute >= 0 && !resUnique.isNullOrBlank()) {
                // schedule the next occurrence (ReminderScheduler handles day rollover)
                try {
                    ReminderScheduler.scheduleReminderAt(applicationContext, resHour, resMinute, resUnique)
                    Log.i("ReminderWorker", "Rescheduled next reminder '$resUnique' for $resHour:$resMinute")
                } catch (t: Throwable) {
                    Log.e("ReminderWorker", "Failed to reschedule reminder", t)
                }
            }
        } catch (t: Throwable) {
            Log.w("ReminderWorker", "No reschedule info or failed to read inputData", t)
        }

        return Result.success()
    }

    @SuppressLint("MissingPermission")
    private fun postNotification(notification: android.app.Notification) {
        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to practice TM"
            }
            val notificationManager: NotificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
