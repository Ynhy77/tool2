package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.ui.AuthState
import com.example.ui.ScanViewModel
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup SQLite Room Database instance and abstract repository
        val database = AppDatabase.getInstance(applicationContext)
        val repository = ScanRepository(database.scanRecordDao)
        val viewModel = ScanViewModel(repository)

        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    val authState by viewModel.authState.collectAsState()

                    AnimatedContent(
                        targetState = authState,
                        transitionSpec = {
                            slideInHorizontally { width -> width } togetherWith slideOutHorizontally { width -> -width }
                        },
                        label = "auth_screen_switcher"
                    ) { currentAuth ->
                        when (currentAuth) {
                            is AuthState.Authorized -> {
                                ScannerScreen(
                                    userId = currentAuth.userId,
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            else -> {
                                LoginScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
