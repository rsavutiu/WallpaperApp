package com.smartmuseum.wallpaperapp.widget

import android.content.Context
import com.google.gson.Gson
import com.smartmuseum.wallpaperapp.di.GsonEntryPoint
import com.smartmuseum.wallpaperapp.domain.model.AtmosImage
import dagger.hilt.android.EntryPointAccessors

class WidgetDataProvider(private val context: Context) {

    // NOTE: This is a synchronous, simplified data provider for widget demonstration.
    // In a production app, you would use a more robust solution involving a
    // repository, dependency injection, and asynchronous data loading.

    private val gson: Gson by lazy {
        val hiltEntryPoint =
            EntryPointAccessors.fromApplication(context, GsonEntryPoint::class.java)
        hiltEntryPoint.getGson()
    }

    fun getWeatherData(): AtmosImage? {
        val sharedPrefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val json = sharedPrefs.getString("atmos_image", null)
        return if (json != null) {
            try {
                gson.fromJson(json, AtmosImage::class.java)
            } catch (e: Exception) {
                // Handle potential deserialization errors
                null
            }
        } else {
            null
        }
    }

    fun isCelsius(): Boolean {
        val sharedPrefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("is_celsius", true)
    }
}
