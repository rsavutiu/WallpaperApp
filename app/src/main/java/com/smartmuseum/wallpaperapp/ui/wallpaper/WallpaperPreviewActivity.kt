package com.smartmuseum.wallpaperapp.ui.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * A minimal activity that handles the live wallpaper settings intent.
 * When launched from a wallpaper picker (like Projectivy), this activity
 * attempts to set the Atmos live wallpaper directly and then finishes.
 */
@AndroidEntryPoint
class WallpaperPreviewActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val wallpaperManager = WallpaperManager.getInstance(this)
            val component = ComponentName(this, AtmosLiveWallpaperService::class.java)

            // Check if already set
            val currentWallpaper = wallpaperManager.wallpaperInfo
            if (currentWallpaper?.component == component) {
                Toast.makeText(this, "Atmos is already your live wallpaper", Toast.LENGTH_SHORT)
                    .show()
            } else {
                // Try to open the system's live wallpaper preview
                val intent =
                    android.content.Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                        putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
                    }

                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        this,
                        "Atmos live wallpaper is ready. Apply it from your launcher settings.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }

        // Close this activity immediately
        finish()
    }
}
