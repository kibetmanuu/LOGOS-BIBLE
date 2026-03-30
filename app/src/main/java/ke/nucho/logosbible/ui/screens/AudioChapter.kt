package ke.nucho.logosbible.ui.screens

import android.content.ComponentName
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavController
import ke.nucho.logosbible.ui.navigation.LogosBottomBar
import ke.nucho.logosbible.ui.navigation.Screen
import kotlinx.coroutines.delay

// ── Audio Bible chapters (ESV dramatized — free public audio) ─────
data class AudioChapter(
    val book: String,
    val chapter: Int,
    val url: String
)

// Free audio Bible URLs from audio.esv.org
private fun buildEsvUrl(bookNum: Int, chapter: Int): String {
    val paddedBook    = bookNum.toString().padStart(2, '0')
    val paddedChapter = chapter.toString().padStart(3, '0')
    return "https://audio.esv.org/hw/mq/${paddedBook}___${paddedChapter}_${getBookCode(bookNum)}_____MBTBMBT.mp3"
}

private fun getBookCode(num: Int): String = when(num) {
    1->"Gen"; 2->"Exo"; 3->"Lev"; 4->"Num"; 5->"Deu"
    6->"Jos"; 7->"Jdg"; 8->"Rut"; 9->"1Sa"; 10->"2Sa"
    11->"1Ki"; 12->"2Ki"; 13->"1Ch"; 14->"2Ch"; 15->"Ezr"
    16->"Neh"; 17->"Est"; 18->"Job"; 19->"Psa"; 20->"Pro"
    21->"Ecc"; 22->"Sol"; 23->"Isa"; 24->"Jer"; 25->"Lam"
    26->"Eze"; 27->"Dan"; 28->"Hos"; 29->"Joe"; 30->"Amo"
    31->"Oba"; 32->"Jon"; 33->"Mic"; 34->"Nah"; 35->"Hab"
    36->"Zep"; 37->"Hag"; 38->"Zec"; 39->"Mal"
    40->"Mat"; 41->"Mar"; 42->"Luk"; 43->"Joh"; 44->"Act"
    45->"Rom"; 46->"1Co"; 47->"2Co"; 48->"Gal"; 49->"Eph"
    50->"Php"; 51->"Col"; 52->"1Th"; 53->"2Th"; 54->"1Ti"
    55->"2Ti"; 56->"Tit"; 57->"Phm"; 58->"Heb"; 59->"Jas"
    60->"1Pe"; 61->"2Pe"; 62->"1Jo"; 63->"2Jo"; 64->"3Jo"
    65->"Jud"; 66->"Rev"
    else -> "Gen"
}

