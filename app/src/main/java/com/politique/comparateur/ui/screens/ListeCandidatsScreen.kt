package com.politique.comparateur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.politique.comparateur.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeCandidatsScreen(
    viewModel: AppViewModel,
    onOuvrirCandidat: (Long) -> Unit,
    onOuvrirComparaison: () -> Unit,
    onOuvrirBoussole: () -> Unit,
    onOuvrirReglages: () -> Unit = {},
    onOuvrirOdd: () -> Unit = {}
) {
    val candidats by viewModel.candidats.collectAsState()
    val message by viewModel.messages.collectAsState()
    var dialogueAjout by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { dialogueAjout = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter un candidat")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onOuvrirComparaison) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = null)
                    Spacer(Modifier.height(0.dp))
                    Text("  Comparer")
                }
                OutlinedButton(onClick = onOuvrirBoussole) {
                    Icon(Icons.Filled.Explore, contentDescription = null)
                    Text("  Boussole")
                }
                OutlinedButton(onClick = onOuvrirOdd) {
                    Icon(Icons.Filled.Public, contentDescription = null)
                    Text("  Cap ODD")
                }
                IconButton(onClick = { viewModel.synchroniserVotes() }) {
                    Icon(Icons.Filled.Sync, contentDescription = "Synchroniser votes parlementaires")
                }
                IconButton(onClick = onOuvrirReglages) {
                    Icon(Icons.Filled.Settings, contentDescription = "Réglages")
                }
            }

            message?.let { m ->
                Card(Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(m, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { viewModel.consommerMessage() }) {
                            Text("OK")
                        }
                    }
                }
            }

            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(candidats, key = { it.id }) { c ->
                    Card(
                        onClick = { onOuvrirCandidat(c.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(c.nom, style = MaterialTheme.typography.titleMedium)
                                Text(c.parti, style = MaterialTheme.typography.bodyMedium)
                                if (c.auPouvoir) {
                                    Text(
                                        "Parti au pouvoir — votes parlementaires suivis",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            TextButton(onClick = { viewModel.supprimerCandidat(c.id) }) {
                                Text("Suppr.")
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogueAjout) {
        var nom by remember { mutableStateOf("") }
        var parti by remember { mutableStateOf("") }
        var auPouvoir by remember { mutableStateOf(false) }
        var slugDepute by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { dialogueAjout = false },
            title = { Text("Nouveau candidat") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nom, onValueChange = { nom = it },
                        label = { Text("Nom") }, singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = parti, onValueChange = { parti = it },
                        label = { Text("Parti") }, singleLine = true
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = auPouvoir, onCheckedChange = { auPouvoir = it })
                        Text("Parti actuellement au pouvoir")
                    }
                    if (auPouvoir) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = slugDepute,
                            onValueChange = { slugDepute = it },
                            label = { Text("Slug nosdeputes.fr (optionnel)") },
                            singleLine = true,
                            supportingText = {
                                Text("Ex. yael-braun-pivet ; sinon déduit du nom")
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nom.isNotBlank()) {
                            viewModel.ajouterCandidat(
                                nom.trim(), parti.trim(), auPouvoir,
                                slugDepute.trim().ifBlank { null }
                            )
                        }
                        dialogueAjout = false
                    }
                ) { Text("Ajouter") }
            },
            dismissButton = {
                TextButton(onClick = { dialogueAjout = false }) { Text("Annuler") }
            }
        )
    }
}
