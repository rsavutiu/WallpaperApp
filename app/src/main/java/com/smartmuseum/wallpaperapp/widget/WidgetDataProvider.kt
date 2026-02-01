package com.smartmuseum.wallpaperapp.widget

import android.content.Context
import com.google.gson.Gson
import com.smartmuseum.wallpaperapp.domain.model.AtmosImage

class WidgetDataProvider(private val context: Context) {

    // NOTE: This is a synchronous, simplified data provider for widget demonstration.
    // In a production app, you would use a more robust solution involving a
    // repository, dependency injection, and asynchronous data loading.

    fun getWeatherData(): AtmosImage? {
        val sharedPrefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("atmos_image", null)
        return if (json != null) {
            Gson().fromJson(json, AtmosImage::class.java)
        } else {
            null
        }
    }

    fun isCelsius(): Boolean {
        val sharedPrefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("is_celsius", true)
    }
}
