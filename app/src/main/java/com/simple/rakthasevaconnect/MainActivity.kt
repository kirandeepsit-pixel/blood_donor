package com.simple.rakthasevaconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.simple.rakthasevaconnect.ui.screens.LoginScreen
import com.simple.rakthasevaconnect.ui.screens.RegisterScreen
import com.simple.rakthasevaconnect.ui.screens.HomeScreen
import com.simple.rakthasevaconnect.ui.screens.EmergencyRequestScreen
import com.simple.rakthasevaconnect.ui.theme.RakthaSevaConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RakthaSevaConnectTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") { HomeScreen(navController) }
                    composable("request") { EmergencyRequestScreen(navController) }
                    composable("login") { LoginScreen(navController) }
                    composable("register") { RegisterScreen(navController) }
                }
            }
        }
    }
}