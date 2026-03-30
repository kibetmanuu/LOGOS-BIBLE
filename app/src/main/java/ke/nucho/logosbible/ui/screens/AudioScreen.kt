package ke.nucho.logosbible.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ke.nucho.logosbible.ui.viewmodel.AudioViewModel
import ke.nucho.logosbible.ui.viewmodel.ChapterViewModel
import ke.nucho.logosbible.ui.viewmodel.ViewModelFactory
import java.util.Locale

// ── Reuse the same verse parser from ReaderScreen ────
private fun parseTtsVerses(content: String): List<Pair<Int, String>> {
    val verses = mutableListOf<Pair<Int, String>>()
    val bracketPattern = Regex(
        """[¶\s]*\[(\d+)\]\s*(.+?)(?=\s*[¶\s]*\[\d+\]|$)""",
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
            val last = verses.removeLast()
            verses.add(Pair(last.first, "${last.second} $line"))
        }
    }
    return verses
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioScreen(
    navController: NavController,
    chapterId: String,
    bookName: String,
    chapterNum: Int,
    bibleId: String,
    factory: ViewModelFactory
) {
    val gold        = Color(0xFFC9A84C)
    val goldDim     = Color(0xFF7A6230)
    val bgDark      = Color(0xFF0D0B08)
    val bg2         = Color(0xFF13110D)
    val bg3         = Color(0xFF1C1912)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted   = Color(0xFF5A5244)

    val context      = LocalContext.current
    val audioVM      : AudioViewModel  = viewModel()
    val chapterVM    : ChapterViewModel = viewModel(factory = factory)
    val audioState   by audioVM.audioState.collectAsState()
    val chapter      by chapterVM.chapter.collectAsState()
    val chapterLoading by chapterVM.isLoading.collectAsState()

    // ── TTS engine ────────────────────────────────────
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }

    // ── Verses state ──────────────────────────────────
    val verses = remember(chapter) {
        chapter?.content?.let { parseTtsVerses(it) } ?: emptyList()
    }
    var currentVerseIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    // ── Load chapter ──────────────────────────────────
    LaunchedEffect(chapterId, bibleId) {
        chapterVM.loadChapter(bibleId, chapterId)
        audioVM.setTitle("$bookName Chapter $chapterNum")
    }

    // ── Init TTS ──────────────────────────────────────
    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                audioVM.setLoading(false)
            } else {
                audioVM.setError("Text-to-Speech not available on this device.")
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            audioVM.reset()
        }
    }

    // ── TTS utterance listener ────────────────────────
    fun speakVerse(index: Int) {
        if (!ttsReady || index >= verses.size) {
            audioVM.setPlaying(false)
            return
        }
        val (num, text) = verses[index]
        currentVerseIndex = index
        audioVM.setProgress(index + 1, verses.size)

        tts?.apply {
            language    = Locale.US
            setSpeechRate(speechRate)
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    audioVM.setPlaying(true)
                }
                override fun onDone(utteranceId: String?) {
                    // Auto-advance to next verse
                    val next = index + 1
                    if (next < verses.size && audioState.isPlaying) {
                        speakVerse(next)
                    } else {
                        audioVM.setPlaying(false)
                    }
                }
                override fun onError(utteranceId: String?) {
                    audioVM.setError("Could not read verse $num")
                }
            })
            speak(
                "Verse $num. $text",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "verse_$num"
            )
        }
    }

    // ── Auto-scroll to current verse ──────────────────
    LaunchedEffect(currentVerseIndex) {
        if (verses.isNotEmpty()) {
            listState.animateScrollToItem(
                (currentVerseIndex + 1).coerceAtMost(verses.size - 1)
            )
        }
    }

    // ── Pulse animation ───────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.06f,
        animationSpec = infiniteRepeatable(
            animation  = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "🎧  AUDIO BIBLE",
                            fontFamily    = FontFamily.Serif,
                            fontWeight    = FontWeight.Bold,
                            fontSize      = 16.sp,
                            color         = gold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            "$bookName · Chapter $chapterNum",
                            fontSize = 11.sp,
                            color    = textMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        tts?.stop()
                        audioVM.reset()
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg2)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Top player area ───────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg2)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Album art
                val artSize = if (audioState.isPlaying) (100 * pulseScale).dp else 100.dp
                Box(
                    modifier = Modifier
                        .size(artSize)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF242018), Color(0xFF13110D))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✝", fontSize = 40.sp, color = gold)
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    "$bookName Chapter $chapterNum",
                    fontFamily = FontFamily.Serif,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Light,
                    color      = textPrimary
                )

                // Progress
                if (audioState.totalVerses > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Verse ${audioState.currentVerse} of ${audioState.totalVerses}",
                        fontSize = 12.sp,
                        color    = textMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (audioState.totalVerses > 0)
                                audioState.currentVerse.toFloat() / audioState.totalVerses
                            else 0f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color            = gold,
                        trackColor       = goldDim.copy(alpha = 0.2f)
                    )
                }

                Spacer(Modifier.height(16.dp))

                when {
                    chapterLoading || audioState.isLoading -> {
                        CircularProgressIndicator(
                            color    = gold,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (chapterLoading) "Loading chapter..." else "Preparing audio...",
                            color    = textMuted,
                            fontSize = 13.sp
                        )
                    }

                    audioState.error != null -> {
                        Text(
                            audioState.error!!,
                            color     = Color(0xFFE05A4E),
                            fontSize  = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    else -> {
                        // ── Playback controls ─────────
                        Row(
                            verticalAlignment      = Alignment.CenterVertically,
                            horizontalArrangement  = Arrangement.spacedBy(16.dp)
                        ) {
                            // Previous verse
                            IconButton(
                                onClick  = {
                                    if (currentVerseIndex > 0) {
                                        tts?.stop()
                                        speakVerse(currentVerseIndex - 1)
                                    }
                                },
                                enabled  = currentVerseIndex > 0
                            ) {
                                Icon(
                                    Icons.Default.SkipPrevious,
                                    null,
                                    tint     = if (currentVerseIndex > 0) gold else textMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            // Play / Pause
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(if (ttsReady && verses.isNotEmpty()) gold else textMuted)
                                    .clickable(enabled = ttsReady && verses.isNotEmpty()) {
                                        if (audioState.isPlaying) {
                                            tts?.stop()
                                            audioVM.setPlaying(false)
                                        } else {
                                            speakVerse(currentVerseIndex)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (audioState.isPlaying) Icons.Default.Pause
                                    else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint     = bgDark,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            // Next verse
                            IconButton(
                                onClick  = {
                                    if (currentVerseIndex < verses.size - 1) {
                                        tts?.stop()
                                        speakVerse(currentVerseIndex + 1)
                                    }
                                },
                                enabled  = currentVerseIndex < verses.size - 1
                            ) {
                                Icon(
                                    Icons.Default.SkipNext,
                                    null,
                                    tint     = if (currentVerseIndex < verses.size - 1) gold else textMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // ── Speed control ─────────────
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🐢", fontSize = 14.sp)
                            Slider(
                                value         = speechRate,
                                onValueChange = { rate ->
                                    speechRate = rate
                                    tts?.setSpeechRate(rate)
                                },
                                valueRange = 0.5f..2.0f,
                                modifier   = Modifier.width(160.dp),
                                colors     = SliderDefaults.colors(
                                    thumbColor         = gold,
                                    activeTrackColor   = gold,
                                    inactiveTrackColor = goldDim.copy(alpha = 0.3f)
                                )
                            )
                            Text("🐇", fontSize = 14.sp)
                            Text(
                                "${String.format("%.1f", speechRate)}x",
                                fontSize = 11.sp,
                                color    = textMuted
                            )
                        }
                    }
                }
            }

            // ── Verse list with highlight ─────────────
            if (verses.isNotEmpty()) {
                LazyColumn(
                    state          = listState,
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        Text(
                            "✦  TAP ANY VERSE TO START READING FROM THERE  ✦",
                            fontSize      = 9.sp,
                            fontFamily    = FontFamily.Serif,
                            letterSpacing = 1.sp,
                            color         = textMuted,
                            modifier      = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            textAlign     = TextAlign.Center
                        )
                    }

                    itemsIndexed(verses) { index, (num, text) ->
                        val isCurrentVerse = index == currentVerseIndex && audioState.isPlaying

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isCurrentVerse) Modifier.background(
                                        color = gold.copy(alpha = 0.10f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) else Modifier
                                )
                                .clickable {
                                    tts?.stop()
                                    speakVerse(index)
                                }
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Verse number + playing indicator
                            Box(
                                modifier  = Modifier.width(32.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                if (isCurrentVerse) {
                                    Text(
                                        "▶",
                                        fontSize = 10.sp,
                                        color    = gold,
                                        modifier = Modifier.paddingFromBaseline(top = 18.dp)
                                    )
                                } else {
                                    Text(
                                        "$num",
                                        fontFamily = FontFamily.Serif,
                                        fontSize   = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = if (index == currentVerseIndex)
                                            gold else goldDim,
                                        modifier   = Modifier.paddingFromBaseline(top = 18.dp)
                                    )
                                }
                            }

                            Text(
                                text,
                                fontFamily = FontFamily.Serif,
                                fontSize   = 16.sp,
                                fontWeight = if (isCurrentVerse) FontWeight.Normal
                                else FontWeight.Light,
                                color      = if (isCurrentVerse) textPrimary
                                else textPrimary.copy(alpha = 0.7f),
                                lineHeight = 26.sp,
                                modifier   = Modifier.weight(1f)
                            )
                        }

                        if (index < verses.size - 1) {
                            HorizontalDivider(
                                color     = Color(0xFF1C1912),
                                modifier  = Modifier.padding(start = 32.dp)
                            )
                        }
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}