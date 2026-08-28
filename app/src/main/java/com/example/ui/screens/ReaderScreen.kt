package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.model.BookPage
import com.example.model.ReadingBackground
import com.example.ui.components.BismillahHeader
import com.example.ui.components.BookAyahFrame
import com.example.ui.components.OrnateIslamicDivider
import com.example.ui.components.ReadingSettingsBottomSheet
import com.example.ui.theme.CherryBlossomPink
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HydrangeaBlue
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.SepiaText
import com.example.ui.theme.SepiaWarm
import com.example.viewmodel.NafahatUiState
import com.example.viewmodel.NafahatViewModel
import com.example.viewmodel.ReadingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    uiState: NafahatUiState,
    viewModel: NafahatViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val book = viewModel.getSelectedBook() ?: return
    val currentPage = book.pages.getOrNull(uiState.selectedPageIndex) ?: book.pages.first()
    val isIkhlas = book.id == "ikhlas"
    val isBookmarked = viewModel.isBookmarked(currentPage.id)

    var showSettingsSheet by remember { mutableStateOf(false) }

    // Define background colors based on user setting
    val (bgColor, cardColor, textColor, titleColor) = when (uiState.readingBackground) {
        ReadingBackground.LIGHT -> Quad(Color(0xFFFBF9F5), Color.White, Color(0xFF1E2D27), EmeraldDark)
        ReadingBackground.SEPIA -> Quad(Color(0xFFF1E6D0), SepiaWarm, SepiaText, Color(0xFF5D4037))
        ReadingBackground.EMERALD -> Quad(Color(0xFF092019), EmeraldDark, Color(0xFFE0EFEA), GoldLight)
        ReadingBackground.DARK -> Quad(Color(0xFF121212), Color(0xFF1E1E1E), Color(0xFFE2E2E2), GoldLight)
    }

    if (showSettingsSheet) {
        ReadingSettingsBottomSheet(
            onDismiss = { showSettingsSheet = false },
            fontSizeMultiplier = uiState.fontSizeMultiplier,
            onIncreaseFont = { viewModel.increaseFontSize() },
            onDecreaseFont = { viewModel.decreaseFontSize() },
            onResetFont = { viewModel.resetFontSize() },
            currentBg = uiState.readingBackground,
            onSelectBg = { viewModel.setReadingBackground(it) }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "صفحة ${uiState.selectedPageIndex + 1} من ${book.pages.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Audio Speech Button
                    IconButton(
                        onClick = { viewModel.speakCurrentPage() },
                        modifier = Modifier.testTag("reader_tts_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isTtsSpeaking) Icons.Default.Pause else Icons.Default.VolumeUp,
                            contentDescription = "استماع صوتي",
                            tint = if (uiState.isTtsSpeaking) GoldLight else Color.White
                        )
                    }

                    // Bookmark toggle
                    IconButton(
                        onClick = {
                            viewModel.toggleBookmark(currentPage)
                            val msg = if (isBookmarked) "تمت إزالة العلامة المرجعية" else "تم حفظ الصفحة في العلامات المرجعية"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("reader_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "حفظ",
                            tint = if (isBookmarked) GoldLight else Color.White
                        )
                    }

                    // Settings
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = "إعدادات القراءة",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = EmeraldPrimary
                )
            )
        },
        bottomBar = {
            // Reader Navigation Bar
            Surface(
                color = EmeraldDark,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Previous Page Button
                    IconButton(
                        onClick = { viewModel.previousPage() },
                        enabled = uiState.selectedPageIndex > 0,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (uiState.selectedPageIndex > 0) EmeraldMedium else Color.White.copy(alpha = 0.1f)
                            )
                            .testTag("reader_prev_page_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الصفحة السابقة",
                            tint = if (uiState.selectedPageIndex > 0) Color.White else Color.Gray
                        )
                    }

                    // Share & Copy quick actions
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("نفحات", "${currentPage.ayahHeader}\n\n${currentPage.fullContent}\n\n— كتاب ${book.title} للدكتور مالك عبدالرحمن الرميمة")
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "تم نسخ نص الصفحة بنجاح", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .testTag("reader_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "نسخ",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "📖 ${currentPage.ayahHeader}\n\n${currentPage.fullContent}\n\n✨ من كتاب «${book.title}» للدكتور مالك عبدالرحمن الرميمة"
                                    )
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "مشاركة النفحة الإيمانية")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .testTag("reader_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "مشاركة",
                                tint = GoldLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Next Page Button
                    IconButton(
                        onClick = { viewModel.nextPage() },
                        enabled = uiState.selectedPageIndex < book.pages.lastIndex,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (uiState.selectedPageIndex < book.pages.lastIndex) GoldPrimary else Color.White.copy(alpha = 0.1f)
                            )
                            .testTag("reader_next_page_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "الصفحة التالية",
                            tint = if (uiState.selectedPageIndex < book.pages.lastIndex) EmeraldDark else Color.Gray
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(innerPadding)
        ) {
            // Horizontal Page Selector Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldDark.copy(alpha = 0.05f))
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(book.pages) { index, page ->
                    val isSelected = index == uiState.selectedPageIndex
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setPageIndex(index) },
                        label = {
                            Text(
                                text = "ص ${index + 1}: ${page.title}",
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = cardColor,
                            labelColor = textColor
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldPrimary else Color.Gray.copy(alpha = 0.2f)
                        )
                    )
                }
            }

            // Animated page content
            AnimatedContent(
                targetState = uiState.selectedPageIndex,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> width } + fadeOut()
                    } else {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    }
                },
                label = "page_transition"
            ) { pageIdx ->
                val page = book.pages.getOrNull(pageIdx) ?: return@AnimatedContent
                PageReaderContent(
                    book = book,
                    page = page,
                    fontSizeMultiplier = uiState.fontSizeMultiplier,
                    isIkhlas = isIkhlas,
                    cardColor = cardColor,
                    textColor = textColor,
                    titleColor = titleColor
                )
            }
        }
    }
}

@Composable
fun PageReaderContent(
    book: Book,
    page: BookPage,
    fontSizeMultiplier: Float,
    isIkhlas: Boolean,
    cardColor: Color,
    textColor: Color,
    titleColor: Color
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Authentic Book Decorative Red Frame for the Ayah
        BookAyahFrame(
            ayahText = page.ayahHeader,
            isIkhlasBook = isIkhlas
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Main Page Reflection Card (mimicking the original book page)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(3.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            border = BorderStroke(
                1.5.dp,
                if (isIkhlas) Color(0xFFD32F2F).copy(alpha = 0.3f) else HydrangeaBlue.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Page Header / Theme name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📖 " + (if (page.pageThemeName.isNotBlank()) page.pageThemeName else page.title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "صفحة ${page.pageNumber}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Full Reflection text with custom font scaling
                Text(
                    text = page.fullContent,
                    color = textColor,
                    fontSize = (17 * fontSizeMultiplier).sp,
                    lineHeight = (28 * fontSizeMultiplier).sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Start
                )

                // Key takeaways if available
                if (page.keyTakeaways.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    OrnateIslamicDivider(color = GoldPrimary.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "✨ فوائد وفيوضات مستفادة:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        fontSize = (15 * fontSizeMultiplier).sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    page.keyTakeaways.forEach { takeaway ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = (18 * fontSizeMultiplier).sp
                            )
                            Text(
                                text = takeaway,
                                color = textColor,
                                fontSize = (15 * fontSizeMultiplier).sp,
                                lineHeight = (22 * fontSizeMultiplier).sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Book author footnote (as written in the PDF)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldPrimary.copy(alpha = 0.06f))
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${book.title} — ${book.author}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
