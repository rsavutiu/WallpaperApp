package com.smartmuseum.wallpaperapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.EditLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.smartmuseum.wallpaperapp.BuildConfig
import com.smartmuseum.wallpaperapp.R
import com.smartmuseum.wallpaperapp.ui.MainUiState
import com.smartmuseum.wallpaperapp.ui.components.SetupRow

@Composable
fun TvSettingsScreen(
    uiState: MainUiState,
    setCalendarEnabled: (Boolean) -> Unit,
    setDynamicWallpaperEnabled: (Boolean) -> Unit,
    updateRefreshPeriod: (Long) -> Unit,
    onToggleShowLocation: (Boolean) -> Unit,
    onToggleShowTemperature: (Boolean) -> Unit,
    onToggleShowForecast: (Boolean) -> Unit,
    onToggleShowSunTransitions: () -> Unit,
    onToggleTemperatureUnit: () -> Unit,
    onChooseManualLocation: () -> Unit,
    toggleUseLocation: () -> Unit,
    onSetLiveWallpaper: () -> Unit,
    onDismiss: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val refreshOptions = remember {
        mutableListOf<Long>().apply {
            if (BuildConfig.DEBUG) add(1L) // 1 minute for debug
            addAll(listOf(15L, 30L, 60L, 120L, 240L))
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black.copy(alpha = 0.9f)
    ) {
        BackHandler(onBack = onDismiss)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 56.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(16.dp))
                Text(
                    stringResource(R.string.settings),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            // --- Set Live Wallpaper Button ---
            Button(
                onClick = onSetLiveWallpaper,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    stringResource(R.string.set_live_wallpaper),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // --- Combined Settings ---

            SetupRow(
                icon = Icons.Default.EditLocation,
                label = stringResource(R.string.manual_location),
                secondaryLabel = stringResource(R.string.manual_location_desc_tv),
                onClick = onChooseManualLocation
            ) {
                Button(onClick = onChooseManualLocation) { Text(stringResource(R.string.set)) }
            }

            SetupRow(
                icon = Icons.Default.Place,
                label = stringResource(R.string.use_gps_location),
                secondaryLabel = stringResource(R.string.use_gps_location_desc),
                onClick = toggleUseLocation
            ) {
                Switch(checked = uiState.useLocation, onCheckedChange = { toggleUseLocation() })
            }

            SetupRow(
                icon = Icons.Default.Visibility,
                label = stringResource(R.string.show_location_name),
                secondaryLabel = stringResource(R.string.show_location_name_desc),
                onClick = { onToggleShowLocation(!uiState.showLocation) }
            ) {
                Switch(checked = uiState.showLocation, onCheckedChange = onToggleShowLocation)
            }

            SetupRow(
                icon = Icons.Default.DeviceThermostat,
                label = stringResource(R.string.show_temperature),
                secondaryLabel = stringResource(R.string.show_temperature_desc),
                onClick = { onToggleShowTemperature(!uiState.showTemperature) }
            ) {
                Switch(checked = uiState.showTemperature, onCheckedChange = onToggleShowTemperature)
            }

            SetupRow(
                icon = Icons.Default.Thermostat,
                label = stringResource(R.string.temperature_unit),
                secondaryLabel = stringResource(R.string.temp_unit_desc),
                onClick = onToggleTemperatureUnit
            ) {
                Button(
                    onClick = onToggleTemperatureUnit,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(stringResource(if (uiState.isCelsius) R.string.unit_f else R.string.unit_c))
                }
            }

            SetupRow(
                icon = Icons.AutoMirrored.Filled.ListAlt,
                label = stringResource(R.string.show_forecast),
                secondaryLabel = stringResource(R.string.show_forecast_desc),
                onClick = { onToggleShowForecast(!uiState.showForecast) }
            ) {
                Switch(checked = uiState.showForecast, onCheckedChange = onToggleShowForecast)
            }

            SetupRow(
                icon = Icons.Default.CalendarMonth,
                label = stringResource(R.string.enable_calendar),
                secondaryLabel = stringResource(R.string.calendar_sync_desc),
                onClick = { setCalendarEnabled(!uiState.isCalendarEnabled) }
            ) {
                Switch(checked = uiState.isCalendarEnabled, onCheckedChange = setCalendarEnabled)
            }

            SetupRow(
                icon = Icons.Default.AutoAwesome,
                label = stringResource(R.string.dynamic_wallpaper),
                secondaryLabel = stringResource(R.string.dynamic_wallpaper_desc),
                onClick = { setDynamicWallpaperEnabled(!uiState.isDynamicWallpaperEnabled) }
            ) {
                Switch(
                    checked = uiState.isDynamicWallpaperEnabled,
                    onCheckedChange = setDynamicWallpaperEnabled
                )
            }

            SetupRow(
                icon = Icons.Default.Brightness4,
                label = stringResource(R.string.precise_sun_transitions),
                secondaryLabel = stringResource(R.string.precise_sun_transitions_desc_tv),
                onClick = { onToggleShowSunTransitions() }
            ) {
                Switch(
                    checked = uiState.showSunTransitions,
                    onCheckedChange = { onToggleShowSunTransitions() })
            }

            SetupRow(
                icon = Icons.Default.Refresh,
                label = stringResource(R.string.refresh_period),
                secondaryLabel = stringResource(R.string.refresh_period_desc),
                onClick = { expanded = true }
            ) {
                Box {
                    Button(onClick = { expanded = true }) {
                        val currentPeriod = uiState.refreshPeriodInMinutes
                        Text(if (currentPeriod >= 60) "${currentPeriod / 60}h" else "${currentPeriod}m")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        refreshOptions.forEach { minutes ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when {
                                            minutes == 1L -> stringResource(R.string.one_minute)
                                            minutes >= 60L -> stringResource(
                                                R.string.hours,
                                                minutes / 60
                                            )

                                            else -> stringResource(R.string.minutes, minutes)
                                        }
                                    )
                                },
                                onClick = {
                                    updateRefreshPeriod(minutes)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
