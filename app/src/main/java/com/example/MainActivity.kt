package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PlaygroundAppShell
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PlaygroundViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PlaygroundViewModel = viewModel()
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()
            MyApplicationTheme(appTheme = prefs.themeId) {
                PlaygroundAppShell(viewModel = viewModel)
            }
        }
    }
}
