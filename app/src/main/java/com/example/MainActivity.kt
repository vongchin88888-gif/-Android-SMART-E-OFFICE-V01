package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.SmartOfficeAppShell
import com.example.viewmodel.SmartOfficeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val smartOfficeViewModel: SmartOfficeViewModel = viewModel()
            SmartOfficeAppShell(vm = smartOfficeViewModel)
        }
    }
}
