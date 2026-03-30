package ke.nucho.logosbible.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ke.nucho.logosbible.data.model.DefaultTranslations
import ke.nucho.logosbible.data.model.Translation
import ke.nucho.logosbible.ui.navigation.LogosBottomBar
import ke.nucho.logosbible.ui.navigation.Screen

private val dailyVerses = listOf(
    Pair("For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life.", "John 3:16"),
    Pair("I can do all things through Christ which strengtheneth me.", "Philippians 4:13"),
    Pair("The LORD is my shepherd; I shall not want.", "Psalm 23:1"),
    Pair("Trust in the LORD with all thine heart; and lean not unto thine own understanding.", "Proverbs 3:5"),
    Pair("Be strong and courageous. Do not be afraid; do not be discouraged, for the LORD your God will be with you wherever you go.", "Joshua 1:9"),
    Pair("And we know that all things work together for good to them that love God.", "Romans 8:28"),
    Pair("The Lord is my light and my salvation; whom shall I fear?", "Psalm 27:1"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    selectedTranslation: Translation,
    onTranslationChange: (Translation) -> Unit,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    val gold    = Color(0xFFC9A84C)
    val goldDim = Color(0xFF7A6230)
    val bgDark  = Color(0xFF0D0B08)
    val bg2     = Color(0xFF13110D)
    val bg3     = Color(0xFF1C1912)

    val todayVerse = dailyVerses[
        (System.currentTimeMillis() / 86400000 % dailyVerses.size).toInt()
    ]

    var showTranslationSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = if (isDarkMode) bgDark else Color(0xFFFAF7F0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "✝  LOGOS",
                        fontFamily    = FontFamily.Serif,
                        fontWeight    = FontWeight.Bold,
                        fontSize      = 20.sp,
                        color         = gold,
                        letterSpacing = 4.sp
                    )
                },
                actions = {
                    // Translation pill
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(gold)
                            .clickable { showTranslationSheet = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            selectedTranslation.abbreviation,
                            fontFamily    = FontFamily.Serif,
                            fontWeight    = FontWeight.Bold,
                            fontSize      = 12.sp,
                            color         = bgDark,
                            letterSpacing = 1.sp
                        )
                    }
                    // Dark mode
                    IconButton(onClick = onToggleDarkMode) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode
                            else Icons.Default.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = gold
                        )
                    }
                    // ✅ Settings icon
                    IconButton(onClick = {
                        navController.navigate(Screen.Settings.route)
                    }) {
                        Icon(Icons.Default.Settings, "Settings", tint = gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isDarkMode) bg2 else Color(0xFFF5F0E8)
                )
            )
        },
        bottomBar = {
            LogosBottomBar(navController = navController, currentRoute = Screen.Home.route)
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(Modifier.height(8.dp)) }

            // ── Daily Verse Card ──────────────────────
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(20.dp),
                    colors   = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) bg3 else Color(0xFFEDE5D5)
                    ),
                    border = BorderStroke(1.dp, goldDim.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "✦  VERSE OF THE DAY  ✦",
                            fontSize      = 10.sp,
                            fontFamily    = FontFamily.Serif,
                            letterSpacing = 3.sp,
                            color         = gold,
                            modifier      = Modifier.fillMaxWidth(),
                            textAlign     = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "\"${todayVerse.first}\"",
                            fontSize   = 18.sp,
                            fontFamily = FontFamily.Serif,
                            fontStyle  = FontStyle.Italic,
                            fontWeight = FontWeight.Light,
                            color      = if (isDarkMode) Color(0xFFF0E8D5) else Color(0xFF1A1510),
                            lineHeight = 28.sp,
                            textAlign  = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "— ${todayVerse.second}, ${selectedTranslation.abbreviation}",
                            fontSize   = 12.sp,
                            fontFamily = FontFamily.Serif,
                            color      = if (isDarkMode) Color(0xFF5A5244) else Color(0xFF9A8F7A),
                            modifier   = Modifier.fillMaxWidth(),
                            textAlign  = TextAlign.Center
                        )
                    }
                }
            }

            // ── Quick Actions ─────────────────────────
            item {
                Text(
                    "QUICK ACCESS",
                    fontSize      = 10.sp,
                    fontFamily    = FontFamily.Serif,
                    letterSpacing = 3.sp,
                    color         = gold,
                    modifier      = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        modifier  = Modifier.weight(1f),
                        emoji     = "📖",
                        label     = "Read Bible",
                        subtitle  = "Browse books",
                        gold      = gold,
                        isDarkMode = isDarkMode,
                        onClick   = { navController.navigate(Screen.Books.route) }
                    )
                    QuickActionCard(
                        modifier  = Modifier.weight(1f),
                        emoji     = "🔍",
                        label     = "Search",
                        subtitle  = "Find verses",
                        gold      = gold,
                        isDarkMode = isDarkMode,
                        onClick   = { navController.navigate(Screen.Search.route) }
                    )
                    QuickActionCard(
                        modifier  = Modifier.weight(1f),
                        emoji     = "🎧",
                        label     = "Audio Bible",
                        subtitle  = "Pick a chapter",
                        gold      = gold,
                        isDarkMode = isDarkMode,
                        onClick   = { navController.navigate(Screen.Books.route) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        modifier  = Modifier.weight(1f),
                        emoji     = "🔖",
                        label     = "Bookmarks",
                        subtitle  = "Saved verses",
                        gold      = gold,
                        isDarkMode = isDarkMode,
                        onClick   = { navController.navigate(Screen.Bookmarks.route) }
                    )
                    QuickActionCard(
                        modifier  = Modifier.weight(1f),
                        emoji     = "⚙️",
                        label     = "Settings",
                        subtitle  = "Customize app",
                        gold      = gold,
                        isDarkMode = isDarkMode,
                        onClick   = { navController.navigate(Screen.Settings.route) }
                    )
                }
            }

            // ── Popular Books ─────────────────────────
            item {
                Text(
                    "POPULAR BOOKS",
                    fontSize      = 10.sp,
                    fontFamily    = FontFamily.Serif,
                    letterSpacing = 3.sp,
                    color         = gold,
                    modifier      = Modifier.padding(top = 8.dp)
                )
            }

            val popular = listOf(
                Triple("JHN", "John",     "New Testament"),
                Triple("PSA", "Psalms",   "Old Testament"),
                Triple("PRO", "Proverbs", "Old Testament"),
                Triple("ROM", "Romans",   "New Testament"),
                Triple("GEN", "Genesis",  "Old Testament"),
                Triple("MAT", "Matthew",  "New Testament"),
            )

            items(popular.size) { i ->
                val (id, name, testament) = popular[i]
                PopularBookRow(
                    bookId    = id,
                    bookName  = name,
                    testament = testament,
                    gold      = gold,
                    isDarkMode = isDarkMode,
                    onClick   = {
                        navController.navigate(
                            Screen.Chapter.createRoute(id, name, selectedTranslation.id)
                        )
                    }
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }

        if (showTranslationSheet) {
            TranslationSheet(
                selected   = selectedTranslation,
                onSelect   = {
                    onTranslationChange(it)
                    showTranslationSheet = false
                },
                onDismiss  = { showTranslationSheet = false },
                isDarkMode = isDarkMode,
                gold       = gold
            )
        }
    }
}

