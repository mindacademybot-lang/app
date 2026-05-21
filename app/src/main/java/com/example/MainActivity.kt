package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.data.InventoryDatabase
import com.example.data.InventoryRepository
import com.example.ui.InventoryApp
import com.example.ui.MainViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = InventoryDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = InventoryRepository(database.dao())
        val viewModelFactory = MainViewModel.Factory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[MainViewModel::class.java]

        setContent {
            MyApplicationTheme {
                InventoryApp(viewModel = viewModel)
            }
        }
    }
}
