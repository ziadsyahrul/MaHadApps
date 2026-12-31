package com.ziadsyahrul.mahadapps.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Mengatur warna ikon status bar (jam, baterai) sesuai latar di bagian atas layar. */
@Composable
fun StatusBarIcons(light: Boolean) {
    val window = LocalActivity.current?.window ?: return
    LifecycleResumeEffect(window, light) {
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !light
        onPauseOrDispose { }
    }
}
