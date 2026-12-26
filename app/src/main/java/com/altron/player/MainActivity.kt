package com.altron.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.altron.player.ui.theme.AltronColors
import com.altron.player.ui.theme.AltronTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AltronTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AltronColors.ScreenBackground
                ) {
                    val navController = rememberNavController()
                }
            }
        }
    }
}
