/**
 * Alya Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package app.riynkk.alya.ui.screens.library

import androidx.compose.runtime.Composable
import app.riynkk.alya.LocalNavController

@Composable
fun LibraryScreen() {
    val navController = LocalNavController.current
    rymLibraryHome(navController)
}
