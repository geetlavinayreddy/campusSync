package com.example.workers

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    fun scheduleReminder(context: Context, title: String, message: String, delayMinutes: Long) {
        val data = Data.Builder()
            .putString("title", title)
            .putString("message", message)
            .build()
            
        val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .setInputData(data)
            .build()
            
        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
