package com.example.finalprojectzayed.work

import android.content.Context
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val TAG = "ReminderScheduler"

    private fun computeNextTriggerMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        if (cal.timeInMillis <= System.currentTimeMillis()) {
            // time already passed today — schedule for next day
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    /**
     * Schedule a one-time ReminderWorker at the next occurrence of hour:minute.
     * uniqueName - a unique work name (e.g. "reminder_morning") so it can be replaced or cancelled.
     * The worker will receive the hour/minute/uniqueName in its InputData so it can re-schedule itself for the next day.
     */
    fun scheduleReminderAt(context: Context, hour: Int, minute: Int, uniqueName: String) {
        try {
            val triggerAt = computeNextTriggerMillis(hour, minute)
            val now = System.currentTimeMillis()
            var delay = triggerAt - now
            if (delay < 0) delay = 0

            // Pass the scheduled clock time and unique name to the worker so it can reschedule itself
            val data = Data.Builder()
                .putInt("reschedule_hour", hour)
                .putInt("reschedule_minute", minute)
                .putString("reschedule_unique", uniqueName)
                .build()

            val req = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInputData(data)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, req)

            Log.i(TAG, "Scheduled reminder '$uniqueName' at ${hour.toString().padStart(2,'0')}:${minute.toString().padStart(2,'0')} (in ${delay}ms)")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to schedule reminder $uniqueName", t)
        }
    }

    fun cancelReminder(context: Context, uniqueName: String) {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(uniqueName)
            Log.i(TAG, "Cancelled reminder '$uniqueName'")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to cancel reminder $uniqueName", t)
        }
    }
}
