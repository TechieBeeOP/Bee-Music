package com.bee.music.ui.theme

enum class BeeThemeType(val title: String, val subtitle: String, val isDynamic: Boolean = false) {
    DYNAMIC(
        title = "Dynamic",
        subtitle = "Adapts to your wallpaper and Material You system colors.",
        isDynamic = true
    ),
    NEON_LIME(
        title = "Neon Lime",
        subtitle = "Clean white surface with vibrant neon lime accents."
    ),
    MINIMAL_WHITE(
        title = "Minimal White",
        subtitle = "Crisp pure white background with clean black typography."
    ),
    WARM_TERRACOTTA(
        title = "Warm Terracotta",
        subtitle = "Soft warm cream surface with burnt orange terracotta tones."
    ),
    TEAL_YELLOW(
        title = "Teal Yellow",
        subtitle = "Light white surface paired with teal & warm yellow accents."
    ),
    NAVY_CORAL(
        title = "Navy Coral",
        subtitle = "Clean white surface accented with bright coral & navy."
    )
}

enum class AppBrightnessMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}
