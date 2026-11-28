package com.politique.comparateur.data.odd

import android.content.Context
import com.politique.comparateur.data.model.Theme
import org.json.JSONObject

data class OddCible(val code: String, val libelle: String)

data class OddObjectif(
    val id: Int,
    val nom: String,
    val couleur: String,
    val cibles: List<OddCible>
)

data class OddGrille(
    val version: String,
    val objectifs: List<OddObjectif>
)

object OddGrilleLoader {

    fun charger(context: Context): OddGrille {
        val texte = context.assets.open("odd_grid_fr.json")
            .bufferedReader().use { it.readText() }
        val racine = JSONObject(texte)
        val oddArray = racine.getJSONArray("odd")
        val objectifs = (0 until oddArray.length()).map { i ->
            val o = oddArray.getJSONObject(i)
            val ciblesArray = o.getJSONArray("cibles")
            OddObjectif(
                id = o.getInt("id"),
                nom = o.getString("nom"),
                couleur = o.getString("couleur"),
                cibles = (0 until ciblesArray.length()).map { j ->
                    val c = ciblesArray.getJSONObject(j)
                    OddCible(code = c.getString("code"), libelle = c.getString("libelle"))
                }
            )
        }
        return OddGrille(version = racine.optString("version", ""), objectifs = objectifs)
    }

    /** Suggestion d'ODD cohérents avec les thèmes de l'application. */
    fun suggerrerPourTheme(theme: Theme): List<Int> = when (theme) {
        Theme.ECONOMIE -> listOf(8, 9, 10)
        Theme.SANTE -> listOf(3)
        Theme.EDUCATION -> listOf(4)
        Theme.ECOLOGIE -> listOf(7, 12, 13, 15)
        Theme.SECURITE -> listOf(16)
        Theme.SOCIETE -> listOf(5, 10)
        Theme.INSTITUTIONS -> listOf(16, 17)
        Theme.INTERNATIONAL -> listOf(17)
    }
}
