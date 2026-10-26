package com.politique.comparateur.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.french.FrenchTextRecognizer
import com.politique.comparateur.data.model.Proposition
import com.politique.comparateur.data.model.Theme
import com.politique.comparateur.data.model.ThemeClassifier
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProgrammeOcr(private val context: Context) {

    private val recognizer by lazy { TextRecognition.getClient(FrenchTextRecognizer) }

    data class OcrResult(
        val texte: String,
        val lignes: List<String>
    )

    suspend fun reconnaitre(uri: Uri): OcrResult = withContext(Dispatchers.IO) {
        val image = InputImage.fromFilePath(context, uri)
        val text = recognizer.process(image).await()
        OcrResult(
            texte = text.text,
            lignes = text.textBlocks.flatMap { it.lines.map { l -> l.text } }
        )
    }

    fun close() {
        recognizer.close()
    }

    companion object {

        fun classifier(texte: String): Theme =
            ThemeClassifier.classifierOuDefaut(texte, Theme.SOCIETE)

        /**
         * Découpe le texte brut OCR en propositions : chaque ligne (ou couplet
         * de lignes) devient une proposition, rattachée à un thème par mots-clés.
         */
        fun versPropositions(
            candidatId: Long,
            texte: String
        ): List<Proposition> {
            val lignes = texte.lines()
                .map { it.trim() }
                .filter { it.length > 15 }

            return lignes.map { ligne ->
                Proposition(
                    candidatId = candidatId,
                    theme = classifier(ligne),
                    titre = ligne.take(80),
                    detail = ligne,
                    source = "ocr"
                )
            }
        }
    }
}
