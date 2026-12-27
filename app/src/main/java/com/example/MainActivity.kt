package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AhmaDatabase
import com.example.data.local.AhmaThemeMode
import com.example.data.local.AppPreferences
import com.example.data.local.ThemePreferences
import com.example.data.repository.AhmaRepository
import com.example.ui.AhmaApp
import com.example.ui.AhmaViewModel
import com.example.ui.theme.AhmaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AhmaDatabase.getInstance(applicationContext)
        val repository = AhmaRepository(database.ahmaDao())
        val themePreferences = ThemePreferences(applicationContext)
        val appPreferences = AppPreferences(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var themeModeOverride by remember {
                mutableStateOf(themePreferences.readThemeMode())
            }
            val activeThemeMode = themeModeOverride
                ?: if (systemDark) AhmaThemeMode.DARK else AhmaThemeMode.LIGHT
            val isDark = activeThemeMode == AhmaThemeMode.DARK

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
                onDispose {}
            }

            AhmaTheme(themeMode = activeThemeMode) {
                val ahmaViewModel: AhmaViewModel = viewModel(
                    factory = AhmaViewModel.Factory(repository, appPreferences),
                )
                AhmaApp(
                    viewModel = ahmaViewModel,
                    themeMode = activeThemeMode,
                    onSelectTheme = { mode ->
                        themeModeOverride = mode
                        themePreferences.saveThemeMode(mode)
                    },
                )
            }
        }
    }
}
