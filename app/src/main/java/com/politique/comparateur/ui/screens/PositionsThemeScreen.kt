package com.politique.comparateur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.politique.comparateur.data.model.PositionVote
import com.politique.comparateur.data.model.VerdictAlignement
import com.politique.comparateur.ui.AppViewModel

/**
 * Positions réelles par thème : pour chaque thème, le vote réel du
 * parlementaire (agrégat des scrutins) est mis en regard des promesses
 * du programme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PositionsThemeScreen(
    candidatId: Long,
    viewModel: AppViewModel,
    onRetour: () -> Unit,
    onOuvrirReglages: () -> Unit = {}
) {
    val candidats by viewModel.candidats.collectAsState()
    val candidat = candidats.firstOrNull { it.id == candidatId }
    val analyse by viewModel.analyseParTheme(candidatId).collectAsState()
    val alignements by viewModel.alignements(candidatId).collectAsState()
    val votes by viewModel.votes(candidatId).collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Positions réelles — ${candidat?.nom ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.analyserAlignements(candidatId)
                    }) {
                        Text("Analyser")
                    }
                    IconButton(onClick = onOuvrirReglages) {
                        Icon(Icons.Filled.Settings, contentDescription = "Réglages")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val themesAvecDonnees = analyse.filter { it.nbVotes > 0 || it.nbPropositions > 0 }
            val themesActifs = if (themesAvecDonnees.isEmpty()) analyse else themesAvecDonnees

            items(themesActifs) { t ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            t.theme.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (t.nbVotes == 0 && t.nbPropositions == 0) {
                            Text(
                                "Aucune donnée pour ce thème",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            return@Column
                        }

                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssistChip(onClick = {}, label = { Text("${t.pour} pour") })
                            AssistChip(onClick = {}, label = { Text("${t.contre} contre") })
                            AssistChip(onClick = {}, label = { Text("${t.abstention} abst.") })
                        }

                        if (t.nbVotes > 0) {
                            Text(
                                "Participation aux scrutins : ${(t.tauxParticipation * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        if (t.propositions.isNotEmpty()) {
                            Text(
                                "Programme (${t.nbPropositions}) :",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                            t.propositions.forEach { p ->
                                Text(
                                    "• ${p.titre}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else if (t.nbVotes > 0) {
                            Text(
                                "Aucune promesse du programme sur ce thème — " +
                                    "le candidat a pourtant voté sur ce sujet.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        val votesTheme = votes.filter { it.theme == t.theme }
                        if (votesTheme.isNotEmpty() && alignements.isNotEmpty()) {
                            val parVote = alignements.associateBy { it.voteId }
                            val alignementsTheme = votesTheme.mapNotNull { parVote[it.id] }
                            if (alignementsTheme.isNotEmpty()) {
                                Text(
                                    "Alignement au scrutin près :",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                                val coherents = alignementsTheme.count { it.verdict == VerdictAlignement.COHERENT }
                                val divergents = alignementsTheme.count { it.verdict == VerdictAlignement.DIVERGENT }
                                val neutres = alignementsTheme.count { it.verdict == VerdictAlignement.NEUTRE }
                                Text(
                                    "$coherents cohérent(s) · $divergents divergent(s) · $neutres sans rapport",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                alignementsTheme
                                    .filter { it.verdict != VerdictAlignement.NON_ANALYSE }
                                    .take(3)
                                    .forEach { a ->
                                        val voteLie = votesTheme.firstOrNull { it.id == a.voteId }
                                        Text(
                                            "• ${a.verdict.label}${voteLie?.let { " — ${it.dossier.take(60)}…" } ?: ""}\n  ${a.explication}",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                            }
                        }

                        if (t.nbVotes > 0 && t.propositions.isNotEmpty()) {
                            val verdict = verdictCoherence(t)
                            Text(
                                verdict,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Heuristique de mise en regard : compare la dominante des votes réels
 * (pour vs contre) à la présence de promesses. Ne prétend pas juger le
 * fond, seulement la couverture et l'alignement apparent.
 */
private fun verdictCoherence(t: AppViewModel.AnalyseTheme): String {
    val dominante = when {
        t.pour > t.contre -> PositionVote.POUR
        t.contre > t.pour -> PositionVote.CONTRE
        else -> PositionVote.ABSTENTION
    }
    return when {
        dominante == PositionVote.POUR && t.pour >= (t.contre * 2) ->
            "Votes majoritairement POUR : le candidat a soutenu ce thème au parlement."
        dominante == PositionVote.CONTRE && t.contre >= (t.pour * 2) ->
            "Votes majoritairement CONTRE : le candidat s'est opposé à ce thème au parlement."
        else ->
            "Votes partagés sur ce thème : le candidat a soutenu ou contesté " +
                "au cas par cas (${t.pour} pour, ${t.contre} contre)."
    }
}
