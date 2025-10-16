package com.example.madlab3.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.example.madlab3.utils.WidgetUpdateHelper

/**
 * Widget provider for displaying habit completion percentage on the home screen
 */
class HabitProgressWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val widgetHelper = WidgetUpdateHelper(context)
        for (appWidgetId in appWidgetIds) {
            widgetHelper.updateWidget(appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget instance is created
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget instance is deleted
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        // Handle custom actions if needed
        if (intent.action == ACTION_WIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(intent.component)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_WIDGET_UPDATE = "com.example.madlab3.ACTION_WIDGET_UPDATE"
        
        /**
         * Update all active widgets
         */
        fun updateAllWidgets(context: Context) {
            val intent = Intent(context, HabitProgressWidget::class.java).apply {
                action = ACTION_WIDGET_UPDATE
            }
            context.sendBroadcast(intent)
        }
    }
}