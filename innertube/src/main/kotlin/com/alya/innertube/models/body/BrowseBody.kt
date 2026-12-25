package com.alya.innertube.models.body

import com.alya.innertube.models.Context
import com.alya.innertube.models.Continuation
import kotlinx.serialization.Serializable

@Serializable
data class BrowseBody(
    val context: Context,
    val browseId: String?,
    val params: String?,
    val continuation: String?
)
