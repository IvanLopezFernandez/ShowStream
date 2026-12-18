package com.showstream.app.ui.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Cambia el color de los iconos de la barra de estado (hora, batería...) mientras
 * la pantalla está visible. En pantallas con la parte de arriba oscura (splash y lista)
 * pedimos iconos claros para que se vean bien. Al salir de la pantalla se deja como estaba.
 */
@Composable
fun StatusBarIcons(lightIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(lightIcons) {
        val window = (view.context as? Activity)?.window
        if (window == null) {
            onDispose { }
        } else {
            val controller = WindowCompat.getInsetsController(window, view)
            val previous = controller.isAppearanceLightStatusBars
            // isAppearanceLightStatusBars = true significa iconos OSCUROS
            controller.isAppearanceLightStatusBars = !lightIcons
            onDispose { controller.isAppearanceLightStatusBars = previous }
        }
    }
}
