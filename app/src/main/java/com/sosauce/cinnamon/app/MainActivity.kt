package com.sosauce.cinnamon.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.sosauce.cinnamon.app.navigation.Nav
import com.sosauce.cinnamon.core.ui.CinnamonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        setContent {
            CinnamonTheme {
                Nav(intent = intent)
            }
        }
    }
}
