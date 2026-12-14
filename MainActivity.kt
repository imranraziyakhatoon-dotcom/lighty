package com.imranalam.kharchabook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(applicationContext)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6A3DE8))) {
                var splash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    if (splash) {
                        delay(2500)
                        splash = false
                    }
                }
                Crossfade(targetState = splash, label = "screen") { show ->
                    if (show) SplashScreen() else HomeScreen(store)
                }
            }
        }
    }
}
