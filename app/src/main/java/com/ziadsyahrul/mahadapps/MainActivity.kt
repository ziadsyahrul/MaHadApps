package com.ziadsyahrul.mahadapps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.ziadsyahrul.mahadapps.ui.MahadNavHost
import com.ziadsyahrul.mahadapps.ui.theme.MahadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MahadApplication
        if (savedInstanceState == null) app.syncContent()

        setContent {
            MahadTheme { MahadNavHost(app.repository) }
        }
    }
}
