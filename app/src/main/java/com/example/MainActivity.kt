package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SmartKisanApp
import com.example.ui.viewmodel.SmartKisanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SmartKisanViewModel = viewModel(
                factory = SmartKisanViewModel.provideFactory(applicationContext)
            )
            SmartKisanApp(viewModel = viewModel)
        }
    }
}
