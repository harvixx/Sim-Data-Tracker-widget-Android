package com.custom.datawidget.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DataWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = DataWidget()

    private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Deduplicated scheduling handled inside schedule()
        DataWidgetSyncWorker.schedule(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        // Instant update on screen unlock for "live" feel
        if (intent.action == Intent.ACTION_USER_PRESENT) {
            val pendingResult = goAsync()
            receiverScope.launch {
                try {
                    glanceAppWidget.updateAll(context)
                } finally {
                    // Critical: Guarantee finish() is called to prevent ANRs/resource leaks
                    pendingResult.finish()
                }
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        // Ensure sync worker is active whenever the widget is updated/placed
        DataWidgetSyncWorker.schedule(context)
    }
}
