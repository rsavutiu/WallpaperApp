package com.smartmuseum.wallpaperapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.smartmuseum.wallpaperapp.MainActivity
import com.smartmuseum.wallpaperapp.R
import kotlin.math.roundToInt

class ForecastWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            val views = buildRemoteViews(context)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
    }

    private fun buildRemoteViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_forecast)
        val dataProvider = WidgetDataProvider(context)
        val weather = dataProvider.getWeatherData()

        // Clear any old forecast items before adding new ones
        views.removeAllViews(R.id.forecast_list)

        if (weather != null && weather.weather?.hourlyForecast?.isNotEmpty() == true) {
            val isCelsius = dataProvider.isCelsius()

            // Loop through all available forecasts, not just the first 6
            weather.weather.hourlyForecast.forEach { forecast ->
                // Create a new RemoteViews for each forecast item using the item layout
                val forecastItemViews = RemoteViews(context.packageName, R.layout.forecast_item)

                // Extract just the hour (e.g., "14:00" from "2024-01-15T14:00")
                val timeDisplay = forecast.time.takeLast(5)
                forecastItemViews.setTextViewText(R.id.time, timeDisplay)

                // Set weather icon
                val iconRes = WeatherIconMapper.getIconForCode(
                    forecast.weatherCode,
                    isDay = true
                ) // Assume day
                forecastItemViews.setImageViewResource(R.id.icon, iconRes)

                // Set temperature
                val temp = if (isCelsius) {
                    forecast.temp.roundToInt()
                } else {
                    celsiusToFahrenheit(forecast.temp).roundToInt()
                }
                forecastItemViews.setTextViewText(R.id.temp, "$temp°")

                // Add the populated item view to the main container
                views.addView(R.id.forecast_list, forecastItemViews)
            }
        }

        // Set click action to open app
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1, // Different request code from current conditions widget
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // The container is now the HorizontalScrollView's child LinearLayout
        views.setOnClickPendingIntent(R.id.forecast_list, pendingIntent)

        return views
    }

    private fun celsiusToFahrenheit(celsius: Double): Double {
        return celsius * 9 / 5 + 32
    }
}
