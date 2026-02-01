package com.smartmuseum.wallpaperapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import com.smartmuseum.wallpaperapp.MainActivity
import com.smartmuseum.wallpaperapp.R
import kotlin.math.roundToInt

class CurrentConditionsWidget : AppWidgetProvider() {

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
        val views = RemoteViews(context.packageName, R.layout.widget_current_conditions)
        val dataProvider = WidgetDataProvider(context)
        val weather = dataProvider.getWeatherData()
        val isCelsius = dataProvider.isCelsius()

        if (weather != null) {
            // Temperature
            weather.weather?.currentTemp?.let { currentTemp ->
                val temp = if (isCelsius) {
                    currentTemp.roundToInt()
                } else {
                    celsiusToFahrenheit(currentTemp).roundToInt()
                }
                views.setTextViewText(R.id.temperature, "$temp°")
            }

            // Weather icon (compound drawable on temperature text)
            weather.weather?.weatherCode?.let { weatherCode ->
                val iconRes = WeatherIconMapper.getIconForCode(
                    weather.weather.weatherCode,
                    weather.weather.isDay
                )
                views.setStartDrawable(R.id.temperature, iconRes)
            }
            // Condition text
            views.setTextViewText(R.id.condition, weather.weather?.condition)

            // Details: precipitation and wind
            val precipText =
                if (weather.weather?.precipitation != null) "${weather.weather.precipitation}mm" else ""
            val windText =
                if (weather.weather?.windSpeed != null) "${weather.weather.windSpeed.roundToInt()} km/h" else ""
            views.setTextViewText(R.id.details, "$precipText | $windText")

            views.setViewVisibility(R.id.condition, View.VISIBLE)
            views.setViewVisibility(R.id.details, View.VISIBLE)
        } else {
            views.setTextViewText(R.id.temperature, "--°")
            views.setStartDrawable(R.id.temperature, R.drawable.outline_partly_cloudy_day_24)
            views.setTextViewText(R.id.condition, context.getString(R.string.widget_loading))
            views.setViewVisibility(R.id.details, View.GONE)
        }

        // Set click action to open app
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        return views
    }

    private fun celsiusToFahrenheit(celsius: Double): Double {
        return celsius * 9 / 5 + 32
    }

    private fun RemoteViews.setStartDrawable(viewId: Int, @DrawableRes drawableRes: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setTextViewCompoundDrawablesRelative(viewId, drawableRes, 0, 0, 0)
        } else {
            setTextViewCompoundDrawables(viewId, drawableRes, 0, 0, 0)
        }
    }
}