@Composable
fun QuickActionCard(
    modifier: Modifier = Modifier,
    emoji: String,
    label: String,
    subtitle: String,
    gold: Color,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF1C1912) else Color(0xFFEDE5D5)
        ),
        border = BorderStroke(1.dp, Color(0xFF2A2520))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                label,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 14.sp,
                color      = if (isDarkMode) Color(0xFFF0E8D5) else Color(0xFF1A1510)
            )
            Text(
                subtitle,
                fontSize = 11.sp,
                color    = if (isDarkMode) Color(0xFF5A5244) else Color(0xFF9A8F7A)
            )
        }
    }
}

@Composable
fun PopularBookRow(
    bookId: String,
    bookName: String,
    testament: String,
    gold: Color,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(
            containerColor = if (isDarkMode) Color(0xFF13110D) else Color(0xFFF5F0E8)
        ),
        border = BorderStroke(1.dp, Color(0xFF2A2520))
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
                    bookName,
                    fontFamily = FontFamily.Serif,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color      = if (isDarkMode) Color(0xFFF0E8D5) else Color(0xFF1A1510)
                )
                Text(
                    testament,
                    fontSize = 11.sp,
                    color    = if (isDarkMode) Color(0xFF5A5244) else Color(0xFF9A8F7A)
                )
            }
            Text("›", fontSize = 22.sp, color = gold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslationSheet(
    selected: Translation,
    onSelect: (Translation) -> Unit,
    onDismiss: () -> Unit,
    isDarkMode: Boolean,
    gold: Color
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = if (isDarkMode) Color(0xFF1C1912) else Color(0xFFF5F0E8)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "✦  SELECT TRANSLATION  ✦",
                fontFamily    = FontFamily.Serif,
                fontSize      = 12.sp,
                letterSpacing = 2.sp,
                color         = gold,
                modifier      = Modifier.fillMaxWidth(),
                textAlign     = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            DefaultTranslations.list.forEach { trans ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(trans) }
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            trans.abbreviation,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize   = 15.sp,
                            color      = if (trans.id == selected.id) gold
                            else if (isDarkMode) Color(0xFFF0E8D5)
                            else Color(0xFF1A1510)
                        )
                        Text(
                            "${trans.name}  ·  ${trans.language}",
                            fontSize = 12.sp,
                            color    = if (isDarkMode) Color(0xFF5A5244) else Color(0xFF9A8F7A)
                        )
                    }
                    if (trans.id == selected.id) {
                        Text("✓", color = gold, fontSize = 18.sp)
                    }
                }
                HorizontalDivider(color = Color(0xFF2A2520))
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}