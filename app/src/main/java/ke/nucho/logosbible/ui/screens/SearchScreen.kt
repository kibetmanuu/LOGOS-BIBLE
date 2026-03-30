package ke.nucho.logosbible.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ke.nucho.logosbible.data.model.Translation
import ke.nucho.logosbible.data.remote.dto.SearchVerseDto
import ke.nucho.logosbible.ui.navigation.LogosBottomBar
import ke.nucho.logosbible.ui.navigation.Screen
import ke.nucho.logosbible.ui.viewmodel.SearchViewModel
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    factory: ViewModelFactory,
    selectedTranslation: Translation
) {
    val gold = Color(0xFFC9A84C)
    val bgDark = Color(0xFF0D0B08)
    val bg2 = Color(0xFF13110D)
    val bg3 = Color(0xFF1C1912)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted = Color(0xFF5A5244)
    val borderColor = Color(0xFF2A2520)

    val viewModel: SearchViewModel = viewModel(factory = factory)
    val query by viewModel.query.collectAsState()
    val results by viewModel.results.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(selectedTranslation.id) {
        viewModel.currentBibleId = selectedTranslation.id
    }

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "✝  SEARCH SCRIPTURES",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = gold,
                        letterSpacing = 2.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        },
        bottomBar = {
            LogosBottomBar(navController = navController, currentRoute = Screen.Search.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // ── Search Input ──────────────────────────
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onQueryChange(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Search verses, keywords, references...",
                        color = textMuted,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, null, tint = gold)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearSearch() }) {
                            Icon(Icons.Default.Clear, null, tint = textMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold,
                    unfocusedBorderColor = borderColor,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary,
                    cursorColor = gold,
                    focusedContainerColor = bg3,
                    unfocusedContainerColor = bg3
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { keyboardController?.hide() }
                )
            )

            Spacer(Modifier.height(8.dp))

            // ── Hint when empty ───────────────────────
            if (query.isEmpty()) {
                Spacer(Modifier.height(40.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🔍", fontSize = 48.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Search the Scriptures",
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        color = textPrimary,
                        fontWeight = FontWeight.Light
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Type at least 3 characters to search\nacross all verses in ${selectedTranslation.abbreviation}",
                        color = textMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(32.dp))

                    // Quick search suggestions
                    Text(
                        "POPULAR SEARCHES",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 2.sp,
                        color = gold
                    )
                    Spacer(Modifier.height(12.dp))
                    val suggestions = listOf("love", "faith", "hope", "peace", "grace", "salvation")
                    suggestions.chunked(3).forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            row.forEach { suggestion ->
                                SuggestionChip(
                                    onClick = { viewModel.onQueryChange(suggestion) },
                                    label = {
                                        Text(suggestion, fontSize = 13.sp, color = gold)
                                    },
                                    border = BorderStroke(1.dp, gold.copy(alpha = 0.4f)),
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = bg3
                                    )
                                )
                            }
                        }
                    }
                }
                return@Scaffold
            }

            // ── Too short query ───────────────────────
            if (query.length < 3) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Type ${3 - query.length} more character${if (3 - query.length == 1) "" else "s"}...",
                        color = textMuted,
                        fontFamily = FontFamily.Serif,
                        fontSize = 15.sp
                    )
                }
                return@Scaffold
            }

            // ── Loading ───────────────────────────────
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = gold)
                        Spacer(Modifier.height(12.dp))
                        Text("Searching scriptures...", color = textMuted,
                            fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic)
                    }
                }
                return@Scaffold
            }

            // ── Error ─────────────────────────────────
            if (error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)) {
                        Text("📖", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Search failed.\nCheck your internet and API key.",
                            color = textMuted, fontFamily = FontFamily.Serif,
                            fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                }
                return@Scaffold
            }

            // ── No results ────────────────────────────
            if (results.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📜", fontSize = 40.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No verses found for \"$query\"",
                            color = textMuted, fontFamily = FontFamily.Serif,
                            fontSize = 15.sp)
                    }
                }
                return@Scaffold
            }

            // ── Results ───────────────────────────────
            Text(
                "${results.size} result${if (results.size == 1) "" else "s"} for \"$query\"",
                fontSize = 12.sp,
                color = textMuted,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(results) { verse ->
                    SearchResultCard(
                        verse = verse,
                        query = query,
                        gold = gold,
                        bg3 = bg3,
                        textPrimary = textPrimary,
                        textMuted = textMuted,
                        borderColor = borderColor,
                        onClick = {
                            // Navigate to the chapter of this verse
                            val parts = verse.id.split(".")
                            if (parts.size >= 2) {
                                val bookId = parts[0]
                                val chNum = parts.getOrElse(1) { "1" }.toIntOrNull() ?: 1
                                val chapterId = "$bookId.$chNum"
                                val bookName = verse.reference.substringBefore(" $chNum")
                                navController.navigate(
                                    Screen.Reader.createRoute(
                                        chapterId, bookName, chNum,
                                        selectedTranslation.id
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    verse: SearchVerseDto,
    query: String,
    gold: Color,
    bg3: Color,
    textPrimary: Color,
    textMuted: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bg3),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                verse.reference,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = gold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))

            // Highlight the search query in the verse text
            val annotated = buildAnnotatedString {
                val lower = verse.text.lowercase()
                val lowerQuery = query.lowercase()
                var start = 0
                while (true) {
                    val idx = lower.indexOf(lowerQuery, start)
                    if (idx == -1) {
                        append(verse.text.substring(start))
                        break
                    }
                    append(verse.text.substring(start, idx))
                    withStyle(SpanStyle(
                        color = gold,
                        background = gold.copy(alpha = 0.15f),
                        fontWeight = FontWeight.SemiBold
                    )) {
                        append(verse.text.substring(idx, idx + query.length))
                    }
                    start = idx + query.length
                }
            }

            Text(
                annotated,
                fontFamily = FontFamily.Serif,
                fontSize = 15.sp,
                color = textPrimary,
                lineHeight = 24.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}