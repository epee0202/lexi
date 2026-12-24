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
import com.epee0202.lexi.ui.screens.Part6ListScreen
import com.epee0202.lexi.ui.screens.Part6StudyScreen
import com.epee0202.lexi.ui.screens.Part7ListScreen
import com.epee0202.lexi.ui.screens.Part7StudyScreen
import com.epee0202.lexi.ui.screens.WeaknessReviewScreen
import com.epee0202.lexi.ui.viewmodel.FlashcardViewModel
import com.epee0202.lexi.ui.viewmodel.GrammarViewModel
import com.epee0202.lexi.ui.viewmodel.HomeViewModel
import com.epee0202.lexi.ui.viewmodel.LexiViewModelFactory
import com.epee0202.lexi.ui.viewmodel.Part5ViewModel
import com.epee0202.lexi.ui.viewmodel.Part6ViewModel
import com.epee0202.lexi.ui.viewmodel.Part7ViewModel
import com.epee0202.lexi.ui.viewmodel.WeaknessReviewViewModel

private object LexiRoute {
    const val HOME = "home"
    const val GRAMMAR_LIST = "grammar"
    const val GRAMMAR_UNIT = "grammar_unit/{unitId}"
    const val FLASHCARDS = "flashcards"
    const val PART5 = "part5"
    const val PART6_LIST = "part6"
    const val PART6_PASSAGE = "part6_passage/{passageId}"
    const val PART7_LIST = "part7"
    const val PART7_PASSAGE = "part7_passage/{passageId}"
    const val WEAKNESS = "weakness"

    fun grammarUnit(unitId: String) = "grammar_unit/$unitId"
    fun part6Passage(passageId: String) = "part6_passage/$passageId"
    fun part7Passage(passageId: String) = "part7_passage/$passageId"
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
                onOpenPart6 = { navController.navigate(LexiRoute.PART6_LIST) },
                onOpenPart7 = { navController.navigate(LexiRoute.PART7_LIST) },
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

        composable(LexiRoute.PART6_LIST) {
            val vm: Part6ViewModel = viewModel(factory = factory)
            Part6ListScreen(
                viewModel = vm,
                onSelectPassage = { id -> navController.navigate(LexiRoute.part6Passage(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = LexiRoute.PART6_PASSAGE,
            arguments = listOf(navArgument("passageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val passageId = backStackEntry.arguments?.getString("passageId") ?: return@composable
            val vm: Part6ViewModel = viewModel(factory = factory)
            Part6StudyScreen(
                passageId = passageId,
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(LexiRoute.PART7_LIST) {
            val vm: Part7ViewModel = viewModel(factory = factory)
            Part7ListScreen(
                viewModel = vm,
                onSelectPassage = { id -> navController.navigate(LexiRoute.part7Passage(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = LexiRoute.PART7_PASSAGE,
            arguments = listOf(navArgument("passageId") { type = NavType.StringType })
        ) { backStackEntry ->
            val passageId = backStackEntry.arguments?.getString("passageId") ?: return@composable
            val vm: Part7ViewModel = viewModel(factory = factory)
            Part7StudyScreen(
                passageId = passageId,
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
