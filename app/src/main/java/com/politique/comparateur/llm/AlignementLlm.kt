package com.politique.comparateur.llm

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.politique.comparateur.data.model.PositionVote
import com.politique.comparateur.data.model.VerdictAlignement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Alignement promesse/vote au scrutin près via l'API Mistral.
 * La clé API est fournie par l'utilisateur et conservée localement ;
 * aucun appel n'est fait sans clé.
 *
 * Contrat : le modèle reçoit le texte du scrutin, la position nominative
 * du parlementaire et les promesses du programme (même thème), et répond
 * en JSON strict : verdict + promesse la plus proche + explication.
 */
class AlignementLlm(private val apiKey: String) {

    private val client = OkHttpClient()
    private val gson = Gson()

    data class Alignement(
        val verdict: VerdictAlignement,
        val promesseTitre: String?,
        val explication: String
    )

    private data class MessagesRequete(
        val model: String,
        val messages: List<Message>,
        val temperature: Double
    )

    private data class Message(val role: String, val content: String)

    suspend fun aligner(
        texteScrutin: String,
        positionVote: PositionVote,
        promessesTheme: List<String>
    ): Result<Alignement> = withContext(Dispatchers.IO) {
        runCatching {
            val promesses = if (promessesTheme.isEmpty()) {
                "(aucune promesse sur ce thème dans le programme)"
            } else {
                promessesTheme.joinToString("\n") { "- $it" }
            }

            val systeme = """
                Tu es un analyste politique neutre. Tu compares le vote réel d'un
                parlementaire sur un scrutin avec les promesses de son programme
                électoral. Réponds UNIQUEMENT avec un objet JSON valide, sans texte
                autour, au format :
                {"verdict": "COHERENT" | "DIVERGENT" | "NEUTRE", "promesse": "titre de la promesse la plus proche, ou null", "explication": "2 phrases max"}
                - COHERENT : voter ${positionVote.label.lowercase()} sur ce texte va dans le sens des promesses.
                - DIVERGENT : ce vote va à l'encontre d'une promesse explicite.
                - NEUTRE : aucune promesse ne traite ce sujet, ou le lien est trop indirect.
                Reste factuel, cite la promesse si elle existe.
            """.trimIndent()

            val utilisateur = """
                Scrutin : $texteScrutin
                Position du parlementaire : ${positionVote.label}
                Promesses du programme (même thème) :
                $promesses
            """.trimIndent()

            val corps = gson.toJson(
                MessagesRequete(
                    model = "mistral-small-latest",
                    messages = listOf(
                        Message("system", systeme),
                        Message("user", utilisateur)
                    ),
                    temperature = 0.1
                )
            ).toRequestBody("application/json".toMediaType())

            val requete = Request.Builder()
                .url("https://api.mistral.ai/v1/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .post(corps)
                .build()

            client.newCall(requete).execute().use { reponse ->
                require(reponse.isSuccessful) { "API Mistral : HTTP ${reponse.code}" }
                val corpsReponse = reponse.body?.string().orEmpty()
                val contenu = corpsReponse.let {
                    JsonParser.parseString(it).asJsonObject
                        .getAsJsonArray("choices")
                        .firstOrNull()?.asJsonObject
                        ?.getAsJsonObject("message")
                        ?.get("content")?.asString
                } ?: error("Réponse Mistral inattendue")

                val nettoye = contenu
                    .replace(Regex("^```(json)?\\s*"), "")
                    .replace(Regex("```$"), "")
                    .trim()
                val parse = gson.fromJson(nettoye, ReponseLlm::class.java)

                Alignement(
                    verdict = when (parse.verdict?.trim()?.uppercase()) {
                        "COHERENT" -> VerdictAlignement.COHERENT
                        "DIVERGENT" -> VerdictAlignement.DIVERGENT
                        "NEUTRE" -> VerdictAlignement.NEUTRE
                        else -> VerdictAlignement.NON_ANALYSE
                    },
                    promesseTitre = parse.promesse?.takeIf { it.isNotBlank() && it != "null" },
                    explication = parse.explication.orEmpty()
                )
            }
        }
    }

    private data class ReponseLlm(
        val verdict: String? = null,
        val promesse: String? = null,
        val explication: String? = null
    )
}
