package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.IzwiRepository
import com.example.data.MainViewModel
import com.example.data.MainViewModelFactory
import com.example.ui.screens.IzwiApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize the Room Database, Repository, and ViewModel
    val database = AppDatabase.getDatabase(applicationContext)
    val repository = IzwiRepository(database)
    val viewModelFactory = MainViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, viewModelFactory)[MainViewModel::class.java]

    setContent {
      MyApplicationTheme {
        IzwiApp(viewModel = viewModel)
      }
    }
  }
}
