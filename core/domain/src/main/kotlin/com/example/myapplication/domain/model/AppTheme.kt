package com.example.myapplication.domain.model

/**
 * Represents the theme that the app should use.
 */
enum class AppTheme {
    /**
     * The app should use the theme that is currently set on the system.
     */
    DEFAULT,

    /**
     * The app should always use the light theme.
     */
    LIGHT,

    /**
     * The app should always use the dark theme.
     */
    DARK,
    ;

    /**
     * Whether this theme shows the app in dark mode, given what the system itself is set to.
     *
     * The rule belongs to the model because it is what the value means: [DEFAULT] is not a colour
     * but a decision to follow the system, and only the model can say that. It takes the system's
     * answer as an argument rather than reading it, so that the domain stays free of the platform.
     */
    fun isDarkMode(systemIsDark: Boolean): Boolean = when (this) {
        DARK -> true
        LIGHT -> false
        DEFAULT -> systemIsDark
    }
}
