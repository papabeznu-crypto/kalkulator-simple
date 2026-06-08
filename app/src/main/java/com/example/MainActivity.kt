package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CalculatorDatabase
import com.example.data.CalculatorRepository
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.CalculatorViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Retrieve database and repository
    val database = CalculatorDatabase.getDatabase(this)
    val repository = CalculatorRepository(database.calculationDao())

    setContent {
      MyApplicationTheme {
        val viewModel: CalculatorViewModel = viewModel(
          factory = CalculatorViewModelFactory(repository)
        )
        CalculatorScreen(viewModel = viewModel)
      }
    }
  }
}
