package com.isep.walletsaver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.isep.walletsaver.ui.screens.SplashScreen
import com.isep.walletsaver.ui.theme.WalletSaverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WalletSaverTheme {
                SplashScreen()
            }
        }
    }
}
