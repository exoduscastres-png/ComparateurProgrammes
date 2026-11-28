package com.politique.comparateur.ui.nav

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.politique.comparateur.ui.AppViewModel
import com.politique.comparateur.ui.screens.BoussoleScreen
import com.politique.comparateur.ui.screens.CapOddScreen
import com.politique.comparateur.ui.screens.ComparaisonScreen
import com.politique.comparateur.ui.screens.DetailCandidatScreen
import com.politique.comparateur.ui.screens.ListeCandidatsScreen
import com.politique.comparateur.ui.screens.OddNotationScreen
import com.politique.comparateur.ui.screens.OddObjectifScreen
import com.politique.comparateur.ui.screens.PositionsThemeScreen
import com.politique.comparateur.ui.screens.ReglagesScreen

object Destinations {
    const val LISTE = "liste"
    const val COMPARAISON = "comparaison"
    const val BOUSSOLE = "boussole"
    const val CANDIDAT = "candidat/{id}"
    const val POSITIONS_THEME = "positions/{id}"
    const val REGLAGES = "reglages"
    const val ODD = "odd"
    const val ODD_OBJECTIF = "odd/objectif/{oddId}"
    const val ODD_NOTATION = "odd/notation/{candidatId}"

    fun candidat(id: Long) = "candidat/$id"
    fun positionsTheme(id: Long) = "positions/$id"
    fun oddObjectif(oddId: Int) = "odd/objectif/$oddId"
    fun oddNotation(candidatId: Long) = "odd/notation/$candidatId"
}

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val viewModel: AppViewModel = viewModel()

    NavHost(navController = navController, startDestination = Destinations.LISTE) {
        composable(Destinations.LISTE) {
            ListeCandidatsScreen(
                viewModel = viewModel,
                onOuvrirCandidat = { id -> navController.navigate(Destinations.candidat(id)) },
                onOuvrirComparaison = { navController.navigate(Destinations.COMPARAISON) },
                onOuvrirBoussole = { navController.navigate(Destinations.BOUSSOLE) },
                onOuvrirOdd = { navController.navigate(Destinations.ODD) },
                onOuvrirReglages = { navController.navigate(Destinations.REGLAGES) }
            )
        }
        composable(Destinations.COMPARAISON) {
            ComparaisonScreen(viewModel = viewModel, onRetour = { navController.popBackStack() })
        }
        composable(Destinations.BOUSSOLE) {
            BoussoleScreen(viewModel = viewModel, onRetour = { navController.popBackStack() })
        }
        composable(Destinations.CANDIDAT) { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
            DetailCandidatScreen(
                candidatId = id,
                viewModel = viewModel,
                onRetour = { navController.popBackStack() },
                onOuvrirPositions = { navController.navigate(Destinations.positionsTheme(id)) }
            )
        }
        composable(Destinations.POSITIONS_THEME) { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
            PositionsThemeScreen(
                candidatId = id,
                viewModel = viewModel,
                onRetour = { navController.popBackStack() },
                onOuvrirReglages = { navController.navigate(Destinations.REGLAGES) }
            )
        }
        composable(Destinations.ODD) {
            CapOddScreen(
                viewModel = viewModel,
                onRetour = { navController.popBackStack() },
                onOuvrirObjectif = { odd -> navController.navigate(Destinations.oddObjectif(odd)) },
                onOuvrirNotation = { id -> navController.navigate(Destinations.oddNotation(id)) }
            )
        }
        composable(Destinations.ODD_OBJECTIF) { entry ->
            val oddId = entry.arguments?.getString("oddId")?.toIntOrNull() ?: 1
            OddObjectifScreen(
                viewModel = viewModel,
                oddId = oddId,
                onRetour = { navController.popBackStack() }
            )
        }
        composable(Destinations.ODD_NOTATION) { entry ->
            val id = entry.arguments?.getString("candidatId")?.toLongOrNull() ?: 0L
            OddNotationScreen(
                viewModel = viewModel,
                candidatId = id,
                onRetour = { navController.popBackStack() }
            )
        }
        composable(Destinations.REGLAGES) {
            ReglagesScreen(
                viewModel = viewModel,
                onRetour = { navController.popBackStack() }
            )
        }
    }
}
