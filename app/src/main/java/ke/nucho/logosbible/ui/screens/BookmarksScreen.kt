package ke.nucho.logosbible.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ke.nucho.logosbible.data.local.BookmarkEntity
import ke.nucho.logosbible.ui.navigation.LogosBottomBar
import ke.nucho.logosbible.ui.navigation.Screen
import ke.nucho.logosbible.ui.viewmodel.BookmarkViewModel
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    navController: NavController,
    factory: ViewModelFactory
) {
    val gold = Color(0xFFC9A84C)
    val bgDark = Color(0xFF0D0B08)
    val bg2 = Color(0xFF13110D)
    val bg3 = Color(0xFF1C1912)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted = Color(0xFF5A5244)
    val borderColor = Color(0xFF2A2520)
    val red = Color(0xFFC0392B)

    val viewModel: BookmarkViewModel = viewModel(factory = factory)
    val bookmarks by viewModel.bookmarks.collectAsState()

    var deleteTarget by remember { mutableStateOf<BookmarkEntity?>(null) }

    // Delete confirmation dialog
    deleteTarget?.let { bm ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = bg3,
            title = {
                Text("Remove Bookmark?", fontFamily = FontFamily.Serif, color = textPrimary)
            },
            text = {
                Text(
                    "Remove \"${bm.reference}\" from your bookmarks?",
                    color = textMuted, fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeBookmark(bm.verseId)
                    deleteTarget = null
                }) {
                    Text("Remove", color = red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = textMuted)
                }
            }
        )
    }

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "✝  BOOKMARKS",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = gold,
                            letterSpacing = 2.sp
                        )
                        if (bookmarks.isNotEmpty()) {
                            Text(
                                "${bookmarks.size} saved verse${if (bookmarks.size == 1) "" else "s"}",
                                fontSize = 11.sp,
                                color = textMuted
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        },
        bottomBar = {
            LogosBottomBar(navController = navController, currentRoute = Screen.Bookmarks.route)
        }
    ) { padding ->
        if (bookmarks.isEmpty()) {
            // ── Empty state ───────────────────────────
            Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text("🔖", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No Bookmarks Yet",
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Light,
                        color = textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "\"Your word is a lamp to my feet\nand a light to my path.\"\n— Psalm 119:105",
                        color = textMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { navController.navigate(Screen.Books.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = gold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Start Reading", color = bgDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            // ── Bookmarks list ────────────────────────
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bookmarks, key = { it.verseId }) { bookmark ->
                    BookmarkCard(
                        bookmark = bookmark,
                        gold = gold,
                        bg3 = bg3,
                        textPrimary = textPrimary,
                        textMuted = textMuted,
                        borderColor = borderColor,
                        onClick = {
                            val parts = bookmark.verseId.split(".")
                            if (parts.size >= 2) {
                                val bookId = parts[0]
                                val chNum = parts.getOrElse(1) { "1" }.toIntOrNull() ?: 1
                                navController.navigate(
                                    Screen.Reader.createRoute(
                                        "$bookId.$chNum",
                                        bookmark.bookName,
                                        chNum,
                                        bookmark.translationId
                                    )
                                )
                            }
                        },
                        onDelete = { deleteTarget = bookmark }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun BookmarkCard(
    bookmark: BookmarkEntity,
    gold: Color,
    bg3: Color,
    textPrimary: Color,
    textMuted: Color,
    borderColor: Color,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val date = dateFormat.format(Date(bookmark.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bg3),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        bookmark.reference,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = gold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "${bookmark.translationName}  ·  $date",
                        fontSize = 10.sp,
                        color = textMuted
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete bookmark",
                        tint = textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                "\"${bookmark.text}\"",
                fontFamily = FontFamily.Serif,
                fontSize = 15.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Light,
                color = textPrimary,
                lineHeight = 24.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}