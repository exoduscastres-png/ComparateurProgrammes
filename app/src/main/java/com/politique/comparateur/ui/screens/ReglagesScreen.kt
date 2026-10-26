package com.politique.comparateur.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.politique.comparateur.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReglagesScreen(
    viewModel: AppViewModel,
    onRetour: () -> Unit
) {
    val message by viewModel.messages.collectAsState()
    var cle by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Réglages") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "Analyse LLM des votes",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Pour comparer chaque scrutin aux promesses du programme au scrutin " +
                    "près, l'application interroge l'API Mistral. Crée une clé gratuite " +
                    "sur console.mistral.ai et colle-la ici. Elle reste stockée " +
                    "localement sur ton appareil et n'est envoyée qu'à l'API Mistral.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = cle,
                onValueChange = { cle = it },
                label = { Text("Clé API Mistral") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            TextButton(onClick = { viewModel.enregistrerCleApi(cle) }) {
                Text("Enregistrer")
            }
            TextButton(onClick = {
                cle = ""
                viewModel.enregistrerCleApi("")
            }) {
                Text("Supprimer la clé")
            }

            message?.let { m ->
                Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(
                        m,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
