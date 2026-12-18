package com.showstream.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.showstream.app.ui.navigation.AppNavHost
import com.showstream.app.ui.theme.ShowStreamTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowStreamTheme {
                AppNavHost()
            }
        }
    }
}
