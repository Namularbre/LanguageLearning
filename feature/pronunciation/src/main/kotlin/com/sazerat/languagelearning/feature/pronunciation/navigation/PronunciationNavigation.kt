package com.sazerat.languagelearning.feature.pronunciation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sazerat.languagelearning.feature.pronunciation.detail.PronunciationDetailScreen
import kotlinx.serialization.Serializable

// Type-safe routes (spec §9.5). Arguments are primitives so they fit in the saved back stack.
// The list of exercises is a section of the Library (feature/reading); only the exercise screen is here.

@Serializable
data class PronunciationDetail(val exerciseId: String) {
    companion object {
        /** Navigation saves each route property under its own name; must match the property above. */
        const val EXERCISE_ID_KEY = "exerciseId"
    }
}

fun NavGraphBuilder.pronunciationScreens(navController: NavController) {
    composable<PronunciationDetail> {
        PronunciationDetailScreen(onBack = { navController.navigateUp() })
    }
}
