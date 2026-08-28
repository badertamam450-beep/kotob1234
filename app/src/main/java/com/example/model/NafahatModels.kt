package com.example.model

data class Book(
    val id: String,
    val title: String,
    val subtitle: String,
    val author: String,
    val bannerDrawableId: Int,
    val description: String,
    val completionInfo: String,
    val pages: List<BookPage>,
    val specialDua: String
)

data class BookPage(
    val id: String,
    val bookId: String,
    val pageNumber: Int,
    val title: String,
    val ayahHeader: String,
    val fullContent: String,
    val keyTakeaways: List<String> = emptyList(),
    val pageThemeName: String = ""
)

data class Bookmark(
    val pageId: String,
    val bookId: String,
    val title: String,
    val previewText: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class TasbeehDhikr(
    val id: String,
    val title: String,
    val arabicText: String,
    val virtue: String,
    val defaultTarget: Int = 33,
    var currentCount: Int = 0
)

enum class ReadingBackground {
    LIGHT, SEPIA, DARK, EMERALD
}
