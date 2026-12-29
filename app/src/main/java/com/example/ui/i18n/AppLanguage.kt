package com.example.ui.i18n

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flag: String
) {
    ENGLISH("en", "English", "English", "🇬🇧"),
    HINDI("hi", "Hindi", "हिन्दी", "🇮🇳"),
    ODIA("or", "Odia", "ଓଡ଼ିଆ", "🇮🇳");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return values().firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }

        fun detectSystemLanguage(): AppLanguage {
            val lang = Locale.getDefault().language.lowercase()
            return when {
                lang.startsWith("hi") -> HINDI
                lang.startsWith("or") || lang.startsWith("or_in") -> ODIA
                else -> ENGLISH
            }
        }
    }
}
