package com.codtrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.codtrack.app.ui.navigation.AppNavGraph
import com.codtrack.app.ui.navigation.Screen
import com.codtrack.app.ui.theme.CodeTrackTheme
import kotlinx.coroutines.flow.firstOrNull

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appModule = (application as CodeTrackApp).appModule

        setContent {
            CodeTrackTheme {
                var startDestination by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    val token = appModule.tokenManager.tokenFlow.firstOrNull()
                    startDestination = if (!token.isNullOrBlank()) {
                        Screen.Main.route
                    } else {
                        Screen.Login.route
                    }
                }

                if (startDestination == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    AppNavGraph(
                        appModule = appModule,
                        startDestination = startDestination!!
                    )
                }
            }
        }
    }
}
