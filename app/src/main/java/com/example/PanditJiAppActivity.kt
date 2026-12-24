package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.panditapp.PanditJiStandaloneApp
import com.example.ui.theme.TheSpiritualShopTheme
import com.example.viewmodel.AppViewModel

/**
 * Dedicated second launcher Activity for the companion app:
 * "The Spiritual Shop, Pandit Ji"
 * Reuses the official brand logo & connects live to the exact same Firebase backend
 * shared by Devotee Users ("The Spiritual Shop") and the Backend Admin Panel.
 */
class PanditJiAppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            TheSpiritualShopTheme {
                val appViewModel: AppViewModel = viewModel()
                PanditJiStandaloneApp(viewModel = appViewModel)
            }
        }
    }
}
