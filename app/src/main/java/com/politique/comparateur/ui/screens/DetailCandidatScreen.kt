package com.politique.comparateur.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.politique.comparateur.data.model.Chambre
import com.politique.comparateur.data.model.PositionVote
import com.politique.comparateur.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailCandidatScreen(
    candidatId: Long,
    viewModel: AppViewModel,
    onRetour: () -> Unit,
    onOuvrirPositions: () -> Unit = {}
) {
    val context = LocalContext.current
    val candidats by viewModel.candidats.collectAsState()
    val candidat = candidats.firstOrNull { it.id == candidatId }
    val propositions by viewModel.propositions(candidatId).collectAsState()
    val votes by viewModel.votes(candidatId).collectAsState()
    val ocrEnCours by viewModel.ocrEnCours.collectAsState()

    val importFichier = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? -> uri?.let { viewModel.importerProgramme(candidatId, it) } }

    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val prendrePhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { reussi ->
        if (reussi) {
            photoUri?.let { viewModel.importerProgramme(candidatId, it) }
        }
    }

    LaunchedEffect(candidatId) {
        if (candidat == null) viewModel.prechargerSiVide()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(candidat?.nom ?: "Candidat") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            importFichier.launch(arrayOf("application/pdf", "text/*", "image/*"))
                        }
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = "Téléverser un programme")
                    }
                    IconButton(
                        onClick = {
                            val uri = PhotoUtils.nouvelleUri(context)
                            photoUri = uri
                            prendrePhoto.launch(uri)
                        }
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = "Photographier un programme")
                    }
                }
            )
        }
    ) { padding ->
        if (ocrEnCours) {
            Column(Modifier.padding(padding).padding(16.dp)) {
                Text("Reconnaissance du texte en cours…", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (candidat?.auPouvoir == true && votes.isNotEmpty()) {
                item {
                    OutlinedButton(onClick = onOuvrirPositions, modifier = Modifier.fillMaxWidth()) {
                        Text("Positions réelles par thème & programme")
                    }
                }
                item {
                    val pour = votes.count { it.position == PositionVote.POUR }
                    val contre = votes.count { it.position == PositionVote.CONTRE }
                    val abst = votes.count { it.position == PositionVote.ABSTENTION }
                    val absent = votes.count { it.position == PositionVote.ABSENT }
                    Text(
                        "Votes nominatifs au parlement (${votes.size}) — " +
                            "$pour pour · $contre contre · $abst abstention · $absent non votant",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(votes, key = { it.id }) { v ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(v.dossier, style = MaterialTheme.typography.bodyMedium)
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (v.chambre == Chambre.AN) "Assemblée nationale" else "Sénat",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    "${v.dateScrutin} — ${positionAffichee(v.position)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = couleurPosition(v.position)
                                )
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Propositions du programme",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            items(propositions, key = { it.id }) { p ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(p.theme.label, style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Text(p.titre, style = MaterialTheme.typography.bodyLarge)
                        Text(p.detail, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

private fun positionAffichee(p: PositionVote): String = p.label

private fun couleurPosition(p: PositionVote) = androidx.compose.ui.graphics.Color(
    when (p) {
        PositionVote.POUR -> 0xFF2E7D32
        PositionVote.CONTRE -> 0xFFC62828
        PositionVote.ABSTENTION -> 0xFFF9A825
        PositionVote.ABSENT -> 0xFF757575
    }
)
