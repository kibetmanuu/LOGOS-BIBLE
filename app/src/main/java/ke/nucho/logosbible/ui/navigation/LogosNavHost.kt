package ke.nucho.logosbible.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ke.nucho.logosbible.data.model.Translation
import ke.nucho.logosbible.ui.screens.AudioScreen
import ke.nucho.logosbible.ui.screens.BookmarksScreen
import ke.nucho.logosbible.ui.screens.BooksScreen
import ke.nucho.logosbible.ui.screens.ChapterSelectScreen
import ke.nucho.logosbible.ui.screens.HomeScreen
import ke.nucho.logosbible.ui.screens.ReaderScreen
import ke.nucho.logosbible.ui.screens.SearchScreen
import ke.nucho.logosbible.ui.screens.SettingsScreen
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory

@Composable
fun LogosNavHost(
    navController: NavHostController,
    factory: ViewModelFactory,
    selectedTranslation: Translation,
    onTranslationChange: (Translation) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit
) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Home.route
    ) {

        // ── Home ──────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                navController       = navController,
                selectedTranslation = selectedTranslation,
                onTranslationChange = onTranslationChange,
                isDarkMode          = isDarkMode,
                onToggleDarkMode    = onToggleDarkMode
            )
        }

        // ── Books ─────────────────────────────────────
        composable(Screen.Books.route) {
            BooksScreen(
                navController       = navController,
                factory             = factory,
                selectedTranslation = selectedTranslation
            )
        }

        // ── Chapter selector ──────────────────────────
        composable(
            route = Screen.Chapter.route,
            arguments = listOf(
                navArgument("bookId")   { type = NavType.StringType },
                navArgument("bookName") { type = NavType.StringType },
                navArgument("bibleId")  { type = NavType.StringType }
            )
        ) { backStack ->
            ChapterSelectScreen(
                navController = navController,
                bookId   = backStack.arguments?.getString("bookId")   ?: "",
                bookName = backStack.arguments?.getString("bookName") ?: "",
                bibleId  = backStack.arguments?.getString("bibleId")  ?: ""
            )
        }

        // ── Reader ────────────────────────────────────
        composable(
            route = Screen.Reader.route,
            arguments = listOf(
                navArgument("chapterId")  { type = NavType.StringType },
                navArgument("bookName")   { type = NavType.StringType },
                navArgument("chapterNum") { type = NavType.IntType    },
                navArgument("bibleId")    { type = NavType.StringType }
            )
        ) { backStack ->
            ReaderScreen(
                navController = navController,
                factory       = factory,
                chapterId  = backStack.arguments?.getString("chapterId")  ?: "",
                bookName   = backStack.arguments?.getString("bookName")   ?: "",
                chapterNum = backStack.arguments?.getInt("chapterNum")    ?: 1,
                bibleId    = backStack.arguments?.getString("bibleId")    ?: "",
                fontSize   = fontSize
            )
        }

        // ── Audio player (TTS) ────────────────────────
        composable(
            route = Screen.Audio.route,
            arguments = listOf(
                navArgument("chapterId")  { type = NavType.StringType },
                navArgument("bookName")   { type = NavType.StringType },
                navArgument("chapterNum") { type = NavType.IntType    },
                navArgument("bibleId")    { type = NavType.StringType }
            )
        ) { backStack ->
            AudioScreen(
                navController = navController,
                factory       = factory,
                chapterId  = backStack.arguments?.getString("chapterId")  ?: "",
                bookName   = backStack.arguments?.getString("bookName")   ?: "",
                chapterNum = backStack.arguments?.getInt("chapterNum")    ?: 1,
                bibleId    = backStack.arguments?.getString("bibleId")    ?: ""
            )
        }

        // ── Search ────────────────────────────────────
        composable(Screen.Search.route) {
            SearchScreen(
                navController       = navController,
                factory             = factory,
                selectedTranslation = selectedTranslation
            )
        }

        // ── Bookmarks ─────────────────────────────────
        composable(Screen.Bookmarks.route) {
            BookmarksScreen(
                navController = navController,
                factory       = factory
            )
        }

        // ── Settings ──────────────────────────────────
        composable(Screen.Settings.route) {
            SettingsScreen(
                navController       = navController,
                isDarkMode          = isDarkMode,
                onToggleDarkMode    = onToggleDarkMode,
                selectedTranslation = selectedTranslation,
                onTranslationChange = onTranslationChange,
                fontSize            = fontSize,
                onFontSizeChange    = onFontSizeChange
            )
        }
    }
}