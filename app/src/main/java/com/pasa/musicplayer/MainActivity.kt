package com.pasa.musicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pasa.musicplayer.ui.PasaMusicRoot
import com.pasa.musicplayer.ui.theme.PasaMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PasaMusicTheme {
                PasaMusicRoot()
            }
        }
    }
}
