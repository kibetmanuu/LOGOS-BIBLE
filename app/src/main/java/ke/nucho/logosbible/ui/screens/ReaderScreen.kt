package ke.nucho.logosbible.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ke.nucho.logosbible.data.local.BookmarkEntity
import ke.nucho.logosbible.ui.navigation.Screen
import ke.nucho.logosbible.ui.viewmodel.BookmarkViewModel
import ke.nucho.logosbible.ui.viewmodel.ChapterViewModel
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory

// ── Verse parser ──────────────────────────────────────
private fun parseVerses(content: String): List<Pair<Int, String>> {
    val verses = mutableListOf<Pair<Int, String>>()

    // ✅ Fix 1 & 2: removed redundant escape chars \[ \] → use literal [ ]
    val bracketPattern = Regex(
        """[¶\s]*\[(\d+)]\s*(.+?)(?=\s*[¶\s]*\[\d+]|$)""",
        RegexOption.DOT_MATCHES_ALL
    )
    val matches = bracketPattern.findAll(content.trim()).toList()
    if (matches.isNotEmpty()) {
        matches.forEach { match ->
            val num  = match.groupValues[1].toIntOrNull() ?: return@forEach
            val text = match.groupValues[2].trim().replace(Regex("\\s+"), " ")
            if (text.isNotEmpty()) verses.add(Pair(num, text))
        }
        if (verses.isNotEmpty()) return verses
    }

    val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
    var verseNum = 0
    for (line in lines) {
        val lineMatch = Regex("""^(\d+)[.\s]\s*(.+)$""").matchEntire(line)
        if (lineMatch != null) {
            verseNum = lineMatch.groupValues[1].toIntOrNull() ?: (verseNum + 1)
            val text = lineMatch.groupValues[2].trim()
            if (text.isNotEmpty()) verses.add(Pair(verseNum, text))
        } else if (verseNum > 0 && line.isNotEmpty() && verses.isNotEmpty()) {
            // ✅ Fix 3: removeLast() requires API 35 — use removeAt(lastIndex) instead
            val last = verses.removeAt(verses.lastIndex)
            verses.add(Pair(last.first, "${last.second} $line"))
        }
    }
    return verses
}

