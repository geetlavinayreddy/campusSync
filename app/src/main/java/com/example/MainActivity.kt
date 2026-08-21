package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.CampusMainApp
import com.example.ui.theme.CampusSyncTheme
import com.example.ui.viewmodel.CampusViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CampusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CampusSyncTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CampusMainApp(viewModel = viewModel)
                }
            }
        }
    }
}
