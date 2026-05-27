package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.PortfolioRepository
import com.example.ui.PortfolioApp
import com.example.ui.PortfolioViewModel
import com.example.ui.PortfolioViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup edge-to-edge screens
        enableEdgeToEdge()

        // Setup local persistence layer using Room
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = PortfolioRepository(
            contactMessageDao = database.contactMessageDao(),
            portfolioProjectDao = database.portfolioProjectDao()
        )

        // Setup ViewModel backed by simple repository pattern
        val viewModelFactory = PortfolioViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[PortfolioViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PortfolioApp(viewModel = viewModel)
                }
            }
        }
    }
}
