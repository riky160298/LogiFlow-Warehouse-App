package com.logiflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.logiflow.ui.navigation.LogiFlowNavHost
import com.logiflow.ui.theme.LogiFlowTheme
import com.logiflow.ui.theme.Navy900

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge — konten di belakang status bar & nav bar
        enableEdgeToEdge()

        setContent {
            LogiFlowTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color    = Navy900,
                ) {
                    LogiFlowNavHost()
                }
            }
        }
    }
}
