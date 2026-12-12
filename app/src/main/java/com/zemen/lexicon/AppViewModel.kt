package com.zemen.lexicon

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zemen.lexicon.data.CategoryInfo
import com.zemen.lexicon.data.DictionaryRepository
import com.zemen.lexicon.data.Entry
import com.zemen.lexicon.data.Prefs
import com.zemen.lexicon.data.QuizQuestion
import com.zemen.lexicon.data.Speaker
import com.zemen.lexicon.data.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val totalEntries: Int = 0,
    val totalSenses: Int = 0,
    val query: String = "",
    val results: List<Entry> = emptyList(),
    val activeCategory: String? = null,
    val searching: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val suggestions: List<String> = emptyList(),
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    val repository = DictionaryRepository(application)
    private val prefs = Prefs(application)
    val speaker = Speaker(application)

    var ui by mutableStateOf(AppUiState())
        private set

    var onboardingDone by mutableStateOf(prefs.onboardingDone)
        private set

    var favoriteIds by mutableStateOf(prefs.favorites)
        private set
    var historyIds by mutableStateOf(prefs.history)
        private set

    var themeMode by mutableStateOf(ThemeMode.fromKey(prefs.themeMode))
        private set

    var autoSpeak by mutableStateOf(prefs.autoSpeak)
        private set
    var displayScale by mutableFloatStateOf(prefs.displayScale)
        private set
    var speechRate by mutableFloatStateOf(prefs.speechRate)
        private set

    var quiz by mutableStateOf<QuizQuestion?>(null)
        private set
    var flashcards by mutableStateOf<List<Entry>>(emptyList())
        private set

    private var searchJob: Job? = null

    val categories: List<CategoryInfo>
        get() = repository.categories()

    val wordOfDay: Entry?
        get() = repository.wordOfDay()

    init {
        speaker.speechRate = prefs.speechRate
        loadDictionary()
    }

    fun loadDictionary() {
        ui = ui.copy(loading = true, error = null)
        val startedAt = System.nanoTime()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { repository.load() }
                Log.i("ZemenLoad", "Lexicon ready in ${(System.nanoTime() - startedAt) / 1_000_000} ms")
                ui = ui.copy(
                    loading = false,
                    totalEntries = repository.totalEntries,
                    totalSenses = repository.totalSenses,
                    recentSearches = prefs.recentSearches,
                    error = null,
                )
                quiz = repository.randomQuiz()
                flashcards = repository.randomEntries(16)
            } catch (t: Throwable) {
                ui = ui.copy(loading = false, error = t.message ?: "Could not open the dictionary")
            }
        }
    }

    fun completeOnboarding() {
        prefs.onboardingDone = true
        onboardingDone = true
    }

    fun setQuery(value: String) {
        val trimmed = value.take(80)
        searchJob?.cancel()
        if (trimmed.isBlank()) {
            ui = ui.copy(query = trimmed, results = emptyList(), activeCategory = null, searching = false, suggestions = emptyList())
            return
        }
        ui = ui.copy(query = trimmed, activeCategory = null, searching = true, suggestions = emptyList())
        searchJob = viewModelScope.launch {
            delay(70)
            val results = withContext(Dispatchers.Default) { repository.search(trimmed) }
            val suggestions = if (results.isEmpty()) {
                withContext(Dispatchers.Default) { repository.suggestions(trimmed) }
            } else {
                emptyList()
            }
            if (ui.query == trimmed) {
                ui = ui.copy(results = results, searching = false, suggestions = suggestions)
            }
        }
    }

    fun clearQuery() {
        searchJob?.cancel()
        ui = ui.copy(query = "", results = emptyList(), activeCategory = null, searching = false, suggestions = emptyList())
    }

    fun browseCategory(category: String) {
        searchJob?.cancel()
        ui = ui.copy(
            query = "",
            activeCategory = category,
            results = repository.categoryEntries(category, 120),
            searching = false,
        )
    }

    fun clearCategory() {
        ui = ui.copy(activeCategory = null, results = if (ui.query.isBlank()) emptyList() else ui.results)
    }

    fun rememberSearch(query: String) {
        prefs.recordSearch(query)
        ui = ui.copy(recentSearches = prefs.recentSearches)
    }

    fun removeRecentSearch(query: String) {
        prefs.recentSearches = prefs.recentSearches.filter { it != query }
        ui = ui.copy(recentSearches = prefs.recentSearches)
    }

    fun openEntry(entry: Entry) {
        prefs.recordView(entry.id)
        if (ui.query.isNotBlank()) prefs.recordSearch(ui.query)
        historyIds = prefs.history
        ui = ui.copy(recentSearches = prefs.recentSearches)
        if (autoSpeak) speaker.speak(entry.english)
    }

    fun toggleFavorite(entryId: String) {
        favoriteIds = prefs.toggleFavorite(entryId)
    }

    fun isFavorite(entryId: String): Boolean = favoriteIds.contains(entryId)

    fun savedEntries(): List<Entry> = repository.entries(favoriteIds.toList())
    fun historyEntries(): List<Entry> = repository.entries(historyIds)

    fun updateThemeMode(value: ThemeMode) {
        themeMode = value
        prefs.themeMode = value.key
    }

    fun updateAutoSpeak(value: Boolean) {
        autoSpeak = value
        prefs.autoSpeak = value
    }

    fun updateDisplayScale(value: Float) {
        displayScale = value
        prefs.displayScale = value
    }

    fun updateSpeechRate(value: Float) {
        speechRate = value
        prefs.speechRate = value
        speaker.speechRate = value
    }

    fun speakEnglish(text: String): Boolean = speaker.speak(text)

    fun nextQuiz() {
        quiz = repository.randomQuiz()
    }

    fun refreshFlashcards() {
        flashcards = repository.randomEntries(16)
    }

    fun clearLearningData() {
        prefs.clearLearningData()
        favoriteIds = prefs.favorites
        historyIds = prefs.history
        ui = ui.copy(recentSearches = prefs.recentSearches)
    }

    fun clearHistory() {
        prefs.history = emptyList()
        historyIds = emptyList()
    }

    fun entryById(id: String?): Entry? = repository.entry(id)

    override fun onCleared() {
        speaker.shutdown()
    }
}
