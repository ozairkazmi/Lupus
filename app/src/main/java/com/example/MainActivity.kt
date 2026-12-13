package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.model.ThemeMode
import com.example.ui.showcase.OrbitShowcaseApp
import com.example.ui.theme.OrbitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrbitTheme(themeMode = ThemeMode.LIGHT) {
                OrbitShowcaseApp()
            }
        }
    }
}
