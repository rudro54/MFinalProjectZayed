package com.example.finalprojectzayed.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.finalprojectzayed.work.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * ViewModel to be used by a Settings screen to schedule/cancel daily reminders.
 *
 * Call [onTimeSelected] with the user-chosen hour/minute to schedule a daily reminder
 * under the unique name "meditationReminder". Call [cancelReminder] to cancel it.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val UNIQUE_NAME = "meditationReminder"

    /**
     * Schedule a daily reminder at the provided clock time (hour 0-23, minute 0-59).
     * Uses ReminderScheduler which enqueues a one-time WorkRequest that reschedules itself.
     */
    fun onTimeSelected(hour: Int, minute: Int) {
        ReminderScheduler.scheduleReminderAt(appContext, hour, minute, UNIQUE_NAME)
    }

    /**
     * Cancel the scheduled daily reminder (if any).
     */
    fun cancelReminder() {
        ReminderScheduler.cancelReminder(appContext, UNIQUE_NAME)
    }
}

