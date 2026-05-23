package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.GoutDatabase
import com.example.data.repository.GeminiRepository
import com.example.data.repository.GoutRepository
import com.example.ui.components.GoutDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GoutViewModel
import com.example.ui.viewmodel.GoutViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize Room Local Database
        val database = GoutDatabase.getDatabase(applicationContext)
        
        // 2. Initialize Repositories
        val goutRepository = GoutRepository(database.goutDao)
        val geminiRepository = GeminiRepository()
        
        // 3. Setup Custom ViewModel Factory
        val factory = GoutViewModelFactory(goutRepository, geminiRepository)
        val viewModel = ViewModelProvider(this, factory)[GoutViewModel::class.java]

        // 4. Enable Full Screen Edge-to-Edge System Bars
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                GoutDashboard(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
