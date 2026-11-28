package com.politique.comparateur.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.politique.comparateur.data.model.ContributionOdd
import com.politique.comparateur.data.model.Proposition
import com.politique.comparateur.data.odd.OddGrille
import com.politique.comparateur.ui.AppViewModel

private fun couleurHex(hex: String): Color = Color(android.graphics.Color.parseColor(hex))

@Composable
private fun EnTeteCapOdd(titre: String, sousTitre: String, onRetour: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onRetour) { Text("← Retour") }
        Column(Modifier.weight(1f)) {
            Text(titre, style = MaterialTheme.typography.titleLarge)
            Text(sousTitre, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Cap ODD, vue "par ODD" : les 17 objectifs et le décompte des notations
 * de tous les candidats ; accès à la vue "par candidat" (notation).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapOddScreen(
    viewModel: AppViewModel,
    onRetour: () -> Unit,
    onOuvrirObjectif: (Int) -> Unit,
    onOuvrirNotation: (Long) -> Unit
) {
    val grille = viewModel.oddGrille
    val liens by viewModel.tousOddLinks.collectAsState()
    val candidats by viewModel.candidats.collectAsState()

    Column(Modifier.fillMaxSize()) {
        EnTeteCapOdd(
            titre = "Cap ODD",
            sousTitre = "Les programmes au prisme des Objectifs de développement durable (ONU, Agenda 2030)",
            onRetour = onRetour
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Text(
                    "Par objectif",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            items(grille.objectifs, key = { it.id }) { o ->
                val l = liens.filter { it.odd == o.id }
                Card(
                    onClick = { onOuvrirObjectif(o.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(14.dp).background(couleurHex(o.couleur), CircleShape)
                        )
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "ODD ${o.id} — ${o.nom}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                if (l.isEmpty()) "Aucune proposition rattachée"
                                else "${l.size} proposition(s) · ${l.count { it.contribution == ContributionOdd.FAVORABLE }} favorable(s) · ${l.count { it.contribution == ContributionOdd.OPPOSEE }} opposée(s)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    "Par candidat",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }
            items(candidats, key = { it.id }) { c ->
                val l = liens.filter { it.candidatId == c.id }
                Card(
                    onClick = { onOuvrirNotation(c.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(c.nom, style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (l.isEmpty()) "Aucune notation — ouvrir pour rattacher des propositions"
                            else "${l.size} rattachement(s) ODD enregistré(s)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            item {
                Text(
                    "Méthodologie : chaque rattachement est sourcé et justifié (favorable / neutre / opposée). Pas de score pondéré global. Voir docs/odd/cap-odd-methodologie.md.",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

/**
 * Vue par ODD : toutes les propositions rattachées à un objectif,
 * tous candidats confondus.
 */
@Composable
fun OddObjectifScreen(
    viewModel: AppViewModel,
    oddId: Int,
    onRetour: () -> Unit
) {
    val grille = viewModel.oddGrille
    val objectif = grille.objectifs.firstOrNull { it.id == oddId } ?: return
    val liens by viewModel.tousOddLinks.collectAsState()
    val candidats by viewModel.candidats.collectAsState()
    val liensOdd = liens.filter { it.odd == oddId }.sortedByDescending { it.updatedAt }

    Column(Modifier.fillMaxSize()) {
        EnTeteCapOdd(
            titre = "ODD ${objectif.id} — ${objectif.nom}",
            sousTitre = "Cibles France : ${objectif.cibles.joinToString { it.code }}",
            onRetour = onRetour
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (liensOdd.isEmpty()) {
                item {
                    Text(
                        "Aucune proposition rattachée à cet objectif pour l'instant. Ouvre un candidat depuis Cap ODD pour noter ses propositions.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(liensOdd, key = { it.id }) { lien ->
                val candidat = candidats.firstOrNull { it.id == lien.candidatId }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(lien.propositionTitre, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${candidat?.nom ?: "Candidat"} · cible ${lien.cible} · ${lien.contribution.label}",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(lien.justification, style = MaterialTheme.typography.bodySmall)
                        lien.sourceUrl?.let { url ->
                            Text(
                                "Source : $url",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Notation par candidat : liste des propositions du programme ;
 * chacune peut être rattachée à une cible ODD avec contribution
 * (favorable / neutre / opposée) et justification obligatoire.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OddNotationScreen(
    viewModel: AppViewModel,
    candidatId: Long,
    onRetour: () -> Unit
) {
    val propositions by viewModel.propositions(candidatId).collectAsState()
    val liens by viewModel.oddLinksCandidat(candidatId).collectAsState()
    val candidats by viewModel.candidats.collectAsState()
    val candidat = candidats.firstOrNull { it.id == candidatId }
    val grille = viewModel.oddGrille

    Column(Modifier.fillMaxSize()) {
        EnTeteCapOdd(
            titre = "Notation ODD — ${candidat?.nom ?: "Candidat"}",
            sousTitre = "Rattache chaque proposition à une cible ODD ; justification obligatoire, source bienvenue.",
            onRetour = onRetour
        )
        if (propositions.isEmpty()) {
            Text(
                "Aucune proposition : importe d'abord le programme du candidat (PDF ou photo) depuis sa fiche.",
                Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(propositions, key = { it.id }) { p ->
                NotationCarte(
                    proposition = p,
                    liens = liens.filter { it.propositionId == p.id },
                    grille = grille,
                    onNoter = { odd, cible, contribution, justification, url ->
                        viewModel.noterOdd(
                            propositionId = p.id,
                            candidatId = candidatId,
                            propositionTitre = p.titre,
                            odd = odd,
                            cible = cible,
                            contribution = contribution,
                            justification = justification,
                            sourceUrl = url
                        )
                    },
                    onSupprimer = { viewModel.supprimerOddLink(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotationCarte(
    proposition: Proposition,
    liens: List<com.politique.comparateur.data.model.OddLink>,
    grille: OddGrille,
    onNoter: (Int, String, ContributionOdd, String, String?) -> Unit,
    onSupprimer: (Long) -> Unit
) {
    var ouvert by rememberSaveable(proposition.id) { mutableStateOf(false) }
    var oddChoisi by remember { mutableStateOf<Int?>(null) }
    var cibleChoisie by remember { mutableStateOf<String?>(null) }
    var contribution by remember { mutableStateOf<ContributionOdd?>(null) }
    var justification by remember { mutableStateOf("") }
    var sourceUrl by remember { mutableStateOf("") }

    Card(
        onClick = { ouvert = !ouvert },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(proposition.titre, style = MaterialTheme.typography.titleSmall)
            Text(
                proposition.theme.label +
                    if (liens.isEmpty()) "" else " · ${liens.size} rattachement(s) ODD",
                style = MaterialTheme.typography.labelMedium
            )
            liens.forEach { l ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${l.cible} · ${l.contribution.label}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onSupprimer(l.id) }) { Text("Suppr.") }
                }
            }
            if (ouvert) {
                Spacer(Modifier.height(8.dp))
                Text("Objectif ODD", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(grille.objectifs, key = { it.id }) { o ->
                        FilterChip(
                            selected = oddChoisi == o.id,
                            onClick = {
                                oddChoisi = if (oddChoisi == o.id) null else o.id
                                cibleChoisie = null
                            },
                            label = { Text("${o.id}") }
                        )
                    }
                }
                oddChoisi?.let { oid ->
                    val o = grille.objectifs.first { it.id == oid }
                    Spacer(Modifier.height(6.dp))
                    Text("Cible (${o.nom})", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(o.cibles, key = { it.code }) { c ->
                            FilterChip(
                                selected = cibleChoisie == c.code,
                                onClick = { cibleChoisie = if (cibleChoisie == c.code) null else c.code },
                                label = { Text(c.code) }
                            )
                        }
                    }
                    cibleChoisie?.let { code ->
                        Text(
                            o.cibles.first { it.code == code }.libelle,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Contribution à la cible", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContributionOdd.entries.forEach { cf ->
                        FilterChip(
                            selected = contribution == cf,
                            onClick = { contribution = if (contribution == cf) null else cf },
                            label = { Text(cf.label) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = justification,
                    onValueChange = { justification = it },
                    label = { Text("Justification (obligatoire, une phrase factuelle)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = sourceUrl,
                    onValueChange = { sourceUrl = it },
                    label = { Text("URL de source (optionnel)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val o = oddChoisi
                        val c = cibleChoisie
                        val cf = contribution
                        if (o != null && c != null && cf != null && justification.isNotBlank()) {
                            onNoter(o, c, cf, justification, sourceUrl.ifBlank { null })
                            oddChoisi = null
                            cibleChoisie = null
                            contribution = null
                            justification = ""
                            sourceUrl = ""
                            ouvert = false
                        }
                    },
                    enabled = oddChoisi != null && cibleChoisie != null &&
                        contribution != null && justification.isNotBlank()
                ) {
                    Text("Enregistrer le rattachement")
                }
            }
        }
    }
}
