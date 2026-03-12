package com.smartmuseum.wallpaperapp.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.smartmuseum.wallpaperapp.R
import com.smartmuseum.wallpaperapp.domain.model.HourlyForecast
import kotlinx.collections.immutable.toPersistentList
import kotlin.math.roundToInt

class ForecastWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return ForecastRemoteViewsFactory(this.applicationContext)
    }
}

class ForecastRemoteViewsFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private val dataProvider = WidgetDataProvider(context)
    private var hourlyForecasts = listOf<HourlyForecast>()
    private var isCelsius: Boolean = true

    override fun onCreate() {
        // Connect to data source and fetch initial data
        loadData()
    }

    override fun onDataSetChanged() {
        // This is called by the system to refresh the data
        loadData()
    }

    private fun loadData() {
        // In a real app, you would fetch this from a repository or database
        // For now, we use the same synchronous data provider
        val weatherData = dataProvider.getWeatherData()
        hourlyForecasts = weatherData?.weather?.hourlyForecast?.toPersistentList() ?: emptyList()
        isCelsius = dataProvider.isCelsius()
    }

    override fun onDestroy() {
        hourlyForecasts = emptyList()
    }

    override fun getCount(): Int {
        return hourlyForecasts.size
    }

    override fun getViewAt(position: Int): RemoteViews {
        if (position >= hourlyForecasts.size) {
            return RemoteViews(context.packageName, R.layout.forecast_item)
        }

        val forecast = hourlyForecasts[position]
        val views = RemoteViews(context.packageName, R.layout.forecast_item)

        val timeDisplay = forecast.time.takeLast(5)
        views.setTextViewText(R.id.time, timeDisplay)

        val iconRes = WeatherIconMapper.getIconForCode(forecast.weatherCode, isDay = true)
        views.setImageViewResource(R.id.icon, iconRes)

        val temp = if (isCelsius) {
            forecast.temp.roundToInt()
        } else {
            (forecast.temp * 9 / 5 + 32).roundToInt()
        }
        views.setTextViewText(R.id.temp, "$temp°")

        // Set a fill-in intent for the item if needed, for example to open a detail view
        val fillInIntent = Intent()
        // fillInIntent.putExtra("item_id", forecast.id) // Pass data to the click handler
        views.setOnClickFillInIntent(R.id.forecast_list, fillInIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews {
        // You can return a custom loading view here
        return RemoteViews(context.packageName, R.layout.forecast_item)
    }

    override fun getViewTypeCount(): Int {
        return 1 // We only have one type of list item
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun hasStableIds(): Boolean {
        return true
    }
}
