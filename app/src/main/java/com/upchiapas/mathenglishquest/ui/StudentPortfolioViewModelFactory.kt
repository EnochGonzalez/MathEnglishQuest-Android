package com.upchiapas.mathenglishquest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.upchiapas.mathenglishquest.di.AppContainer
import com.upchiapas.mathenglishquest.di.AppDependencies
import com.upchiapas.mathenglishquest.ui.screens.portfolio.StudentPortfolioViewModel

/** El portafolio de un estudiante necesita saber de cuál: por eso tiene su propia fábrica. */
class StudentPortfolioViewModelFactory(
    private val container: AppDependencies,
    private val studentId: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        StudentPortfolioViewModel(studentId, container.classRepository) as T
}

@Composable
fun rememberStudentPortfolioViewModelFactory(studentId: Int): StudentPortfolioViewModelFactory {
    val context = LocalContext.current.applicationContext
    return remember(studentId) { StudentPortfolioViewModelFactory(AppContainer.getInstance(context), studentId) }
}
