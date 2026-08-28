package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DuaAndAuthorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.NafahatViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NafahatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Ensure right-to-left layout for Arabic literature
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        NafahatApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun NafahatApp(viewModel: NafahatViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    // Handle system back press
    BackHandler(enabled = uiState.currentScreen != AppScreen.HOME) {
        viewModel.navigateTo(AppScreen.HOME)
    }

    when (uiState.currentScreen) {
        AppScreen.HOME -> {
            HomeScreen(
                uiState = uiState,
                onOpenBook = { bookId, pageIndex ->
                    viewModel.openBook(bookId, pageIndex)
                },
                onNavigateTo = { screen ->
                    viewModel.navigateTo(screen)
                }
            )
        }

        AppScreen.READER -> {
            ReaderScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBack = { viewModel.navigateTo(AppScreen.HOME) }
            )
        }

        AppScreen.TASBEEH -> {
            TasbeehScreen(
                uiState = uiState,
                viewModel = viewModel,
                onBack = { viewModel.navigateTo(AppScreen.HOME) }
            )
        }

        AppScreen.DUA_AUTHOR -> {
            DuaAndAuthorScreen(
                onBack = { viewModel.navigateTo(AppScreen.HOME) }
            )
        }

        AppScreen.SEARCH -> {
            SearchScreen(
                uiState = uiState,
                viewModel = viewModel,
                onSelectResult = { bookId, pageIndex ->
                    viewModel.openBook(bookId, pageIndex)
                },
                onBack = { viewModel.navigateTo(AppScreen.HOME) }
            )
        }

        AppScreen.BOOKMARKS -> {
            BookmarksScreen(
                uiState = uiState,
                viewModel = viewModel,
                onSelectBookmark = { bookId, pageIndex ->
                    viewModel.openBook(bookId, pageIndex)
                },
                onBack = { viewModel.navigateTo(AppScreen.HOME) }
            )
        }
    }
}
