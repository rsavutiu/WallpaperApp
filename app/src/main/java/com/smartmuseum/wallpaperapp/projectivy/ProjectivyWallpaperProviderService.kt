package com.smartmuseum.wallpaperapp.projectivy

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.google.gson.Gson
import com.smartmuseum.wallpaperapp.AtmosApplication
import com.smartmuseum.wallpaperapp.domain.model.AtmosImage
import tv.projectivy.plugin.wallpaperprovider.api.Event
import tv.projectivy.plugin.wallpaperprovider.api.IWallpaperProviderService
import tv.projectivy.plugin.wallpaperprovider.api.Wallpaper
import tv.projectivy.plugin.wallpaperprovider.api.WallpaperDisplayMode
import tv.projectivy.plugin.wallpaperprovider.api.WallpaperType
import java.io.File

/**
 * Projectivy wallpaper provider service.
 * Provides Atmos weather wallpapers to Projectivy launcher.
 */
class ProjectivyWallpaperProviderService : Service() {

    companion object {
        private const val TAG = "ProjectivyWallpaper"
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d(TAG, "Service bound by Projectivy")
        return binder
    }

    private val binder = object : IWallpaperProviderService.Stub() {

        override fun getWallpapers(event: Event?): MutableList<Wallpaper> {
            Log.d(TAG, "getWallpapers called with event: $event")

            val wallpapers = mutableListOf<Wallpaper>()

            try {
                val rawFile = File(filesDir, AtmosApplication.RAW_IMAGE_FILE)
                val metadataFile = File(filesDir, AtmosApplication.METADATA_FILE)

                if (rawFile.exists()) {
                    // Load metadata for title/author info
                    val atmosImage: AtmosImage? = if (metadataFile.exists()) {
                        try {
                            val json = metadataFile.readText()
                            Gson().fromJson(json, AtmosImage::class.java)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error reading metadata", e)
                            null
                        }
                    } else null

                    val wallpaper = Wallpaper(
                        uri = rawFile.absolutePath,
                        type = WallpaperType.IMAGE,
                        displayMode = WallpaperDisplayMode.CROP,
                        title = atmosImage?.title ?: atmosImage?.locationName ?: "Atmos Weather",
                        source = "Atmos",
                        author = atmosImage?.attribution,
                        actionUri = null
                    )

                    wallpapers.add(wallpaper)
                    Log.d(TAG, "Returning wallpaper: ${rawFile.absolutePath}")
                } else {
                    Log.w(TAG, "No wallpaper file found at ${rawFile.absolutePath}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error getting wallpapers", e)
            }

            return wallpapers
        }

        override fun getPreferences(): String {
            // Return empty JSON object - no preferences to export
            return "{}"
        }

        override fun setPreferences(params: String?) {
            // No preferences to import
            Log.d(TAG, "setPreferences called with: $params")
        }
    }
}
