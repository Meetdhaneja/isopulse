package com.isopulse.app.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.isopulse.app.core.design.theme.IsopulseTheme
import com.isopulse.app.presentation.home.HomeScreen
import com.isopulse.app.presentation.settings.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IsopulseTheme {
                IsopulseApp()
            }
        }
    }
}

@Composable
fun IsopulseApp() {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }

    BackHandler(enabled = screen == Screen.Settings) {
        screen = Screen.Home
    }

    when (screen) {
        Screen.Home -> HomeScreen(onOpenSettings = { screen = Screen.Settings })
        Screen.Settings -> SettingsScreen(onBack = { screen = Screen.Home })
    }
}

private enum class Screen {
    Home,
    Settings
}
