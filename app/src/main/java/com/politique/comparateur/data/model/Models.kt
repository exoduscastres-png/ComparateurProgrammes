package com.politique.comparateur.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Theme(val label: String) {
    ECONOMIE("Économie & Travail"),
    SANTE("Santé"),
    EDUCATION("Éducation"),
    ECOLOGIE("Écologie & Énergie"),
    SECURITE("Sécurité & Justice"),
    SOCIETE("Société & Migrations"),
    INSTITUTIONS("Institutions & Démocratie"),
    INTERNATIONAL("International & Défense")
}

@Entity(tableName = "candidats")
data class Candidat(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    val parti: String,
    val auPouvoir: Boolean = false,
    val couleurHex: String = "#3949AB",
    val photoUri: String? = null,
    val slugDepute: String? = null,
    val slugSenateur: String? = null
)

@Entity(tableName = "propositions")
data class Proposition(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val candidatId: Long,
    val theme: Theme,
    val titre: String,
    val detail: String,
    val source: String = "programme",
    val themeLibre: String? = null
)

@Entity(tableName = "votes_parlement")
data class VoteParlement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val candidatId: Long,
    val dossier: String,
    val dateScrutin: String,
    val position: PositionVote,
    val chambre: Chambre,
    val detailUrl: String? = null,
    val theme: Theme? = null
)

enum class PositionVote(val label: String) {
    POUR("Pour"), CONTRE("Contre"), ABSTENTION("Abstention"), ABSENT("Absent");
}

enum class Chambre { AN, SENAT }

@Entity(tableName = "alignements")
data class AlignementVote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val voteId: Long,
    val candidatId: Long,
    val verdict: VerdictAlignement,
    val promesseTitre: String?,
    val explication: String
)

enum class VerdictAlignement(val label: String) {
    COHERENT("Cohérent avec le programme"),
    DIVERGENT("Divergent du programme"),
    NEUTRE("Sans rapport direct"),
    NON_ANALYSE("Non analysé");
}

@Entity(tableName = "positions_boussole")
data class PositionBoussole(
    @PrimaryKey val questionId: String,
    val candidatId: Long,
    val accord: Int
)

enum class ContributionOdd(val label: String) {
    FAVORABLE("Favorable"), NEUTRE("Neutre"), OPPOSEE("Opposée")
}

@Entity(tableName = "odd_links")
data class OddLink(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val propositionId: Long,
    val candidatId: Long,
    val propositionTitre: String,
    val odd: Int,
    val cible: String,
    val contribution: ContributionOdd,
    val justification: String,
    val sourceUrl: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
