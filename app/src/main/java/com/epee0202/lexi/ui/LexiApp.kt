package com.epee0202.lexi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.epee0202.lexi.AppContainer
import com.epee0202.lexi.ui.screens.FlashcardScreen
import com.epee0202.lexi.ui.screens.GrammarListScreen
import com.epee0202.lexi.ui.screens.GrammarUnitStudyScreen
import com.epee0202.lexi.ui.screens.HomeScreen
import com.epee0202.lexi.ui.screens.Part5Screen
import com.epee0202.lexi.ui.screens.WeaknessReviewScreen
import com.epee0202.lexi.ui.viewmodel.FlashcardViewModel
import com.epee0202.lexi.ui.viewmodel.GrammarViewModel
import com.epee0202.lexi.ui.viewmodel.HomeViewModel
import com.epee0202.lexi.ui.viewmodel.LexiViewModelFactory
import com.epee0202.lexi.ui.viewmodel.Part5ViewModel
import com.epee0202.lexi.ui.viewmodel.WeaknessReviewViewModel

private object LexiRoute {
    const val HOME = "home"
    const val GRAMMAR_LIST = "grammar"
    const val GRAMMAR_UNIT = "grammar_unit/{unitId}"
    const val FLASHCARDS = "flashcards"
    const val PART5 = "part5"
    const val WEAKNESS = "weakness"

    fun grammarUnit(unitId: String) = "grammar_unit/$unitId"
}

@Composable
fun LexiApp(container: AppContainer) {
    val navController = rememberNavController()
    val factory = LexiViewModelFactory(container)
    val settings by container.repository.settings.collectAsState()

    NavHost(
        navController = navController,
        startDestination = LexiRoute.HOME
    ) {
        composable(LexiRoute.HOME) {
            val vm: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = vm,
                onOpenGrammar = { navController.navigate(LexiRoute.GRAMMAR_LIST) },
                onOpenFlashcards = { navController.navigate(LexiRoute.FLASHCARDS) },
                onOpenPart5 = { navController.navigate(LexiRoute.PART5) },
                onOpenWeaknessReview = { navController.navigate(LexiRoute.WEAKNESS) }
            )
        }

        composable(LexiRoute.GRAMMAR_LIST) {
            val vm: GrammarViewModel = viewModel(factory = factory)
            GrammarListScreen(
                viewModel = vm,
                onSelectUnit = { unitId -> navController.navigate(LexiRoute.grammarUnit(unitId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = LexiRoute.GRAMMAR_UNIT,
            arguments = listOf(navArgument("unitId") { type = NavType.StringType })
        ) { backStackEntry ->
            val unitId = backStackEntry.arguments?.getString("unitId") ?: return@composable
            val vm: GrammarViewModel = viewModel(factory = factory)
            GrammarUnitStudyScreen(
                unitId = unitId,
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(LexiRoute.FLASHCARDS) {
            val vm: FlashcardViewModel = viewModel(factory = factory)
            FlashcardScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(LexiRoute.PART5) {
            val vm: Part5ViewModel = viewModel(factory = factory)
            Part5Screen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(LexiRoute.WEAKNESS) {
            val vm: WeaknessReviewViewModel = viewModel(factory = factory)
            WeaknessReviewScreen(
                viewModel = vm,
                currentAccent = settings.ttsAccent,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
