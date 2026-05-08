package com.bukuwarung.app.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.ui.navigation.AppNavigation
import com.bukuwarung.app.ui.navigation.Screen
import com.bukuwarung.app.ui.theme.BukuWarungTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep screen on while app is running
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()

        val app = application as BukuWarungApp

        setContent {
            BukuWarungTheme {
                val navController = rememberNavController()
                var startDestination by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    startDestination = if (app.storeRepository.isSetupComplete()) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Setup.route
                    }
                }

                startDestination?.let