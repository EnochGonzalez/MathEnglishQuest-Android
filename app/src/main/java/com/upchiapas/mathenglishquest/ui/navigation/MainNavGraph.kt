package com.upchiapas.mathenglishquest.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.upchiapas.mathenglishquest.ui.screens.clase.ClassScreen
import com.upchiapas.mathenglishquest.ui.screens.dado.DadoScreen
import com.upchiapas.mathenglishquest.ui.screens.diccionario.DictionaryScreen
import com.upchiapas.mathenglishquest.ui.screens.frases.FrasesScreen
import com.upchiapas.mathenglishquest.ui.screens.home.HomeScreen
import com.upchiapas.mathenglishquest.ui.screens.numeros.NumerosScreen
import com.upchiapas.mathenglishquest.ui.screens.portfolio.PortfolioScreen
import com.upchiapas.mathenglishquest.ui.screens.portfolio.StudentPortfolioScreen

/** Subgrafo de módulos educativos y panel docente, preparado para incorporar nuevos módulos fácilmente. */
fun NavGraphBuilder.mainNavGraph(navController: NavHostController) {
    composable(Screen.Home.route) { HomeScreen(navController) }
    composable(Screen.Dado.route) { DadoScreen() }
    composable(Screen.Numeros.route) { NumerosScreen() }
    composable(Screen.Frases.route) { FrasesScreen() }
    composable(Screen.Portfolio.route) { PortfolioScreen() }
    composable(Screen.Diccionario.route) { DictionaryScreen() }
    composable(Screen.Clase.route) {
        ClassScreen(onOpenStudent = { id -> navController.navigate(Screen.ClaseStudent.createRoute(id)) })
    }
    composable(
        route = Screen.ClaseStudent.route,
        arguments = listOf(navArgument(Screen.ClaseStudent.ARG_STUDENT_ID) { type = NavType.IntType })
    ) { backStackEntry ->
        val studentId = backStackEntry.arguments?.getInt(Screen.ClaseStudent.ARG_STUDENT_ID) ?: -1
        StudentPortfolioScreen(studentId = studentId, onBack = { navController.popBackStack() })
    }
}
