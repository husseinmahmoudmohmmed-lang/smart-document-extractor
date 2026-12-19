package com.example.sde

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.sde.ui.navigation.AppNavHost
import com.example.sde.ui.theme.SmartDocumentExtractorTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartDocumentExtractorTheme {
                AppNavHost()
            }
        }
    }
}
