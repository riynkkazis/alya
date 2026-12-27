/**
 * Alya Project (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package app.riynkk.alya.lyrics

object LyricsProviderRegistry {
    private val providerMap = mapOf(
        "BetterLyrics" to BetterLyricsProvider,
        "LrcRed" to LrcRedLyricsProvider,
        "Paxsenix" to PaxsenixLyricsProvider,
        "LrcLib" to LrcLibLyricsProvider,
        "KuGou" to KuGouLyricsProvider,
        "LyricsPlus" to LyricsPlusProvider,
        "YouTubeSubtitle" to YouTubeSubtitleLyricsProvider,
        "YouTube" to YouTubeLyricsProvider,
    )

    val providerNames = providerMap.keys.toList()

    fun getProviderByName(name: String): LyricsProvider? = providerMap[name]

    fun getProviderName(provider: LyricsProvider): String? =
        providerMap.entries.find { it.value == provider }?.key

    fun deserializeProviderOrder(orderString: String): List<String> {
        if (orderString.isBlank()) {
            return getDefaultProviderOrder()
        }
        val primaryOrder = listOf("LrcRed", "Paxsenix", "BetterLyrics")
        val savedOrder = orderString.split(",").map { it.trim() }.filter { it in providerNames }.distinct()
        return primaryOrder +
            savedOrder.filterNot { it in primaryOrder } +
            providerNames.filterNot { it in primaryOrder || it in savedOrder }
    }

    fun serializeProviderOrder(providers: List<String>): String {
        return providers.filter { it in providerNames }.joinToString(",")
    }

    // LrcRed is tried first; Paxsenix and BetterLyrics are trusted fallbacks.
    fun getDefaultProviderOrder(): List<String> = listOf(
        "LrcRed",
        "Paxsenix",
        "BetterLyrics",
        "LrcLib",
        "YouTubeSubtitle",
        "YouTube",
        "KuGou",
        "LyricsPlus",
    )

    fun getOrderedProviders(orderString: String): List<LyricsProvider> {
        val order = deserializeProviderOrder(orderString)
        return order.mapNotNull { getProviderByName(it) }
    }
}
