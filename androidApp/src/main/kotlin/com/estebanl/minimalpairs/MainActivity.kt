package com.estebanl.minimalpairs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arkivanov.decompose.defaultComponentContext
import com.minimalpairs.app.MinimalPairsApp

/** Play Store host for the shared Minimal Pairs UI in :composeApp. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Created here, not inside composition, so it follows this Activity's lifecycle
        // and survives configuration changes through the saved state registry.
        val componentContext = defaultComponentContext()
        setContent {
            MinimalPairsApp(componentContext)
        }
    }
}
