package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.FocusRepository
import com.example.ui.AppContent
import com.example.ui.FocusViewModel
import com.example.ui.FocusViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge design for correct notch and safe navigation spacing
        enableEdgeToEdge()

        // Initialize local Room database and dependency stack
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FocusRepository(database.focusDao())

        // Create ViewModel
        val viewModel = ViewModelProvider(
            this,
            FocusViewModelFactory(repository)
    )[FocusViewModel::class.java]

        setContent {
            AppContent(viewModel = viewModel)
        }
    }
}