private val popularAudioBooks = listOf(
    Triple(19, "Psalms",    150),
    Triple(20, "Proverbs",  31),
    Triple(43, "John",      21),
    Triple(40, "Matthew",   28),
    Triple(45, "Romans",    16),
    Triple(1,  "Genesis",   50),
    Triple(19, "Psalms",    150),
    Triple(23, "Isaiah",    66),
    Triple(42, "Luke",      24),
    Triple(66, "Revelation",22),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(
    navController: NavController
) {
    val gold      = Color(0xFFC9A84C)
    val goldDim   = Color(0xFF7A6230)
    val bgDark    = Color(0xFF0D0B08)
    val bg2       = Color(0xFF13110D)
    val bg3       = Color(0xFF1C1912)
    val bg4       = Color(0xFF242018)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted   = Color(0xFF5A5244)
    val borderColor = Color(0xFF2A2520)

    val context = LocalContext.current

    // ── ExoPlayer setup ───────────────────────────────
    val player = remember {
        ExoPlayer.Builder(context).build()
    }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    // ── Player state ──────────────────────────────────
    var isPlaying      by remember { mutableStateOf(false) }
    var currentBook    by remember { mutableStateOf("John") }
    var currentBookNum by remember { mutableIntStateOf(43) }
    var currentChapter by remember { mutableIntStateOf(1) }
    var totalChapters  by remember { mutableIntStateOf(21) }
    var progress       by remember { mutableFloatStateOf(0f) }
    var duration       by remember { mutableLongStateOf(0L) }
    var position       by remember { mutableLongStateOf(0L) }
    var isBuffering    by remember { mutableStateOf(false) }

    // ── Pulsing animation for play button ─────────────
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // ── Load chapter audio ────────────────────────────
    fun loadChapter(bookNum: Int, chapter: Int) {
        val url = buildEsvUrl(bookNum, chapter)
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
        isPlaying = true
        isBuffering = true
    }

    // ── Player listener ───────────────────────────────
    LaunchedEffect(player) {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_ENDED) {
                    // Auto-play next chapter
                    if (currentChapter < totalChapters) {
                        currentChapter++
                        loadChapter(currentBookNum, currentChapter)
                    } else {
                        isPlaying = false
                    }
                }
            }
        })
    }

    // ── Progress ticker ───────────────────────────────
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            position = player.currentPosition
            duration = player.duration.coerceAtLeast(1L)
            progress = position.toFloat() / duration.toFloat()
            delay(500)
        }
    }

    // ── Auto-load John 1 on open ──────────────────────
    LaunchedEffect(Unit) {
        loadChapter(43, 1)
    }

    fun formatTime(ms: Long): String {
        val totalSec = ms / 1000
        val min = totalSec / 60
        val sec = totalSec % 60
        return "%d:%02d".format(min, sec)
    }

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🎧  AUDIO BIBLE",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = gold,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        },
        bottomBar = {
            LogosBottomBar(navController = navController, currentRoute = Screen.Home.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Now Playing Card ──────────────────────
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = bg3),
                    border = BorderStroke(1.dp, goldDim.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Cross icon with glow
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            goldDim.copy(alpha = 0.3f),
                                            Color.Transparent
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✝", fontSize = 48.sp, color = gold)
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "NOW PLAYING",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            letterSpacing = 3.sp,
                            color = textMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$currentBook $currentChapter",
                            fontFamily = FontFamily.Serif,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Light,
                            color = textPrimary
                        )
                        Text(
                            "ESV Audio Bible • Dramatized",
                            fontSize = 12.sp,
                            color = textMuted,
                            fontStyle = FontStyle.Italic
                        )

                        Spacer(Modifier.height(20.dp))

                        // ── Progress Slider ───────────
                        Column {
                            Slider(
                                value = progress,
                                onValueChange = { v ->
                                    progress = v
                                    player.seekTo((v * duration).toLong())
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor        = gold,
                                    activeTrackColor  = gold,
                                    inactiveTrackColor = borderColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(formatTime(position), fontSize = 11.sp, color = textMuted)
                                Text(formatTime(duration), fontSize = 11.sp, color = textMuted)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // ── Controls ──────────────────
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Previous chapter
                            IconButton(
                                onClick = {
                                    if (currentChapter > 1) {
                                        currentChapter--
                                        loadChapter(currentBookNum, currentChapter)
                                    }
                                },
                                enabled = currentChapter > 1
                            ) {
                                Icon(
                                    Icons.Default.SkipPrevious,
                                    contentDescription = "Previous",
                                    tint = if (currentChapter > 1) textPrimary else textMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            // Rewind 15s
                            IconButton(onClick = {
                                player.seekTo((player.currentPosition - 15000).coerceAtLeast(0))
                            }) {
                                Icon(
                                    Icons.Default.Replay,
                                    contentDescription = "Rewind 15s",
                                    tint = textPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Play / Pause
                            Box(
                                modifier = Modifier
                                    .size(if (isPlaying) (64 * pulseScale).dp else 64.dp)
                                    .clip(CircleShape)
                                    .background(gold)
                                    .clickable {
                                        if (isPlaying) player.pause()
                                        else player.play()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isBuffering) {
                                    CircularProgressIndicator(
                                        color = bgDark,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause
                                                      else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = bgDark,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            // Forward 15s
                            IconButton(onClick = {
                                player.seekTo(player.currentPosition + 15000)
                            }) {
                                Icon(
                                    Icons.Default.Forward10,
                                    contentDescription = "Forward 15s",
                                    tint = textPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Next chapter
                            IconButton(
                                onClick = {
                                    if (currentChapter < totalChapters) {
                                        currentChapter++
                                        loadChapter(currentBookNum, currentChapter)
                                    }
                                },
                                enabled = currentChapter < totalChapters
                            ) {
                                Icon(
                                    Icons.Default.SkipNext,
                                    contentDescription = "Next",
                                    tint = if (currentChapter < totalChapters) textPrimary else textMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // ── Chapter selector pills ────
                        Text(
                            "Chapter $currentChapter of $totalChapters",
                            fontSize = 11.sp,
                            color = textMuted,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }

            // ── Book selector ─────────────────────────
            item {
                Text(
                    "✦  SELECT BOOK",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 3.sp,
                    color = gold
                )
            }

            items(popularAudioBooks.distinctBy { it.second }) { (bookNum, bookName, chapters) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            currentBook    = bookName
                            currentBookNum = bookNum
                            currentChapter = 1
                            totalChapters  = chapters
                            loadChapter(bookNum, 1)
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentBook == bookName) bg4 else bg3
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (currentBook == bookName) gold.copy(alpha = 0.5f)
                        else borderColor
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "🎵",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                bookName,
                                fontFamily = FontFamily.Serif,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (currentBook == bookName) gold else textPrimary
                            )
                            Text(
                                "$chapters chapters",
                                fontSize = 11.sp,
                                color = textMuted
                            )
                        }
                        if (currentBook == bookName && isPlaying) {
                            Icon(
                                Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = gold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}