private val chapterCounts = mapOf(
    "GEN" to 50,"EXO" to 40,"LEV" to 27,"NUM" to 36,"DEU" to 34,
    "JOS" to 24,"JDG" to 21,"RUT" to 4,"1SA" to 31,"2SA" to 24,
    "1KI" to 22,"2KI" to 25,"1CH" to 29,"2CH" to 36,"EZR" to 10,
    "NEH" to 13,"EST" to 10,"JOB" to 42,"PSA" to 150,"PRO" to 31,
    "ECC" to 12,"SNG" to 8,"ISA" to 66,"JER" to 52,"LAM" to 5,
    "EZK" to 48,"DAN" to 12,"HOS" to 14,"JOL" to 3,"AMO" to 9,
    "OBA" to 1,"JON" to 4,"MIC" to 7,"NAM" to 3,"HAB" to 3,
    "ZEP" to 3,"HAG" to 2,"ZEC" to 14,"MAL" to 4,
    "MAT" to 28,"MRK" to 16,"LUK" to 24,"JHN" to 21,"ACT" to 28,
    "ROM" to 16,"1CO" to 16,"2CO" to 13,"GAL" to 6,"EPH" to 6,
    "PHP" to 4,"COL" to 4,"1TH" to 5,"2TH" to 3,"1TI" to 6,
    "2TI" to 4,"TIT" to 3,"PHM" to 1,"HEB" to 13,"JAS" to 5,
    "1PE" to 5,"2PE" to 3,"1JN" to 5,"2JN" to 1,"3JN" to 1,
    "JUD" to 1,"REV" to 22
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    navController: NavController,
    factory: ViewModelFactory,
    chapterId: String,
    bookName: String,
    chapterNum: Int,
    bibleId: String,
    // ✅ Fix 4: fontSize is now actually USED in VerseRow below
    fontSize: Float = 18f
) {
    val gold        = Color(0xFFC9A84C)
    val goldDim     = Color(0xFF7A6230)
    val bgDark      = Color(0xFF0D0B08)
    val bg2         = Color(0xFF13110D)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted   = Color(0xFF5A5244)

    val context    = LocalContext.current
    val chapterVM  : ChapterViewModel  = viewModel(factory = factory)
    val bookmarkVM : BookmarkViewModel = viewModel(factory = factory)

    val chapter    by chapterVM.chapter.collectAsState()
    val isLoading  by chapterVM.isLoading.collectAsState()
    val error      by chapterVM.error.collectAsState()

    val bookId        = chapterId.substringBefore(".")
    val totalChapters = chapterCounts[bookId] ?: 50

    LaunchedEffect(chapterId, bibleId) {
        chapterVM.loadChapter(bibleId, chapterId)
    }

    val verses = remember(chapter) {
        chapter?.content?.let { parseVerses(it) } ?: emptyList()
    }

    var selectedVerseNum by remember { mutableIntStateOf(-1) }

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            bookName,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 18.sp,
                            color      = gold
                        )
                        Text("Chapter $chapterNum", fontSize = 11.sp, color = textMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = gold)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(
                            Screen.Audio.createRoute(chapterId, bookName, chapterNum, bibleId)
                        )
                    }) {
                        Icon(Icons.Default.Headphones, "Listen", tint = gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = bg2, tonalElevation = 0.dp) {
                NavigationBarItem(
                    selected = false,
                    enabled  = chapterNum > 1,
                    onClick  = {
                        val prev = chapterNum - 1
                        navController.navigate(
                            Screen.Reader.createRoute("$bookId.$prev", bookName, prev, bibleId)
                        ) { popUpTo(Screen.Reader.route) { inclusive = true } }
                    },
                    icon  = { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) },
                    label = { Text("Previous", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = gold, unselectedIconColor = textMuted,
                        selectedTextColor = gold, unselectedTextColor = textMuted,
                        indicatorColor    = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick  = { navController.popBackStack() },
                    icon     = {
                        Text(
                            "Ch.$chapterNum",
                            color      = gold,
                            fontFamily = FontFamily.Serif,
                            fontSize   = 14.sp
                        )
                    },
                    label  = { Text("Chapters", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedTextColor = textMuted,
                        indicatorColor      = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = false,
                    enabled  = chapterNum < totalChapters,
                    onClick  = {
                        val next = chapterNum + 1
                        navController.navigate(
                            Screen.Reader.createRoute("$bookId.$next", bookName, next, bibleId)
                        ) { popUpTo(Screen.Reader.route) { inclusive = true } }
                    },
                    icon  = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null) },
                    label = { Text("Next", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = gold, unselectedIconColor = textMuted,
                        selectedTextColor = gold, unselectedTextColor = textMuted,
                        indicatorColor    = Color.Transparent
                    )
                )
            }
        }
    ) { padding ->
        when {
            isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = gold)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Loading $bookName $chapterNum...",
                            color = textMuted, fontFamily = FontFamily.Serif
                        )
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
                            "Could not load chapter.\nCheck your internet and API key.",
                            color      = textMuted,
                            fontFamily = FontFamily.Serif,
                            fontSize   = 15.sp,
                            textAlign  = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { chapterVM.loadChapter(bibleId, chapterId) },
                            colors  = ButtonDefaults.buttonColors(containerColor = gold)
                        ) { Text("Retry", color = bgDark) }
                    }
                }
            }
            verses.isEmpty() && chapter != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text("⚠", fontSize = 36.sp, color = gold)
                        Spacer(Modifier.height(8.dp))
                        Text("Could not parse verses.", color = textMuted, fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            chapter!!.content.take(400),
                            color      = textPrimary,
                            fontFamily = FontFamily.Serif,
                            fontSize   = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier       = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        Column(modifier = Modifier.padding(bottom = 20.dp)) {
                            Text(
                                bookName,
                                fontFamily    = FontFamily.Serif,
                                fontSize      = 32.sp,
                                fontWeight    = FontWeight.Light,
                                color         = gold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                "Chapter $chapterNum",
                                fontSize  = 13.sp,
                                color     = textMuted,
                                fontStyle = FontStyle.Italic
                            )
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = goldDim.copy(alpha = 0.3f))
                        }
                    }

                    itemsIndexed(verses) { _, (num, text) ->
                        val verseId      = "$chapterId.$num"
                        val isSelected   = selectedVerseNum == num
                        val isBookmarked by bookmarkVM
                            .isBookmarked(verseId).collectAsState(false)

                        VerseRow(
                            num          = num,
                            text         = text,
                            isSelected   = isSelected,
                            isBookmarked = isBookmarked,
                            gold         = gold,
                            textPrimary  = textPrimary,
                            textMuted    = textMuted,
                            // ✅ Pass fontSize so each verse respects user preference
                            fontSize     = fontSize,
                            onTap        = { selectedVerseNum = if (isSelected) -1 else num },
                            onBookmark   = {
                                bookmarkVM.toggleBookmark(
                                    BookmarkEntity(
                                        verseId         = verseId,
                                        reference       = "$bookName $chapterNum:$num",
                                        text            = text,
                                        translationId   = bibleId,
                                        translationName = "KJV",
                                        bookName        = bookName,
                                        chapter         = chapterNum,
                                        verseNumber     = num
                                    ),
                                    isBookmarked
                                )
                            },
                            onShare      = {
                                val shareText = "\"$text\"\n— $bookName $chapterNum:$num"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(
                                    Intent.createChooser(intent, "Share Verse")
                                )
                            }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun VerseRow(
    num: Int,
    text: String,
    isSelected: Boolean,
    isBookmarked: Boolean,
    gold: Color,
    textPrimary: Color,
    textMuted: Color,
    fontSize: Float,           // ✅ receives fontSize from ReaderScreen
    onTap: () -> Unit,
    onBookmark: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelected) Modifier.background(
                    color = gold.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp)
                ) else Modifier
            )
            .clickable(onClick = onTap)
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // Verse number — slightly smaller than body
            Text(
                "$num",
                fontFamily = FontFamily.Serif,
                fontSize   = (fontSize * 0.65f).sp,  // ✅ scales with user setting
                fontWeight = FontWeight.Bold,
                color      = gold,
                modifier   = Modifier
                    .width(32.dp)
                    .paddingFromBaseline(top = 20.dp)
            )
            // Verse text — uses user fontSize setting
            Text(
                text,
                fontFamily = FontFamily.Serif,
                fontSize   = fontSize.sp,             // ✅ uses fontSize param
                fontWeight = FontWeight.Light,
                color      = textPrimary,
                lineHeight = (fontSize * 1.65f).sp,   // ✅ line height scales too
                modifier   = Modifier.weight(1f)
            )
        }

        if (isSelected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBookmark,
                    colors  = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isBookmarked) gold else textMuted
                    ),
                    border = BorderStroke(
                        1.dp, if (isBookmarked) gold else Color(0xFF2A2520)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        if (isBookmarked) Icons.Default.Bookmark
                        else Icons.Default.BookmarkBorder,
                        null, modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isBookmarked) "Saved" else "Bookmark", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onShare,
                    colors  = ButtonDefaults.outlinedButtonColors(contentColor = textMuted),
                    border  = BorderStroke(1.dp, Color(0xFF2A2520)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share", fontSize = 12.sp)
                }
            }
        }
    }
}