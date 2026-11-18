package com.example.practicafinalandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.practicafinalandroid.ui.login.PantallaAcceso
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaCookingHookah {
                PantallaAcceso()
            }
        }
    }
}
