package com.bee.music.ui.theme

enum class BeeThemeType(val title: String, val subtitle: String, val isDynamic: Boolean = false) {
    DYNAMIC(
        title = "Dynamic",
        subtitle = "Adapts to your wallpaper and Material You system colors.",
        isDynamic = true
    ),
    NEON_LIME(
        title = "Neon Lime",
        subtitle = "High-contrast charcoal black with vibrant neon lime accents."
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
        subtitle = "Deep teal dark surface paired with energetic warm yellow."
    ),
    NAVY_CORAL(
        title = "Navy Coral",
        subtitle = "Midnight navy background accented with bright coral pink."
    )
}

enum class AppBrightnessMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}
