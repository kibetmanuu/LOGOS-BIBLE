package ke.nucho.logosbible.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ke.nucho.logosbible.data.model.Translation
import ke.nucho.logosbible.data.remote.dto.BookDto
import ke.nucho.logosbible.ui.navigation.LogosBottomBar
import ke.nucho.logosbible.ui.navigation.Screen
import ke.nucho.logosbible.ui.viewmodel.BooksViewModel
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory

private val otBooks = setOf(
    "GEN","EXO","LEV","NUM","DEU","JOS","JDG","RUT","1SA","2SA",
    "1KI","2KI","1CH","2CH","EZR","NEH","EST","JOB","PSA","PRO",
    "ECC","SNG","ISA","JER","LAM","EZK","DAN","HOS","JOL","AMO",
    "OBA","JON","MIC","NAM","HAB","ZEP","HAG","ZEC","MAL"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    navController: NavController,
    factory: ViewModelFactory,
    selectedTranslation: Translation
) {
    val gold        = Color(0xFFC9A84C)
    val bgDark      = Color(0xFF0D0B08)
    val bg2         = Color(0xFF13110D)
    val bg3         = Color(0xFF1C1912)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted   = Color(0xFF5A5244)
    val borderColor = Color(0xFF2A2520)

    // ✅ Always pass factory so ViewModel is correctly scoped
    val viewModel: BooksViewModel = viewModel(factory = factory)
    val books     by viewModel.books.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error     by viewModel.error.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedTranslation.id) {
        viewModel.loadBooks(selectedTranslation.id)
    }

    val otList      = books.filter {  otBooks.contains(it.id) }
    val ntList      = books.filter { !otBooks.contains(it.id) }
    val displayList = if (selectedTab == 0) otList else ntList

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "✝  BOOKS OF THE BIBLE",
                        fontFamily    = FontFamily.Serif,
                        fontWeight    = FontWeight.Bold,
                        fontSize      = 16.sp,
                        color         = gold,
                        letterSpacing = 2.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        },
        bottomBar = {
            LogosBottomBar(navController = navController, currentRoute = Screen.Books.route)
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // ── Testament Tabs ────────────────────────
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor   = bg2,
                contentColor     = gold,
                indicator        = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color    = gold
                    )
                }
            ) {
                listOf("Old Testament", "New Testament").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick  = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontFamily = FontFamily.Serif,
                                fontSize   = 13.sp,
                                color      = if (selectedTab == index) gold else textMuted
                            )
                        }
                    )
                }
            }

            // ── Content ───────────────────────────────
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = gold)
                            Spacer(Modifier.height(12.dp))
                            Text("Loading books...", color = textMuted, fontFamily = FontFamily.Serif)
                        }
                    }
                }
                error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Text("📖", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Could not load books.\nCheck your internet connection.",
                                color      = textMuted,
                                fontFamily = FontFamily.Serif,
                                fontSize   = 15.sp,
                                textAlign  = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadBooks(selectedTranslation.id) },
                                colors  = ButtonDefaults.buttonColors(containerColor = gold)
                            ) { Text("Retry", color = bgDark) }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier       = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayList) { book ->
                            BookListItem(
                                book      = book,
                                gold      = gold,
                                bg3       = bg3,
                                textPrimary = textPrimary,
                                textMuted = textMuted,
                                borderColor = borderColor,
                                testament = if (selectedTab == 0) "Old Testament" else "New Testament",
                                onClick   = {
                                    navController.navigate(
                                        Screen.Chapter.createRoute(
                                            book.id, book.name, selectedTranslation.id
                                        )
                                    )
                                }
                            )
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookListItem(
    book: BookDto,
    gold: Color,
    bg3: Color,
    textPrimary: Color,
    textMuted: Color,
    borderColor: Color,
    testament: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = bg3),
        border   = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint     = gold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    book.name,
                    fontFamily = FontFamily.Serif,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color      = textPrimary
                )
                Text(testament, fontSize = 11.sp, color = textMuted)
            }
            Text("›", fontSize = 22.sp, color = gold)
        }
    }
}