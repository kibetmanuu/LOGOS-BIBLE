package ke.nucho.logosbible.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ke.nucho.logosbible.ui.navigation.Screen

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
fun ChapterSelectScreen(
    navController: NavController,
    bookId: String,
    bookName: String,
    bibleId: String
) {
    val gold = Color(0xFFC9A84C)
    val bgDark = Color(0xFF0D0B08)
    val bg2 = Color(0xFF13110D)
    val bg3 = Color(0xFF1C1912)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted = Color(0xFF5A5244)
    val borderColor = Color(0xFF2A2520)
    val totalChapters = chapterCounts[bookId] ?: 50

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(bookName, fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold, fontSize = 18.sp, color = gold)
                        Text("$totalChapters chapters", fontSize = 11.sp, color = textMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            Text(
                "✦  SELECT A CHAPTER  ✦",
                fontSize = 10.sp, fontFamily = FontFamily.Serif,
                letterSpacing = 3.sp, color = gold,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                textAlign = TextAlign.Center
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(totalChapters) { index ->
                    val chapterNum = index + 1
                    Card(
                        modifier = Modifier.aspectRatio(1f).clickable {
                            navController.navigate(
                                Screen.Reader.createRoute(
                                    "$bookId.$chapterNum", bookName, chapterNum, bibleId
                                )
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = bg3),
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "$chapterNum",
                                fontFamily = FontFamily.Serif,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}