package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookRepository
import com.example.model.Book
import com.example.model.BookPage
import com.example.model.Bookmark
import com.example.model.ReadingBackground
import com.example.model.TasbeehDhikr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppScreen {
    HOME,
    READER,
    TASBEEH,
    DUA_AUTHOR,
    BOOKMARKS,
    SEARCH
}

enum class ReadingMode {
    PAGE_BY_PAGE,
    CONTINUOUS
}

data class SearchResult(
    val book: Book,
    val page: BookPage,
    val matchingSnippet: String
)

data class NafahatUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val selectedBookId: String = "ikhlas",
    val selectedPageIndex: Int = 0,
    val readingMode: ReadingMode = ReadingMode.PAGE_BY_PAGE,
    val readingBackground: ReadingBackground = ReadingBackground.LIGHT,
    val fontSizeMultiplier: Float = 1.0f,
    val isTtsSpeaking: Boolean = false,
    val ttsSpeed: Float = 0.9f,
    val isTtsAvailable: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val bookmarks: List<Bookmark> = emptyList(),
    val tasbeehDhikrs: List<TasbeehDhikr> = BookRepository.defaultDhikrs,
    val selectedDhikrIndex: Int = 0,
    val isVibrationEnabled: Boolean = true,
    val totalTasbeehCount: Int = 0,
    val lastReadBookId: String = "ikhlas",
    val lastReadPageIndex: Int = 0,
    val showShareDialog: Boolean = false,
    val shareText: String = ""
)

class NafahatViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val _uiState = MutableStateFlow(NafahatUiState())
    val uiState: StateFlow<NafahatUiState> = _uiState.asStateFlow()

    private var textToSpeech: TextToSpeech? = null
    private val appContext = application.applicationContext

    init {
        initTts()
        loadPreferences()
    }

    private fun initTts() {
        try {
            textToSpeech = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale("ar"))
            val isAvailable = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            _uiState.update { it.copy(isTtsAvailable = isAvailable) }

            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _uiState.update { it.copy(isTtsSpeaking = true) }
                }

                override fun onDone(utteranceId: String?) {
                    _uiState.update { it.copy(isTtsSpeaking = false) }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _uiState.update { it.copy(isTtsSpeaking = false) }
                }
            })
        }
    }

    private fun loadPreferences() {
        val prefs = appContext.getSharedPreferences("nafahat_prefs", Context.MODE_PRIVATE)
        val lastBook = prefs.getString("last_book", "ikhlas") ?: "ikhlas"
        val lastPage = prefs.getInt("last_page", 0)
        val totalCount = prefs.getInt("total_tasbeeh", 0)
        val fontSize = prefs.getFloat("font_size", 1.0f)
        val bgOrdinal = prefs.getInt("reading_bg", ReadingBackground.LIGHT.ordinal)
        val bg = ReadingBackground.values().getOrElse(bgOrdinal) { ReadingBackground.LIGHT }

        _uiState.update {
            it.copy(
                lastReadBookId = lastBook,
                lastReadPageIndex = lastPage,
                totalTasbeehCount = totalCount,
                fontSizeMultiplier = fontSize,
                readingBackground = bg
            )
        }
    }

    private fun savePreferences() {
        val prefs = appContext.getSharedPreferences("nafahat_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("last_book", _uiState.value.selectedBookId)
            .putInt("last_page", _uiState.value.selectedPageIndex)
            .putInt("total_tasbeeh", _uiState.value.totalTasbeehCount)
            .putFloat("font_size", _uiState.value.fontSizeMultiplier)
            .putInt("reading_bg", _uiState.value.readingBackground.ordinal)
            .apply()
    }

    fun navigateTo(screen: AppScreen) {
        stopTts()
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun openBook(bookId: String, pageIndex: Int = 0) {
        stopTts()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.READER,
                selectedBookId = bookId,
                selectedPageIndex = pageIndex,
                lastReadBookId = bookId,
                lastReadPageIndex = pageIndex
            )
        }
        savePreferences()
    }

    fun setPageIndex(pageIndex: Int) {
        stopTts()
        val book = getSelectedBook()
        if (book != null && pageIndex in book.pages.indices) {
            _uiState.update {
                it.copy(
                    selectedPageIndex = pageIndex,
                    lastReadPageIndex = pageIndex
                )
            }
            savePreferences()
        }
    }

    fun nextPage() {
        val book = getSelectedBook() ?: return
        if (_uiState.value.selectedPageIndex < book.pages.lastIndex) {
            setPageIndex(_uiState.value.selectedPageIndex + 1)
        }
    }

    fun previousPage() {
        if (_uiState.value.selectedPageIndex > 0) {
            setPageIndex(_uiState.value.selectedPageIndex - 1)
        }
    }

    fun setReadingMode(mode: ReadingMode) {
        _uiState.update { it.copy(readingMode = mode) }
    }

    fun setReadingBackground(bg: ReadingBackground) {
        _uiState.update { it.copy(readingBackground = bg) }
        savePreferences()
    }

    fun increaseFontSize() {
        if (_uiState.value.fontSizeMultiplier < 1.45f) {
            _uiState.update { it.copy(fontSizeMultiplier = it.fontSizeMultiplier + 0.1f) }
            savePreferences()
        }
    }

    fun decreaseFontSize() {
        if (_uiState.value.fontSizeMultiplier > 0.8f) {
            _uiState.update { it.copy(fontSizeMultiplier = it.fontSizeMultiplier - 0.1f) }
            savePreferences()
        }
    }

    fun resetFontSize() {
        _uiState.update { it.copy(fontSizeMultiplier = 1.0f) }
        savePreferences()
    }

    fun toggleBookmark(page: BookPage) {
        val currentBookmarks = _uiState.value.bookmarks.toMutableList()
        val existing = currentBookmarks.find { it.pageId == page.id }
        if (existing != null) {
            currentBookmarks.remove(existing)
        } else {
            currentBookmarks.add(
                Bookmark(
                    pageId = page.id,
                    bookId = page.bookId,
                    title = page.title,
                    previewText = page.fullContent.take(120) + "..."
                )
            )
        }
        _uiState.update { it.copy(bookmarks = currentBookmarks) }
    }

    fun isBookmarked(pageId: String): Boolean {
        return _uiState.value.bookmarks.any { it.pageId == pageId }
    }

    fun speakCurrentPage() {
        if (_uiState.value.isTtsSpeaking) {
            stopTts()
            return
        }

        val book = getSelectedBook() ?: return
        val page = book.pages.getOrNull(_uiState.value.selectedPageIndex) ?: return
        val textToRead = "${page.ayahHeader}. ${page.fullContent}"

        textToSpeech?.setSpeechRate(_uiState.value.ttsSpeed)
        textToSpeech?.speak(textToRead, TextToSpeech.QUEUE_FLUSH, null, "page_read_${page.id}")
        _uiState.update { it.copy(isTtsSpeaking = true) }
    }

    fun stopTts() {
        textToSpeech?.stop()
        _uiState.update { it.copy(isTtsSpeaking = false) }
    }

    // Tasbeeh functions
    fun selectDhikr(index: Int) {
        if (index in _uiState.value.tasbeehDhikrs.indices) {
            _uiState.update { it.copy(selectedDhikrIndex = index) }
        }
    }

    fun incrementTasbeeh() {
        vibratePhone()
        val dhikrs = _uiState.value.tasbeehDhikrs.mapIndexed { idx, item ->
            if (idx == _uiState.value.selectedDhikrIndex) {
                item.copy(currentCount = item.currentCount + 1)
            } else item
        }
        val newTotal = _uiState.value.totalTasbeehCount + 1
        _uiState.update {
            it.copy(
                tasbeehDhikrs = dhikrs,
                totalTasbeehCount = newTotal
            )
        }
        savePreferences()
    }

    fun resetCurrentTasbeeh() {
        val dhikrs = _uiState.value.tasbeehDhikrs.mapIndexed { idx, item ->
            if (idx == _uiState.value.selectedDhikrIndex) {
                item.copy(currentCount = 0)
            } else item
        }
        _uiState.update { it.copy(tasbeehDhikrs = dhikrs) }
    }

    fun toggleVibration() {
        _uiState.update { it.copy(isVibrationEnabled = !it.isVibrationEnabled) }
    }

    private fun vibratePhone() {
        if (!_uiState.value.isVibrationEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(35)
                }
            }
        } catch (e: Exception) {
            // Ignore vibration error on emulators/devices without vibrator
        }
    }

    // Search function
    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        performSearch(query)
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList()) }
            return
        }

        viewModelScope.launch {
            val results = mutableListOf<SearchResult>()
            val trimmed = query.trim()
            val allBooks = BookRepository.getAllBooks()

            for (book in allBooks) {
                for (page in book.pages) {
                    if (page.title.contains(trimmed, ignoreCase = true) ||
                        page.ayahHeader.contains(trimmed, ignoreCase = true) ||
                        page.fullContent.contains(trimmed, ignoreCase = true) ||
                        page.keyTakeaways.any { it.contains(trimmed, ignoreCase = true) }
                    ) {
                        val snippet = extractSnippet(page.fullContent, trimmed)
                        results.add(SearchResult(book, page, snippet))
                    }
                }
            }

            _uiState.update { it.copy(searchResults = results) }
        }
    }

    private fun extractSnippet(text: String, query: String): String {
        val index = text.indexOf(query, ignoreCase = true)
        return if (index >= 0) {
            val start = (index - 40).coerceAtLeast(0)
            val end = (index + query.length + 60).coerceAtMost(text.length)
            "..." + text.substring(start, end).replace("\n", " ") + "..."
        } else {
            text.take(100).replace("\n", " ") + "..."
        }
    }

    fun getSelectedBook(): Book? {
        return BookRepository.getBookById(_uiState.value.selectedBookId)
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}
