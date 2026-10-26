package com.politique.comparateur.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.politique.comparateur.data.model.Theme
import com.politique.comparateur.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparaisonScreen(
    viewModel: AppViewModel,
    onRetour: () -> Unit
) {
    val candidats by viewModel.candidats.collectAsState()
    val propositionsParCandidat = candidats.map {
        it.id to viewModel.propositions(it.id).collectAsState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comparaison par thème") },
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
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Theme.entries.forEach { theme ->
                Text(
                    theme.label,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    propositionsParCandidat.forEach { (id, state) ->
                        val props = state.value.filter { it.theme == theme }
                        Card(Modifier.width(260.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                val c = candidats.first { it.id == id }
                                Text(
                                    c.nom,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (props.isEmpty()) {
                                    Text(
                                        "Aucune proposition sur ce thème",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                } else {
                                    props.forEach { p ->
                                        Text(
                                            "• ${p.titre}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
