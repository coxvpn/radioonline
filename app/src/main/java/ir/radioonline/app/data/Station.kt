package ir.radioonline.app.data

/** Categories shown as tabs in the app. */
enum class StationCategory(val key: String, val title: String) {
    NEWS("news", "خبر و گفتگو"),
    MUSIC("music", "موسیقی و سرگرمی"),
    RELIGIOUS("religious", "مذهبی"),
    SPORT("sport", "ورزش و سلامت"),
    CUSTOM("custom", "افزوده‌های من");

    companion object {
        /** Categories of the built-in stations, in display order. */
        val builtIn: List<StationCategory> = listOf(NEWS, MUSIC, RELIGIOUS, SPORT)

        fun fromKey(key: String?): StationCategory =
            entries.firstOrNull { it.key == key } ?: CUSTOM
    }
}

/** One radio station. [id] is stable and is what favorites / last-played store. */
data class Station(
    val id: String,
    val name: String,
    val url: String,
    val category: StationCategory,
    val description: String = "",
    val logoUrl: String = "",
    val isCustom: Boolean = false
)
