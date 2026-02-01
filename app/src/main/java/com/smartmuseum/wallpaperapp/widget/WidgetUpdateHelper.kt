package com.smartmuseum.wallpaperapp.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WidgetUpdateHelper {

    fun updateAllWidgets(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)

        // Update Current Conditions widgets
        updateWidgetType(context, appWidgetManager, CurrentConditionsWidget::class.java)

        // Update Forecast widgets
        updateWidgetType(context, appWidgetManager, ForecastWidget::class.java)
    }

    private fun <T : android.appwidget.AppWidgetProvider> updateWidgetType(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetClass: Class<T>
    ) {
        val widgetIds = appWidgetManager.getAppWidgetIds(
            ComponentName(context, widgetClass)
        )
        if (widgetIds.isNotEmpty()) {
            val intent = Intent(context, widgetClass).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            }
            context.sendBroadcast(intent)
        }
    }
}
