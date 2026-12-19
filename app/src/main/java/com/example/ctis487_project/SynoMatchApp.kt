package com.example.ctis487_project

import android.app.Application
import com.example.ctis487_project.worker.NotificationHelper
import com.example.ctis487_project.worker.WordSyncScheduler

class SynoMatchApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        WordSyncScheduler.scheduleDaily(this)
    }
}
