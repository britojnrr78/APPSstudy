package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LocalStudyCycleRepository
import com.example.ui.CicloEstudosApp
import com.example.ui.theme.CicloEstudosTheme
import com.example.viewmodel.StudyCycleViewModel
import com.example.viewmodel.StudyCycleViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )

    val repository = LocalStudyCycleRepository(applicationContext)

    setContent {
      CicloEstudosTheme {
        val studyCycleViewModel: StudyCycleViewModel =
          viewModel(factory = StudyCycleViewModelFactory(repository))
        CicloEstudosApp(viewModel = studyCycleViewModel)
      }
    }
  }
}
