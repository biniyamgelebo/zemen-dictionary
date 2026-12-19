package com.zemen.lexicon.data

import android.content.Context

enum class ThemeMode(val key: String) {
    System("system"),
    Light("light"),
    Dark("dark");

    companion object {
        fun fromKey(value: String?): ThemeMode =
            entries.firstOrNull { it.key == value } ?: System
    }
}

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("zemen_prefs", Context.MODE_PRIVATE)

    var onboardingDone: Boolean
        get() = sp.getBoolean("onboarding_done", false)
        set(value) = sp.edit().putBoolean("onboarding_done", value).apply()

    var themeMode: String
        get() = sp.getString("theme_mode", ThemeMode.Light.key) ?: ThemeMode.Light.key
        set(value) = sp.edit().putString("theme_mode", value).apply()

    var autoSpeak: Boolean
        get() = sp.getBoolean("auto_speak", false)
        set(value) = sp.edit().putBoolean("auto_speak", value).apply()

    var displayScale: Float
        get() = sp.getFloat("display_scale", 1.0f)
        set(value) = sp.edit().putFloat("display_scale", value).apply()

    var speechRate: Float
        get() = sp.getFloat("speech_rate", 0.92f)
        set(value) = sp.edit().putFloat("speech_rate", value).apply()

    var dictionaryEtag: String
        get() = sp.getString("dictionary_etag", "") ?: ""
        set(value) = sp.edit().putString("dictionary_etag", value).apply()

    var dictionaryVersion: String
        get() = sp.getString("dictionary_version", "") ?: ""
        set(value) = sp.edit().putString("dictionary_version", value).apply()

    var dictionaryCheckedAt: Long
        get() = sp.getLong("dictionary_checked_at", 0L)
        set(value) = sp.edit().putLong("dictionary_checked_at", value).apply()

    var favorites: Set<String>
        get() = sp.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()
        set(value) = sp.edit().putStringSet("favorites", value).apply()

    var history: List<String>
        get() = sp.getString("history", "")?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()
        set(value) = sp.edit().putString("history", value.joinToString("\n")).apply()

    var recentSearches: List<String>
        get() = sp.getString("recent_searches", "")?.split("\u001F")?.filter { it.isNotBlank() } ?: emptyList()
        set(value) = sp.edit().putString("recent_searches", value.joinToString("\u001F")).apply()

    fun toggleFavorite(id: String): Set<String> {
        val current = favorites.toMutableSet()
        if (!current.add(id)) current.remove(id)
        favorites = current
        return current
    }

    fun addFavorite(id: String): Set<String> {
        val current = favorites.toMutableSet()
        current.add(id)
        favorites = current
        return current
    }

    fun recordView(id: String) {
        val current = history.toMutableList()
        current.remove(id)
        current.add(0, id)
        history = current.take(40)
    }

    fun recordSearch(query: String) {
        val q = query.trim()
        if (q.length < 2) return
        val current = recentSearches.toMutableList()
        current.remove(q)
        current.add(0, q)
        recentSearches = current.take(10)
    }

    fun clearLearningData() {
        history = emptyList()
        recentSearches = emptyList()
        favorites = emptySet()
    }

    fun addFavoriteFromQuiz(entryId: String): Set<String> = addFavorite(entryId)
}
