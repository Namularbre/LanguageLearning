package com.sazerat.languagelearning.feature.grammar.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sazerat.languagelearning.feature.grammar.detail.LessonDetailScreen
import kotlinx.serialization.Serializable

// The list of lessons is a section of the Library (feature/reading); only the lesson screen is here.

@Serializable
data class LessonDetail(val lessonId: String) {
    companion object {
        const val LESSON_ID_KEY = "lessonId"
    }
}

fun NavGraphBuilder.grammarScreens(navController: NavController) {
    composable<LessonDetail> {
        LessonDetailScreen(onBack = { navController.navigateUp() })
    }
}
