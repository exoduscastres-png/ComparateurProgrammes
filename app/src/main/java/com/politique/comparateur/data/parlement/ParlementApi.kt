package com.politique.comparateur.data.parlement

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * API NosDéputés.fr / NosSénateurs.fr (Regards Citoyens, données sous licence ODbL).
 * Doc : https://github.com/regardscitoyens/nosdeputes.fr/blob/master/doc/api.md
 *
 * Votes nominatifs d'un parlementaire :
 *   https://www.nosdeputes.fr/{slug}/votes/json
 *   https://www.nossenateurs.fr/{slug}/votes/json
 *
 * Le slug est dérivé du nom complet : minuscules, sans accents ni espaces,
 * espaces remplacés par des tirets (ex. « Yaël Braun-Pivet » -> yael-braun-pivet).
 *
 * Chaque élément de la réponse contient notamment : numero, date, texte
 * (objet du scrutin), sort et vote (position nominative du parlementaire).
 * Les champs inconnus sont ignorés par Gson.
 */

data class VotesResponse(
    val votes: List<VoteItem>? = null
)

data class VoteItem(
    val numero: Long? = null,
    val date: String? = null,
    val texte: String? = null,
    val sort: String? = null,
    val vote: String? = null
)

interface NosDeputesApi {

    @GET("{slug}/votes/json")
    suspend fun votes(@Path("slug") slug: String): VotesResponse
}

interface NosSenateursApi {

    @GET("{slug}/votes/json")
    suspend fun votes(@Path("slug") slug: String): VotesResponse
}
