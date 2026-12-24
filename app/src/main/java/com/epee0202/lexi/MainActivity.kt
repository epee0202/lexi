package com.epee0202.lexi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.epee0202.lexi.ui.LexiApp
import com.epee0202.lexi.ui.theme.LexiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as LexiApplication).container
        setContent {
            LexiTheme {
                LexiApp(container = appContainer)
            }
        }
    }
}
