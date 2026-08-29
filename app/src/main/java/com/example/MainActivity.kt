package com.example

import android.os.Bundle
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.CampusMainApp
import com.example.ui.axen.IdeateMainApp
import com.example.ui.theme.CampusSyncTheme
import com.example.ui.viewmodel.CampusViewModel

enum class AppEcosystem {
    FOUNDER_NETWORK,
    ACADEMIC_TOOLS
}

class MainActivity : ComponentActivity() {
    private val viewModel: CampusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initFirebaseSafely()
        enableEdgeToEdge()
        setContent {
            var currentEcosystem by remember { mutableStateOf(AppEcosystem.FOUNDER_NETWORK) }
            
            CampusSyncTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Crossfade(targetState = currentEcosystem, label = "EcosystemSwitch") { ecosystem ->
                        when (ecosystem) {
                            AppEcosystem.FOUNDER_NETWORK -> {
                                IdeateMainApp(
                                    onSwitchEcosystem = { currentEcosystem = AppEcosystem.ACADEMIC_TOOLS }
                                )
                            }
                            AppEcosystem.ACADEMIC_TOOLS -> {
                                CampusMainApp(
                                    viewModel = viewModel,
                                    onSwitchEcosystem = { currentEcosystem = AppEcosystem.FOUNDER_NETWORK }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun initFirebaseSafely() {
        try {
            val apps = FirebaseApp.getApps(this)
            if (apps.isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Throwable) {
            Log.e("MainActivity", "Firebase initialization failed, proceeding without it: ${e.message}")
        }
    }
}
