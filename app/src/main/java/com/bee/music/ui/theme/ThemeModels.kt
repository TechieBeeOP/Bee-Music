package com.bee.music.ui.theme

enum class BeeThemeType(val title: String, val subtitle: String, val isDynamic: Boolean = false) {
    DYNAMIC(
        title = "Dynamic",
        subtitle = "Adaptive Material You layout with pill controls & soft cards.",
        isDynamic = true
    ),
    NEON_LIME(
        title = "Neon Lime",
        subtitle = "Bold sporty layout with sharp lime badges & pill play button."
    ),
    MINIMAL_WHITE(
        title = "Minimal White",
        subtitle = "Ultra-clean iOS-style layout with hairline borders & slim slider."
    ),
    WARM_TERRACOTTA(
        title = "Warm Terracotta",
        subtitle = "Cozy editorial layout with warm arch artwork & rounded deck."
    ),
    TEAL_YELLOW(
        title = "Teal Yellow",
        subtitle = "Vibrant stacked layout with floating control dock & accent chips."
    ),
    NAVY_CORAL(
        title = "Navy Coral",
        subtitle = "Modern glass-deck layout with circular vinyl art & bold typography."
    )
}

enum class AppBrightnessMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}
