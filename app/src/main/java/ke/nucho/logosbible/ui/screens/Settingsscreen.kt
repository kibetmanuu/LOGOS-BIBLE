package ke.nucho.logosbible.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import ke.nucho.logosbible.data.model.DefaultTranslations
import ke.nucho.logosbible.data.model.Translation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    selectedTranslation: Translation,
    onTranslationChange: (Translation) -> Unit,
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit
) {
    val gold        = Color(0xFFC9A84C)
    val goldDim     = Color(0xFF7A6230)
    val bgDark      = Color(0xFF0D0B08)
    val bg2         = Color(0xFF13110D)
    val bg3         = Color(0xFF1C1912)
    val textPrimary = Color(0xFFF0E8D5)
    val textMuted   = Color(0xFF5A5244)
    val borderColor = Color(0xFF2A2520)

    var showTranslationDialog by remember { mutableStateOf(false) }
    var showFontDialog        by remember { mutableStateOf(false) }
    var showAboutDialog       by remember { mutableStateOf(false) }

    // ── Translation picker dialog ─────────────────────
    if (showTranslationDialog) {
        AlertDialog(
            onDismissRequest = { showTranslationDialog = false },
            containerColor   = bg3,
            title = {
                Text(
                    "✦  SELECT TRANSLATION",
                    fontFamily = FontFamily.Serif,
                    color      = gold,
                    fontSize   = 16.sp
                )
            },
            text = {
                Column {
                    DefaultTranslations.list.forEach { trans ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTranslationChange(trans)
                                    showTranslationDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    trans.abbreviation,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 15.sp,
                                    color      = if (trans.id == selectedTranslation.id)
                                        gold else textPrimary
                                )
                                Text(
                                    "${trans.name} · ${trans.language}",
                                    fontSize = 12.sp,
                                    color    = textMuted
                                )
                            }
                            if (trans.id == selectedTranslation.id) {
                                Icon(
                                    Icons.Default.Check,
                                    null,
                                    tint     = gold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = borderColor)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTranslationDialog = false }) {
                    Text("Close", color = gold)
                }
            }
        )
    }

    // ── Font size dialog ──────────────────────────────
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            containerColor   = bg3,
            title = {
                Text(
                    "✦  VERSE FONT SIZE",
                    fontFamily = FontFamily.Serif,
                    color      = gold,
                    fontSize   = 16.sp
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "\"In the beginning God created the heavens and the earth.\"",
                        fontFamily = FontFamily.Serif,
                        fontSize   = fontSize.sp,
                        color      = textPrimary,
                        lineHeight = (fontSize * 1.6f).sp
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        verticalAlignment      = Alignment.CenterVertically,
                        horizontalArrangement  = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("A", fontSize = 12.sp, color = textMuted)
                        Slider(
                            value         = fontSize,
                            onValueChange = onFontSizeChange,
                            valueRange    = 14f..26f,
                            steps         = 5,
                            modifier      = Modifier.weight(1f),
                            colors        = SliderDefaults.colors(
                                thumbColor         = gold,
                                activeTrackColor   = gold,
                                inactiveTrackColor = goldDim.copy(alpha = 0.3f)
                            )
                        )
                        Text("A", fontSize = 22.sp, color = textMuted)
                    }
                    Text(
                        "${fontSize.toInt()}sp",
                        fontSize = 12.sp,
                        color    = textMuted
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("Done", color = gold)
                }
            }
        )
    }

    // ── About dialog ──────────────────────────────────
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor   = bg3,
            title = {
                Text(
                    "✝  LOGOS BIBLE",
                    fontFamily    = FontFamily.Serif,
                    color         = gold,
                    fontSize      = 18.sp,
                    letterSpacing = 2.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Version 1.0.0", color = textMuted, fontSize = 13.sp)
                    HorizontalDivider(color = borderColor)
                    Text(
                        "Scripture content provided by API.Bible. Over 2,500 Bible translations in 1,600+ languages.",
                        color = textPrimary, fontSize = 13.sp, lineHeight = 20.sp
                    )
                    HorizontalDivider(color = borderColor)
                    Text(
                        "Audio powered by Android Text-to-Speech — free and works offline.",
                        color = textPrimary, fontSize = 13.sp, lineHeight = 20.sp
                    )
                    HorizontalDivider(color = borderColor)
                    Text(
                        "Built with Kotlin + Jetpack Compose ❤️",
                        color = textMuted, fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = gold)
                }
            }
        )
    }

    // ── Main screen ───────────────────────────────────
    Scaffold(
        containerColor = bgDark,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "✝  SETTINGS",
                        fontFamily    = FontFamily.Serif,
                        fontWeight    = FontWeight.Bold,
                        fontSize      = 16.sp,
                        color         = gold,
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
        }
    ) { padding ->
        LazyColumn(
            modifier       = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // ── READING section ───────────────────────
            item {
                SettingsSectionHeader("📖  READING", gold)
            }

            item {
                SettingsCard(bg3 = bg3, borderColor = borderColor) {

                    // Dark mode toggle
                    SettingsRowToggle(
                        icon       = if (isDarkMode) Icons.Default.DarkMode
                        else Icons.Default.LightMode,
                        title      = "Dark Mode",
                        subtitle   = if (isDarkMode) "Dark theme active" else "Light theme active",
                        checked    = isDarkMode,
                        onToggle   = onToggleDarkMode,
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )

                    HorizontalDivider(color = borderColor)

                    // Font size
                    SettingsRowArrow(
                        icon       = Icons.Default.FormatSize,
                        title      = "Verse Font Size",
                        subtitle   = "${fontSize.toInt()}sp — tap to change",
                        onClick    = { showFontDialog = true },
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )

                    HorizontalDivider(color = borderColor)

                    // Translation
                    SettingsRowArrow(
                        icon       = Icons.Default.Translate,
                        title      = "Bible Translation",
                        subtitle   = "${selectedTranslation.abbreviation} — ${selectedTranslation.name}",
                        onClick    = { showTranslationDialog = true },
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )
                }
            }

            // ── AUDIO section ─────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                SettingsSectionHeader("🎧  AUDIO", gold)
            }

            item {
                SettingsCard(bg3 = bg3, borderColor = borderColor) {
                    SettingsRowInfo(
                        icon       = Icons.Default.RecordVoiceOver,
                        title      = "Text-to-Speech",
                        subtitle   = "Free · Works offline · Android built-in",
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )
                    HorizontalDivider(color = borderColor)
                    SettingsRowInfo(
                        icon       = Icons.Default.Language,
                        title      = "TTS Language",
                        subtitle   = "English (US) — change in phone Settings → Accessibility → TTS",
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )
                }
            }

            // ── ABOUT section ─────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                SettingsSectionHeader("ℹ  ABOUT", gold)
            }

            item {
                SettingsCard(bg3 = bg3, borderColor = borderColor) {
                    SettingsRowArrow(
                        icon       = Icons.Default.Info,
                        title      = "About Logos Bible",
                        subtitle   = "Version 1.0.0 · api.bible",
                        onClick    = { showAboutDialog = true },
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )
                    HorizontalDivider(color = borderColor)
                    SettingsRowInfo(
                        icon       = Icons.Default.Book,
                        title      = "Scripture Source",
                        subtitle   = "API.Bible — 2,500+ translations in 1,600+ languages",
                        gold       = gold,
                        textPrimary = textPrimary,
                        textMuted  = textMuted
                    )
                }
            }

            // ── Daily verse preview ───────────────────
            item {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = CardDefaults.cardColors(containerColor = bg3),
                    border   = BorderStroke(1.dp, goldDim.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "✦  FONT PREVIEW  ✦",
                            fontSize      = 10.sp,
                            fontFamily    = FontFamily.Serif,
                            letterSpacing = 3.sp,
                            color         = gold
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "\"For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life.\"",
                            fontFamily = FontFamily.Serif,
                            fontSize   = fontSize.sp,
                            color      = textPrimary,
                            lineHeight = (fontSize * 1.6f).sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "— John 3:16",
                            fontSize   = (fontSize * 0.7f).sp,
                            color      = textMuted,
                            fontFamily = FontFamily.Serif
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ── Reusable Settings components ─────────────────────

@Composable
private fun SettingsSectionHeader(title: String, gold: Color) {
    Text(
        title,
        fontSize      = 10.sp,
        fontFamily    = FontFamily.Serif,
        letterSpacing = 2.sp,
        color         = gold,
        modifier      = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
    )
}

@Composable
private fun SettingsCard(
    bg3: Color,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = bg3),
        border   = BorderStroke(1.dp, borderColor)
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsRowToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    gold: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = gold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = textPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = textMuted)
        }
        Switch(
            checked         = checked,
            onCheckedChange = { onToggle() },
            colors          = SwitchDefaults.colors(
                checkedThumbColor   = Color(0xFF0D0B08),
                checkedTrackColor   = gold,
                uncheckedThumbColor = textMuted,
                uncheckedTrackColor = Color(0xFF2A2520)
            )
        )
    }
}

@Composable
private fun SettingsRowArrow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    gold: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = gold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = textPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = textMuted)
        }
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            null,
            tint     = textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsRowInfo(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gold: Color,
    textPrimary: Color,
    textMuted: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = gold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = textPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = textMuted, lineHeight = 18.sp)
        }
    }
}