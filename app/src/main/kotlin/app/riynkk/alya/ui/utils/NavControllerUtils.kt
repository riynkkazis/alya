/**
 * Alya Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package app.riynkk.alya.ui.utils

import androidx.navigation.NavController
import app.riynkk.alya.ui.screens.Screens

fun NavController.backToMain() {
    val mainRoutes = Screens.MainScreens.map { it.route }

    while (previousBackStackEntry != null &&
        currentBackStackEntry?.destination?.route !in mainRoutes
    ) {
        popBackStack()
    }
}
