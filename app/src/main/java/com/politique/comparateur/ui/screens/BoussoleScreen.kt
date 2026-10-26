package com.politique.comparateur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.politique.comparateur.ui.AppViewModel

data class QuestionBoussole(
    val id: String,
    val enonce: String,
    val themes: List<String>
)

val questionsBoussole = listOf(
    QuestionBoussole(
        "impots",
        "Faut-il baisser les impôts pour financer l'économie ?",
        listOf("économie", "impôt")
    ),
    QuestionBoussole(
        "retraites",
        "Faut-il repousser l'âge légal de départ à la retraite ?",
        listOf("retraites")
    ),
    QuestionBoussole(
        "energie",
        "Faut-il relancer le nucléaire pour le climat ?",
        listOf("énergie", "nucléaire")
    ),
    QuestionBoussole(
        "immigration",
        "Faut-il durcir les conditions d'immigration ?",
        listOf("immigration")
    ),
    QuestionBoussole(
        "securite",
        "Faut-il renforcer les moyens policiers et judiciaires ?",
        listOf("police", "justice")
    ),
    QuestionBoussole(
        "institutions",
        "Faut-il instaurer une proportionnelle à l'Assemblée ?",
        listOf("proportionnelle", "institutions")
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoussoleScreen(
    viewModel: AppViewModel,
    onRetour: () -> Unit
) {
    val candidats by viewModel.candidats.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Boussole électorale") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Positionne-toi sur chaque question (0 = tout à fait contre, 100 = tout à fait pour). " +
                    "L'estimation de la position d'un candidat est dérivée des mots-clés de ses propositions.",
                style = MaterialTheme.typography.bodyMedium
            )

            questionsBoussole.forEach { q ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(q.enonce, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))

                        val reponse = remember(q.id) { mutableFloatStateOf(50f) }
                        var sliderValue by reponse
                        Slider(
                            value = sliderValue,
                            onValueChange = { newValue ->
                                sliderValue = newValue
                                candidats.forEach { c ->
                                    viewModel.repondreBoussole(c.id, q.id, newValue.toInt())
                                }
                            },
                            valueRange = 0f..100f
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Contre", style = MaterialTheme.typography.labelSmall)
                            Text("Pour", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Correspondance estimée", style = MaterialTheme.typography.titleMedium)

            candidats.forEach { c ->
                val props by viewModel.propositions(c.id).collectAsState()
                val score = scoreCorrespondance(props, questionsBoussole)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(c.nom, style = MaterialTheme.typography.titleSmall)
                        LinearProgressIndicator(
                            progress = { score / 100f },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )
                        Text(
                            "${score}% de correspondance",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Estimation heuristique : score de présence des mots-clés des questions
 * dans les propositions du candidat. Version prototype, à remplacer par
 * une annotation manuelle des positions par question.
 */
private fun scoreCorrespondance(
    propositions: List<com.politique.comparateur.data.model.Proposition>,
    questions: List<QuestionBoussole>
): Int {
    if (propositions.isEmpty()) return 0
    val textes = propositions.joinToString(" ") { it.detail }.lowercase()
    val hits = questions.sumOf { q ->
        q.themes.count { textes.contains(it) }
    }
    val max = questions.sumOf { it.themes.size }
    return ((hits.toFloat() / max) * 100).toInt().coerceIn(0, 100)
}
