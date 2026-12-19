package com.zemen.lexicon

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zemen.lexicon.data.AmharicText
import com.zemen.lexicon.data.CategoryInfo
import com.zemen.lexicon.data.DictionaryRepository
import com.zemen.lexicon.data.DictionaryUpdater
import com.zemen.lexicon.data.Entry
import com.zemen.lexicon.data.OnlineLookup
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
    val onlineSearching: Boolean = false,
    val onlineMessage: String? = null,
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
    // Queries already sent to Wiktionary automatically, so typing back and
    // forth does not hit the network again for the same word.
    private val autoLookedUp = HashSet<String>()

    var updateStatus by mutableStateOf<String?>(null)
        private set
    var updatingDictionary by mutableStateOf(false)
        private set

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
                // Quiz and flashcards scan the whole lexicon; keep them off the
                // main thread so the first frame after loading is not delayed.
                val (newQuiz, newFlashcards) = withContext(Dispatchers.Default) {
                    repository.randomQuiz() to repository.randomEntries(16)
                }
                Log.i("ZemenLoad", "Lexicon ready in ${(System.nanoTime() - startedAt) / 1_000_000} ms")
                ui = ui.copy(
                    loading = false,
                    totalEntries = repository.totalEntries,
                    totalSenses = repository.totalSenses,
                    recentSearches = prefs.recentSearches,
                    error = null,
                )
                quiz = newQuiz
                flashcards = newFlashcards
                // Warm the search index in the background so the first query
                // does not pay for it.
                viewModelScope.launch(Dispatchers.Default) { repository.warmIndex() }
                autoCheckForUpdates()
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
            ui = ui.copy(query = trimmed, results = emptyList(), activeCategory = null, searching = false, suggestions = emptyList(), onlineMessage = null)
            return
        }
        ui = ui.copy(query = trimmed, activeCategory = null, searching = true, suggestions = emptyList(), onlineMessage = null)
        searchJob = viewModelScope.launch {
            delay(70)
            val results = withContext(Dispatchers.Default) { repository.search(trimmed, limit = 3) }
            val suggestions = if (results.isEmpty()) {
                withContext(Dispatchers.Default) { repository.suggestions(trimmed) }
            } else {
                emptyList()
            }
            if (ui.query != trimmed) return@launch
            ui = ui.copy(results = results, searching = false, suggestions = suggestions)
            // Missing word while online: fetch it from Wiktionary and add it
            // to the local dictionary automatically.
            if (results.isEmpty() && trimmed.length >= 2 && isOnline() && rememberAutoQuery(trimmed)) {
                delay(600)
                if (ui.query == trimmed) lookupOnline(trimmed)
            }
        }
    }

    private fun rememberAutoQuery(query: String): Boolean {
        if (autoLookedUp.size > 200) autoLookedUp.clear()
        return autoLookedUp.add(query)
    }

    fun clearQuery() {
        searchJob?.cancel()
        ui = ui.copy(query = "", results = emptyList(), activeCategory = null, searching = false, suggestions = emptyList(), onlineMessage = null)
    }

    /** True when the phone currently has a network with internet access. */
    fun isOnline(): Boolean {
        val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Fetches the current query from Wiktionary and adds it to the local
     * dictionary. Missing words are also fetched automatically while typing
     * online; this is the explicit button for the same action.
     */
    fun searchOnline() {
        val query = ui.query.trim()
        if (query.isEmpty() || ui.onlineSearching) return
        if (!isOnline()) {
            ui = ui.copy(onlineMessage = "No internet connection.")
            return
        }
        viewModelScope.launch { lookupOnline(query) }
    }

    private suspend fun lookupOnline(query: String) {
        ui = ui.copy(onlineSearching = true, onlineMessage = null)
        val amharic = AmharicText.isAmharic(query)
        val found = withContext(Dispatchers.IO) { OnlineLookup.lookup(query, amharic) }
        if (found.isEmpty()) {
            if (ui.query == query) ui = ui.copy(onlineSearching = false, onlineMessage = "Nothing found online for “$query”.")
            return
        }
        val added = repository.addOnlineEntries(found)
        val results = withContext(Dispatchers.Default) { repository.search(query, limit = 3) }
        if (ui.query == query) {
            ui = ui.copy(
                onlineSearching = false,
                onlineMessage = if (added > 0) {
                    "Added $added word${if (added == 1) "" else "s"} from Wiktionary."
                } else {
                    "Already in the dictionary."
                },
                results = results,
                suggestions = emptyList(),
            )
        }
    }

    /** Checks GitHub for a newer dictionary in the background once a day. */
    private fun autoCheckForUpdates() {
        val day = 24 * 60 * 60 * 1000L
        if (System.currentTimeMillis() - prefs.dictionaryCheckedAt < day) return
        if (!isOnline()) return
        checkForUpdates(manual = false)
    }

    /** Downloads the dictionary from GitHub when it changed there. */
    fun checkForUpdates(manual: Boolean = true) {
        if (updatingDictionary) return
        if (!isOnline()) {
            if (manual) updateStatus = "No internet connection."
            return
        }
        updatingDictionary = true
        if (manual) updateStatus = "Checking GitHub…"
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { DictionaryUpdater.check(getApplication(), prefs) }
            prefs.dictionaryCheckedAt = System.currentTimeMillis()
            when (result) {
                is DictionaryUpdater.Result.Updated -> {
                    withContext(Dispatchers.IO) { repository.reload() }
                    ui = ui.copy(totalEntries = repository.totalEntries, totalSenses = repository.totalSenses)
                    val query = ui.query.trim()
                    if (query.isNotEmpty()) {
                        val results = withContext(Dispatchers.Default) { repository.search(query, limit = 3) }
                        ui = ui.copy(results = results)
                    }
                    updateStatus = "Updated: ${result.count} words (${result.version})."
                }
                is DictionaryUpdater.Result.UpToDate -> updateStatus = "Dictionary is up to date."
                is DictionaryUpdater.Result.Failed -> updateStatus = result.message
            }
            updatingDictionary = false
        }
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
