package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.ui.RotliAppScreen
import com.example.ui.RotliViewModel
import com.example.ui.RotliViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup full screen immersive rendering
        enableEdgeToEdge()
        
        val viewModel = ViewModelProvider(
            this, 
            RotliViewModelFactory(application)
        )[RotliViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color(0xFFFCF9F8) // Cozy OffWhite default foundation
                ) {
                    RotliAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
