package com.example.sqlite_mynutriupn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sqlite_mynutriupn.ViewModel.PerfillViewModel
import com.example.sqlite_mynutriupn.presentation.PerfilScreen
import com.example.sqlite_mynutriupn.ui.theme.SQlite_MyNutriUPNTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SQlite_MyNutriUPNTheme {
                // Instanciamos nuestro ViewModel con Room integrado
                val viewModel: PerfillViewModel = viewModel()
                PerfilScreen(viewModel = viewModel)

            }
        }
    }
}

