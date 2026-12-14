package com.example

import android.app.Application
import com.example.telemetry.OpenInferenceTelemetryManager

class DashMetricApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            OpenInferenceTelemetryManager.initialize(this)
        }
    }
}
