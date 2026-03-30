package ke.nucho.logosbible.ui.navigation

sealed class Screen(val route: String) {
    object Home      : Screen("home")
    object Books     : Screen("books")
    object Search    : Screen("search")
    object Bookmarks : Screen("bookmarks")
    object Settings  : Screen("settings")

    object Chapter : Screen("chapter/{bookId}/{bookName}/{bibleId}") {
        fun createRoute(bookId: String, bookName: String, bibleId: String) =
            "chapter/$bookId/$bookName/$bibleId"
    }

    object Reader : Screen("reader/{chapterId}/{bookName}/{chapterNum}/{bibleId}") {
        fun createRoute(
            chapterId: String,
            bookName: String,
            chapterNum: Int,
            bibleId: String
        ) = "reader/$chapterId/$bookName/$chapterNum/$bibleId"
    }

    object Audio : Screen("audio/{chapterId}/{bookName}/{chapterNum}/{bibleId}") {
        fun createRoute(
            chapterId: String,
            bookName: String,
            chapterNum: Int,
            bibleId: String
        ) = "audio/$chapterId/$bookName/$chapterNum/$bibleId"
    }
}

sealed class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: String
) {
    object Home      : BottomNavItem(Screen.Home,      "Home",      "🏠")
    object Books     : BottomNavItem(Screen.Books,     "Books",     "📖")
    object Search    : BottomNavItem(Screen.Search,    "Search",    "🔍")
    object Bookmarks : BottomNavItem(Screen.Bookmarks, "Bookmarks", "🔖")
}