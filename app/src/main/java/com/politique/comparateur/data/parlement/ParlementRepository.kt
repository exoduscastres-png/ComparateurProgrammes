package com.politique.comparateur.data.parlement

import com.politique.comparateur.data.model.Chambre
import com.politique.comparateur.data.model.PositionVote
import com.politique.comparateur.data.model.VoteParlement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.Normalizer

class ParlementRepository(
    private val onLog: (String) -> Unit = {}
) {
    private val deputesApi: NosDeputesApi = Retrofit.Builder()
        .baseUrl("https://www.nosdeputes.fr/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NosDeputesApi::class.java)

    private val senateursApi: NosSenateursApi = Retrofit.Builder()
        .baseUrl("https://www.nossenateurs.fr/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NosSenateursApi::class.java)

    /**
     * Fabrique le slug CPC à partir d'un nom complet :
     * minuscules, suppression des accents, espaces -> tirets.
     */
    fun slug(nom: String): String {
        val sansAccent = Normalizer.normalize(nom, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return sansAccent.lowercase().trim().replace(Regex("\\s+"), "-")
    }

    fun convertirPosition(vote: String?): PositionVote = when (vote?.trim()?.lowercase()) {
        "pour" -> PositionVote.POUR
        "contre" -> PositionVote.CONTRE
        "abstention", "abstient", "abstention(s)" -> PositionVote.ABSTENTION
        "non-votant", "non votant" -> PositionVote.ABSTENTION
        else -> PositionVote.ABSENT
    }

    suspend fun votesDepute(slug: String, candidatId: Long): List<VoteParlement> =
        withContext(Dispatchers.IO) {
            runCatching {
                val reponse = deputesApi.votes(slug)
                reponse.votes.orEmpty().map { v ->
                    VoteParlement(
                        candidatId = candidatId,
                        dossier = v.texte ?: "Scrutin n°${v.numero}",
                        dateScrutin = v.date.orEmpty(),
                        position = convertirPosition(v.vote),
                        chambre = Chambre.AN,
                        detailUrl = if (v.numero != null) {
                            "https://www.assemblee-nationale.fr/scrutins/liste/${v.numero}"
                        } else null
                    )
                }
            }.getOrElse {
                onLog("Erreur API député $slug : ${it.message}")
                emptyList()
            }
        }

    suspend fun votesSenateur(slug: String, candidatId: Long): List<VoteParlement> =
        withContext(Dispatchers.IO) {
            runCatching {
                val reponse = senateursApi.votes(slug)
                reponse.votes.orEmpty().map { v ->
                    VoteParlement(
                        candidatId = candidatId,
                        dossier = v.texte ?: "Scrutin n°${v.numero}",
                        dateScrutin = v.date.orEmpty(),
                        position = convertirPosition(v.vote),
                        chambre = Chambre.SENAT
                    )
                }
            }.getOrElse {
                onLog("Erreur API sénateur $slug : ${it.message}")
                emptyList()
            }
        }

    /**
     * Devine le slug depuis le nom du candidat et récupère ses votes
     * nominatifs dans les deux chambres (si slug valide trouvé).
     */
    suspend fun votesParlementaire(nom: String, candidatId: Long): List<VoteParlement> {
        val s = slug(nom)
        val an = votesDepute(s, candidatId)
        val senat = votesSenateur(s, candidatId)
        return an + senat
    }
}
