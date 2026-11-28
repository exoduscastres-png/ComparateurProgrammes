package com.politique.comparateur.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.politique.comparateur.data.model.AlignementVote
import com.politique.comparateur.data.model.Candidat
import com.politique.comparateur.data.model.ContributionOdd
import com.politique.comparateur.data.model.OddLink
import com.politique.comparateur.data.model.PositionBoussole
import com.politique.comparateur.data.model.Proposition
import com.politique.comparateur.data.model.Theme
import com.politique.comparateur.data.model.ThemeClassifier
import com.politique.comparateur.data.model.PositionVote
import com.politique.comparateur.data.model.VoteParlement
import com.politique.comparateur.data.odd.OddGrille
import com.politique.comparateur.data.odd.OddGrilleLoader
import com.politique.comparateur.data.parlement.ParlementRepository
import com.politique.comparateur.data.store.AppDao
import com.politique.comparateur.data.store.AppDatabase
import com.politique.comparateur.llm.AlignementLlm
import com.politique.comparateur.ocr.ProgrammeOcr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val dao: AppDao = Room.databaseBuilder(
        app, AppDatabase::class.java, "comparateur.db"
    )
        .fallbackToDestructiveMigration()
        .build().dao()

    private val ocr = ProgrammeOcr(app)
    private val parlement = ParlementRepository(onLog = { log -> _messages.value = log })

    companion object {
        private const val PREFS = "comparateur_prefs"
        private const val CLE_API = "cle_api_mistral"
    }

    val candidats: StateFlow<List<Candidat>> = dao.observeCandidats()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _messages = MutableStateFlow<String?>(null)
    val messages: StateFlow<String?> = _messages

    private val _ocrEnCours = MutableStateFlow(false)
    val ocrEnCours: StateFlow<Boolean> = _ocrEnCours

    fun propositions(candidatId: Long): StateFlow<List<Proposition>> =
        dao.observePropositions(candidatId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun votes(candidatId: Long): StateFlow<List<VoteParlement>> =
        dao.observeVotes(candidatId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun ajouterCandidat(
        nom: String,
        parti: String,
        auPouvoir: Boolean,
        slugDepute: String? = null
    ) {
        viewModelScope.launch {
            dao.insertCandidat(
                Candidat(
                    nom = nom, parti = parti, auPouvoir = auPouvoir,
                    slugDepute = slugDepute
                )
            )
        }
    }

    fun supprimerCandidat(id: Long) {
        viewModelScope.launch {
            dao.deleteOddLinksCandidat(id)
            dao.deleteCandidat(id)
        }
    }

    /**
     * Téléversement / photo d'un programme : OCR puis découpage en
     * propositions classées par thème.
     */
    fun importerProgramme(candidatId: Long, uri: Uri) {
        viewModelScope.launch {
            _ocrEnCours.value = true
            runCatching {
                val result = ocr.reconnaitre(uri)
                val propositions = ProgrammeOcr.versPropositions(candidatId, result.texte)
                dao.deletePropositions(candidatId)
                dao.deleteOddLinksCandidat(candidatId)
                dao.insertPropositions(propositions)
                _messages.value = "Programme importé : ${propositions.size} propositions reconnues"
            }.onFailure {
                _messages.value = "Échec de l'import : ${it.message}"
            }
            _ocrEnCours.value = false
        }
    }

    /**
     * Récupère les votes nominatifs réels de chaque parlementaire via
     * l'API NosDéputés / NosSénateurs (slug déduit du nom ou stocké).
     */
    fun synchroniserVotes() {
        viewModelScope.launch {
            val pouvoir = candidats.value.filter { it.auPouvoir }
            if (pouvoir.isEmpty()) {
                _messages.value = "Aucun candidat au pouvoir : rien à synchroniser"
                return@launch
            }
            _messages.value = "Récupération des votes nominatifs…"
            var total = 0
            pouvoir.forEach { c ->
                val slugAn = c.slugDepute ?: parlement.slug(c.nom)
                val an = parlement.votesDepute(slugAn, c.id)
                val senat = c.slugSenateur?.let { parlement.votesSenateur(it, c.id) } ?: emptyList()
                val avecTheme = (an + senat).map { v ->
                    v.copy(theme = ThemeClassifier.classifier(v.dossier))
                }
                dao.deleteVotes(c.id)
                dao.insertVotes(avecTheme)
                total += avecTheme.size
            }
            _messages.value = if (total == 0) {
                "Aucun vote nominatif trouvé — vérifiez les noms des candidats " +
                    "(ex. « Yael Braun-Pivet ») ou la connexion"
            } else {
                "$total votes nominatifs récupérés pour ${pouvoir.size} candidat(s) au pouvoir"
            }
        }
    }

    fun repondreBoussole(candidatId: Long, questionId: String, accord: Int) {
        viewModelScope.launch {
            dao.insertPositionsBoussole(
                listOf(PositionBoussole(questionId, candidatId, accord))
            )
        }
    }

    data class AnalyseTheme(
        val theme: Theme,
        val nbPropositions: Int,
        val nbVotes: Int,
        val pour: Int,
        val contre: Int,
        val abstention: Int,
        val absent: Int,
        val tauxParticipation: Float,
        val propositions: List<Proposition>
    )

    /**
     * Positions réelles par thème : agrège les votes nominatifs classés
     * et les met en regard des promesses du programme.
     */
    fun analyseParTheme(candidatId: Long): StateFlow<List<AnalyseTheme>> {
        val flux = combine(
            dao.observePropositions(candidatId),
            dao.observeVotes(candidatId)
        ) { propositions, votes ->
            construireAnalyse(propositions, votes)
        }
        return flux.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    private fun construireAnalyse(
        propositions: List<Proposition>,
        votes: List<VoteParlement>
    ): List<AnalyseTheme> {
        data class Agregat(var pour: Int = 0, var contre: Int = 0, var abst: Int = 0, var absent: Int = 0)

        return Theme.entries.map { theme ->
            val propsTheme = propositions.filter { it.theme == theme }
            val votesTheme = votes.filter { it.theme == theme }
            val agregat = Agregat()
            votesTheme.forEach { v ->
                when (v.position) {
                    PositionVote.POUR -> agregat.pour++
                    PositionVote.CONTRE -> agregat.contre++
                    PositionVote.ABSTENTION -> agregat.abst++
                    PositionVote.ABSENT -> agregat.absent++
                }
            }
            val votesClasses = agregat.pour + agregat.contre + agregat.abst + agregat.absent
            val participation = if (votesClasses > 0) {
                (agregat.pour + agregat.contre + agregat.abst).toFloat() / votesClasses
            } else 0f

            AnalyseTheme(
                theme = theme,
                nbPropositions = propsTheme.size,
                nbVotes = votesClasses,
                pour = agregat.pour,
                contre = agregat.contre,
                abstention = agregat.abst,
                absent = agregat.absent,
                tauxParticipation = participation,
                propositions = propsTheme
            )
        }
    }

    fun enregistrerCleApi(cle: String) {
        getApplication<Application>().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(CLE_API, cle.trim()).apply()
        _messages.value = if (cle.isBlank()) {
            "Clé API supprimée : l'analyse LLM est désactivée"
        } else {
            "Clé API enregistrée localement"
        }
    }

    private fun lireCleApi(): String? =
        getApplication<Application>().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(CLE_API, null)?.takeIf { it.isNotBlank() }

    /**
     * Analyse LLM au scrutin près : pour chaque vote nominatif du candidat,
     * compare le texte du scrutin aux promesses du même thème et stocke le
     * verdict d'alignement. Sans clé API, ne fait rien et prévient.
     */
    fun analyserAlignements(candidatId: Long) {
        viewModelScope.launch {
            val cle = lireCleApi()
            if (cle == null) {
                _messages.value = "Renseigne une clé API Mistral dans les réglages pour activer l'analyse"
                return@launch
            }
            val candidat = dao.candidat(candidatId) ?: return@launch
            val votes = dao.votesBruts(candidatId)
            if (votes.isEmpty()) {
                _messages.value = "Aucun vote à analyser : synchronise d'abord les votes nominatifs"
                return@launch
            }
            val propositions = dao.propositionsBrutes(candidatId)
            val llm = AlignementLlm(cle)

            _messages.value = "Analyse LLM de ${votes.size} scrutins pour ${candidat.nom}…"
            dao.deleteAlignements(candidatId)

            var analysés = 0
            val alignements = mutableListOf<AlignementVote>()
            for (v in votes) {
                val promessesTheme = propositions
                    .filter { v.theme == null || it.theme == v.theme }
                    .map { it.titre }
                val resultat = llm.aligner(v.dossier, v.position, promessesTheme)
                resultat.onSuccess { a ->
                    alignements += AlignementVote(
                        voteId = v.id,
                        candidatId = candidatId,
                        verdict = a.verdict,
                        promesseTitre = a.promesseTitre,
                        explication = a.explication
                    )
                    analysés++
                }
            }
            dao.insertAlignements(alignements)
            val echecs = votes.size - analysés
            _messages.value = "Analyse terminée : $analysés scrutins alignés" +
                if (echecs > 0) ", $echecs échec(s) (réessaie plus tard)" else ""
        }
    }

    fun alignements(candidatId: Long): StateFlow<List<AlignementVote>> =
        dao.observeAlignements(candidatId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun consommerMessage() {
        _messages.value = null
    }

    fun prechargerSiVide() {
        viewModelScope.launch {
            if (dao.countCandidats() == 0) seed()
        }
    }

    private suspend fun seed() {
        val data = listOf(
            Triple("Candidat A", "Parti Modéré", true),
            Triple("Candidat B", "Parti Progressiste", false),
            Triple("Candidat C", "Parti Souverainiste", false)
        )
        data.forEach { (nom, parti, pouvoir) ->
            val id = dao.insertCandidat(
                Candidat(nom = nom, parti = parti, auPouvoir = pouvoir)
            )
            dao.insertPropositions(
                listOf(
                    Proposition(
                        candidatId = id, theme = Theme.ECONOMIE,
                        titre = "Baisse ciblée des charges",
                        detail = "Réduction des cotisations pour les salaires proches du SMIC."
                    ),
                    Proposition(
                        candidatId = id, theme = Theme.ECOLOGIE,
                        titre = "Plan rénovation",
                        detail = "Aide à la rénovation énergétique des logements."
                    )
                )
            )
        }
    }

    // ===== Cap ODD =====

    val oddGrille: OddGrille by lazy { OddGrilleLoader.charger(getApplication()) }

    fun oddLinksProposition(propositionId: Long): StateFlow<List<OddLink>> =
        dao.observeOddLinksProposition(propositionId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun oddLinksCandidat(candidatId: Long): StateFlow<List<OddLink>> =
        dao.observeOddLinksCandidat(candidatId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val tousOddLinks: StateFlow<List<OddLink>> = dao.observeTousOddLinks()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /**
     * Rattache une proposition à une cible ODD avec sa contribution
     * (favorable / neutre / opposée) et une justification obligatoire.
     */
    fun noterOdd(
        propositionId: Long,
        candidatId: Long,
        propositionTitre: String,
        odd: Int,
        cible: String,
        contribution: ContributionOdd,
        justification: String,
        sourceUrl: String? = null
    ) {
        val justificationTrim = justification.trim()
        if (justificationTrim.isBlank()) {
            _messages.value = "La justification est obligatoire (méthodologie Cap ODD)"
            return
        }
        viewModelScope.launch {
            dao.insertOddLink(
                OddLink(
                    propositionId = propositionId,
                    candidatId = candidatId,
                    propositionTitre = propositionTitre,
                    odd = odd,
                    cible = cible,
                    contribution = contribution,
                    justification = justificationTrim,
                    sourceUrl = sourceUrl?.trim()?.ifBlank { null }
                )
            )
            _messages.value = "Rattachement enregistré : ODD $odd, cible $cible ($contribution)"
        }
    }

    fun supprimerOddLink(id: Long) {
        viewModelScope.launch { dao.deleteOddLink(id) }
    }

    data class SyntheseOdd(
        val odd: Int,
        val favorable: Int,
        val neutre: Int,
        val opposee: Int
    )

    /** Synthèse par ODD pour un candidat : décompte favorable / neutre / opposée. */
    fun syntheseOddCandidat(candidatId: Long): StateFlow<List<SyntheseOdd>> =
        dao.observeOddLinksCandidat(candidatId)
            .map { liens ->
                (1..17).map { odd ->
                    SyntheseOdd(
                        odd = odd,
                        favorable = liens.count { it.odd == odd && it.contribution == ContributionOdd.FAVORABLE },
                        neutre = liens.count { it.odd == odd && it.contribution == ContributionOdd.NEUTRE },
                        opposee = liens.count { it.odd == odd && it.contribution == ContributionOdd.OPPOSEE }
                    )
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
