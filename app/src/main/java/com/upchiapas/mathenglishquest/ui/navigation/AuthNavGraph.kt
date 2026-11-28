package com.upchiapas.mathenglishquest.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.upchiapas.mathenglishquest.ui.screens.auth.login.LoginScreen
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterRoleScreen
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterStudentScreen
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.RegisterTeacherScreen
import com.upchiapas.mathenglishquest.ui.screens.auth.registro.TeacherCodeScreen
import com.upchiapas.mathenglishquest.ui.screens.splash.SplashScreen
import com.upchiapas.mathenglishquest.ui.screens.splash.model.SplashDestination

/** Subgrafo de autenticación y bienvenida, separado para escalar sin inflar AppNavigation. */
fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    onAuthenticated: () -> Unit
) {
    composable(Screen.Splash.route) {
        SplashScreen(
            onFinished = { destination ->
                val target = if (destination == SplashDestination.HOME) Screen.Home else Screen.Login
                navController.navigate(target.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            }
        )
    }
    composable(Screen.Login.route) {
        LoginScreen(
            onLoginSuccess = onAuthenticated,
            onCreateAccount = { navController.navigate(Screen.RegisterRole.route) }
        )
    }
    composable(Screen.RegisterRole.route) {
        RegisterRoleScreen(
            onStudent = { navController.navigate(Screen.RegisterStudent.route) },
            onTeacher = { navController.navigate(Screen.RegisterTeacher.route) },
            onBack = { navController.popBackStack() }
        )
    }
    composable(Screen.RegisterStudent.route) {
        RegisterStudentScreen(
            onSuccess = onAuthenticated,
            onBack = { navController.popBackStack() }
        )
    }
    composable(Screen.RegisterTeacher.route) {
        RegisterTeacherScreen(
            onSuccess = { code ->
                navController.navigate(Screen.TeacherCode.createRoute(code)) {
                    // Saca del historial el formulario y la elección de rol
                    popUpTo(Screen.RegisterRole.route) { inclusive = true }
                }
            },
            onBack = { navController.popBackStack() }
        )
    }
    composable(
        route = Screen.TeacherCode.route,
        arguments = listOf(navArgument(Screen.TeacherCode.ARG_CODE) { type = NavType.StringType })
    ) { backStackEntry ->
        val code = backStackEntry.arguments?.getString(Screen.TeacherCode.ARG_CODE).orEmpty()
        TeacherCodeScreen(
            classCode = code,
            onContinue = onAuthenticated
        )
    }
}
