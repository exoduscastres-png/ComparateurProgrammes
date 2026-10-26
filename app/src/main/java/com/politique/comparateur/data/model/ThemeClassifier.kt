package com.politique.comparateur.data.model

/**
 * Classification textuelle par thème, partagée entre l'OCR des programmes
 * et les scrutins parlementaires.
 */
object ThemeClassifier {

    private val motsCles: Map<Theme, List<String>> = mapOf(
        Theme.ECONOMIE to listOf(
            "impôt", "impot", "taxe", "salaire", "emploi", "retraites", "entreprise",
            "smic", "pouvoir d'achat", "inflation", "chômage", "travail", "prélèvements",
            "budgétaire", "budget", "finances", "cotisation", "apprentissage"
        ),
        Theme.SANTE to listOf(
            "santé", "hopital", "hôpital", "médecin", "médical", "assurance maladie",
            "remboursement", "soins", "médicament", "bioéthique", "fin de vie"
        ),
        Theme.EDUCATION to listOf(
            "école", "ecole", "enseignant", "université", "éducation", "formation",
            "élève", "college", "collège", "lycée", "bac", "crèche", "recherche", "student"
        ),
        Theme.ECOLOGIE to listOf(
            "climat", "écologie", "energie", "énergie", "carbone", "nucléaire",
            "biodiversité", "pollution", "réchauffement", "transition", "verte",
            "agriculture", "agriculteur", "environnement"
        ),
        Theme.SECURITE to listOf(
            "police", "sécurité", "securite", "justice", "prison", "délinquance",
            "terrorisme", "gendarme", "tribunal", "peine", "pénal", "criminalité"
        ),
        Theme.SOCIETE to listOf(
            "immigration", "migrants", "laïcité", "mariage", "famille", "logement",
            "inégalités", "femme", "genre", "pma", "asile", "sans-abri", "sécurité sociale"
        ),
        Theme.INSTITUTIONS to listOf(
            "constitution", "référendum", "institutions", "président", "assemblée",
            "sénat", "proportionnelle", "décentralisation", "élection", "vote",
            "parlementaire", "censure", "motion"
        ),
        Theme.INTERNATIONAL to listOf(
            "europe", "européen", "ue ", " défense", "armée", "otan", "étranger",
            "international", "diplomatie", "guerre", "ukraine", "traité", "mali"
        )
    )

    /** Thème dominant du texte, ou null si aucun mot-clé ne matche. */
    fun classifier(texte: String): Theme? {
        val t = texte.lowercase()
        var meilleur: Theme? = null
        var meilleurScore = 0
        for ((theme, mots) in motsCles) {
            val score = mots.count { t.contains(it) }
            if (score > meilleurScore) {
                meilleur = theme
                meilleurScore = score
            }
        }
        return meilleur
    }

    /** Thème dominant, avec valeur de repli. */
    fun classifierOuDefaut(texte: String, defaut: Theme = Theme.INSTITUTIONS): Theme =
        classifier(texte) ?: defaut
}
