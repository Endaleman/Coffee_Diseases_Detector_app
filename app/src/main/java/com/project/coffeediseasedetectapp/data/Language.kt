package com.project.coffeediseasedetectapp.data

enum class Language(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    AMHARIC("am", "አማርኛ"),
    OROMIFA("om", "Afaan Oromoo"),
    GEDEO("gd", "ጌዴኦኛ (Gedeo)");

    companion object {
        fun fromCode(code: String): Language {
            return values().find { it.code == code } ?: ENGLISH
        }
    }
}
