/**
 * Alya Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package app.riynkk.alya.models

import com.alya.innertube.models.YTItem
import app.riynkk.alya.db.entities.LocalItem

data class SimilarRecommendation(
    val title: LocalItem,
    val items: List<YTItem>,
)
