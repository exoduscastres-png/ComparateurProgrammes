package com.politique.comparateur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.politique.comparateur.ui.AppViewModel
import com.politique.comparateur.ui.nav.Navigation
import com.politique.comparateur.ui.theme.ComparateurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ComparateurTheme {
                val viewModel: AppViewModel = viewModel()
                LaunchedEffect(Unit) { viewModel.prechargerSiVide() }
                Navigation()
            }
        }
    }
}
