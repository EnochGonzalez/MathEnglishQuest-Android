package com.upchiapas.mathenglishquest.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.upchiapas.mathenglishquest.data.model.UserRole
import com.upchiapas.mathenglishquest.ui.MainViewModel
import com.upchiapas.mathenglishquest.ui.components.BottomNavBar
import com.upchiapas.mathenglishquest.ui.components.BottomNavItem
import com.upchiapas.mathenglishquest.ui.rememberAppViewModelFactory
import com.upchiapas.mathenglishquest.ui.theme.AppTheme

/** La barra inferior solo aparece en los módulos, nunca en la pantalla de carga ni en el login. */
private val bottomBarRoutes = setOf(
    Screen.Home.route,
    Screen.Dado.route,
    Screen.Numeros.route,
    Screen.Frases.route,
    Screen.Portfolio.route,
    Screen.Diccionario.route,
    Screen.Clase.route,
    Screen.ClaseStudent.route
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Los estudiantes con cuenta tienen un quinto ícono: Portafolio
    val mainViewModel: MainViewModel = viewModel(factory = rememberAppViewModelFactory())
    val mainState by mainViewModel.uiState.collectAsState()
    LaunchedEffect(currentRoute) {
        if (currentRoute in bottomBarRoutes) mainViewModel.refresh()
    }
    // Estudiantes con cuenta: Portafolio. Maestros: Clase. Invitados: solo los 4 módulos.
    val navItems = remember(mainState.role) {
        when (mainState.role) {
            UserRole.ESTUDIANTE -> BottomNavItem.base + BottomNavItem.Portafolio
            UserRole.MAESTRO -> BottomNavItem.base + BottomNavItem.Clase
            UserRole.INVITADO -> BottomNavItem.base
        }
    }
    // Mientras el maestro mira el portafolio de un estudiante, el ícono resaltado sigue siendo "Clase"
    val highlightedRoute = when (currentRoute) {
        Screen.ClaseStudent.route -> Screen.Clase.route
        Screen.Diccionario.route -> Screen.Home.route   // se entra desde Inicio
        else -> currentRoute
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                BottomNavBar(
                    currentRoute = highlightedRoute,
                    items = navItems,
                    onNavigate = { targetRoute ->
                        if (targetRoute != currentRoute) {
                            navController.navigate(targetRoute) {
                                // Sin saveState/restoreState: cada módulo arranca limpio al entrar
                                // y así un usuario nuevo nunca recibe el estado en memoria del anterior.
                                popUpTo(Screen.Home.route)
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            authNavGraph(
                navController = navController,
                onAuthenticated = { navController.goHomeClearingAuth() }
            )
            mainNavGraph(navController = navController)
        }
    }
}

/** Entra a Inicio y borra del historial todas las pantallas de login/registro. */
private fun NavHostController.goHomeClearingAuth() {
    navigate(Screen.Home.route) {
        popUpTo(Screen.Login.route) { inclusive = true }
    }
}
