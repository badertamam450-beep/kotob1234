package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookRepository
import com.example.model.Book
import com.example.ui.components.BismillahHeader
import com.example.ui.components.OrnateIslamicDivider
import com.example.ui.theme.CherryBlossomPink
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HydrangeaBlue
import com.example.ui.theme.ParchmentCream
import com.example.viewmodel.AppScreen
import com.example.viewmodel.NafahatUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: NafahatUiState,
    onOpenBook: (String, Int) -> Unit,
    onNavigateTo: (AppScreen) -> Unit
) {
    val books = BookRepository.getAllBooks()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "نفحات قرآنية",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "الدكتور مالك عبدالرحمن الرميمة",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldLight
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onNavigateTo(AppScreen.SEARCH) },
                        modifier = Modifier.testTag("search_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "بحث",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { onNavigateTo(AppScreen.BOOKMARKS) },
                        modifier = Modifier.testTag("bookmarks_icon_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.bookmarks.isNotEmpty()) {
                                    Badge(containerColor = GoldPrimary) {
                                        Text(text = "${uiState.bookmarks.size}", color = EmeraldDark)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "المحفوظات",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = EmeraldPrimary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bismillah Header
            item {
                BismillahHeader(textColor = EmeraldPrimary)
            }

            // Quick Access Hub (Tasbeeh, Duas, Author)
            item {
                QuickActionCardsRow(onNavigateTo = onNavigateTo)
            }

            // Section Title: The Books
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📖 مكتبة النفحات الإيمانية",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "كتابان قيّمان",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // List of Books
            items(books) { book ->
                val isIkhlas = book.id == "ikhlas"
                BookCoverCard(
                    book = book,
                    isIkhlas = isIkhlas,
                    onOpenBook = { onOpenBook(book.id, 0) },
                    onContinue = {
                        val pageIdx = if (uiState.lastReadBookId == book.id) uiState.lastReadPageIndex else 0
                        onOpenBook(book.id, pageIdx)
                    }
                )
            }

            // Daily Reflection / Nafaha of the Day
            item {
                DailyReflectionCard(
                    onReadIkhlas = { onOpenBook("ikhlas", 1) },
                    onReadKursi = { onOpenBook("kursi", 2) }
                )
            }

            // Author & Sadqah Jariyah Banner
            item {
                DedicationBannerCard(onNavigateTo = onNavigateTo)
            }

            item {
                OrnateIslamicDivider()
            }
        }
    }
}

@Composable
fun QuickActionCardsRow(
    onNavigateTo: (AppScreen) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionTile(
            title = "المسبحة",
            subtitle = "أذكار وورد",
            icon = Icons.Default.AutoStories,
            accentColor = EmeraldPrimary,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateTo(AppScreen.TASBEEH) },
            testTag = "quick_tasbeeh_tile"
        )

        QuickActionTile(
            title = "الأدعية والختام",
            subtitle = "صدقة جارية",
            icon = Icons.Default.Favorite,
            accentColor = GoldDark,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateTo(AppScreen.DUA_AUTHOR) },
            testTag = "quick_dua_tile"
        )

        QuickActionTile(
            title = "البحث",
            subtitle = "في النصوص",
            icon = Icons.Default.Search,
            accentColor = CherryBlossomPink,
            modifier = Modifier.weight(1f),
            onClick = { onNavigateTo(AppScreen.SEARCH) },
            testTag = "quick_search_tile"
        )
    }
}

@Composable
fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun BookCoverCard(
    book: Book,
    isIkhlas: Boolean,
    onOpenBook: () -> Unit,
    onContinue: () -> Unit
) {
    val accentColor = if (isIkhlas) CherryBlossomPink else HydrangeaBlue
    val badgeBg = if (isIkhlas) Color(0xFFFFF8E1) else Color(0xFFE8F5E9)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenBook() }
            .testTag("book_card_${book.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Book Banner Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = book.bannerDrawableId),
                    contentDescription = book.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Overlay gradient for contrast
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                            )
                        )
                )

                // Book Title overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = book.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldLight,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Page count badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(EmeraldDark.copy(alpha = 0.85f))
                        .border(1.dp, GoldLight, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${book.pages.size} صفحات وتأملات",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldLight
                    )
                }
            }

            // Description & Author
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = book.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Author & completion info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "✍️ " + book.author,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldPrimary
                    )

                    Text(
                        text = "📅 " + book.completionInfo.take(25),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenBook,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("read_button_${book.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "قراءة",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "ابدأ القراءة", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onContinue,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("continue_button_${book.id}"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary)
                    ) {
                        Text(text = "متابعة القراءة", color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun DailyReflectionCard(
    onReadIkhlas: () -> Unit,
    onReadKursi: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ParchmentCream),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GoldDark,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "نفحة وتأمل إيماني",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDark
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "«إقرار المؤمن بوحدانية الله هي قول باللسان، وعقيدة بالقلب، وانعكاس بالجوارح؛ أن كل ما يُدار وكل ما يحدث هو تحت مدبر واحد حي لا يموت، باقٍ لا يفنى، أمره بين كافٍ ونون.»",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2C3E35),
                lineHeight = 24.sp,
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "— من كتاب نفحات من سورة الإخلاص للدكتور مالك عبدالرحمن الرميمة",
                style = MaterialTheme.typography.labelMedium,
                color = GoldDark,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun DedicationBannerCard(
    onNavigateTo: (AppScreen) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onNavigateTo(AppScreen.DUA_AUTHOR) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = EmeraldDark
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary.copy(alpha = 0.2f))
                    .border(1.dp, GoldLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "عن المؤلف والإهداء المبارك",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "صدقة جارية لوجه الوالد عبدالرحمن رحمه الله تعالى",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldLight,
                    fontSize = 12.sp
                )
            }

            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}
