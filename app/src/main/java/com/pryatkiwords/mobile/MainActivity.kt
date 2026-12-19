package com.pryatkiwords.mobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch

private enum class Screen { HOME, PLAY, COLLECTION, SHOP, PROFILE, ACHIEVEMENTS, CHESTS, FEATURES, WORLDS }

private val Void = Color(0xFF080714)
private val Deep = Color(0xFF111027)
private val CardA = Color(0xFF1A1836)
private val CardB = Color(0xFF24204A)
private val Purple = Color(0xFF9A7BFF)
private val Lilac = Color(0xFFC9B9FF)
private val Aqua = Color(0xFF63E4E8)
private val Gold = Color(0xFFFFD477)
private val TextMuted = Color(0xFFAAA6C9)
private val Pink = Color(0xFFFF83C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 7, 20)
        window.navigationBarColor = android.graphics.Color.rgb(8, 7, 20)
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        val catalog = GameCatalog.load(this)
        setContent { WordsApp(catalog) }
    }
}

@Composable
private fun WordsApp(catalog: GameCatalog) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var game by remember { mutableStateOf(GameStorage.load(context)) }
    var screen by remember { mutableStateOf(Screen.HOME) }
    var toast by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    fun update(next: GameState) {
        var enriched = next
        val wordsDelta = (next.totalWords - game.totalWords).coerceAtLeast(0)
        val levelsDelta = (next.totalLevels - game.totalLevels).coerceAtLeast(0)
        val bonusDelta = (next.totalBonus - game.totalBonus).coerceAtLeast(0)
        val comboDelta = (next.maxCombo - game.maxCombo).coerceAtLeast(0)
        if (wordsDelta > 0) enriched = GameFeatures.progress(enriched, "words", wordsDelta)
        if (levelsDelta > 0) enriched = GameFeatures.progress(enriched, "levels", levelsDelta)
        if (bonusDelta > 0) enriched = GameFeatures.progress(enriched, "bonus_words", bonusDelta)
        if (comboDelta > 0) enriched = GameFeatures.progress(enriched, "combo", next.maxCombo)
        if (levelsDelta > 0 && !next.hintsUsedThisLevel) enriched = GameFeatures.progress(enriched, "no_hints", levelsDelta)
        enriched = GameFeatures.ensure(enriched)
        enriched = GameEngine.applyAchievementRewards(catalog, game, enriched)
        val (rewarded, rewardMessages) = GameWorlds.applyCollectionRewards(catalog, enriched)
        enriched = rewarded
        if (rewardMessages.isNotEmpty()) toast = rewardMessages.joinToString(" · ")
        game = enriched
        GameStorage.save(context, enriched)
    }
    LaunchedEffect(Unit) {
        val today = java.time.LocalDate.now().toString()
        val updatedStreak = GameFeatures.ensure(GameEngineAdvanced.updateStreak(game, today))
        update(updatedStreak)
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(GameStorage.export(game)) } }.onSuccess { toast = "Сохранение экспортировано" }.onFailure { toast = "Не удалось сохранить файл" }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) runCatching { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Файл не прочитан") }
            .onSuccess { raw -> runCatching { update(GameStorage.importSave(context, raw, catalog)); toast = "Прогресс перенесён!" }.onFailure { toast = "Файл сохранения не распознан" } }
            .onFailure { toast = "Не удалось открыть файл" }
    }
    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, secondary = Aqua, background = Void, surface = CardA, onSurface = Color.White)) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF17143B), Void, Color(0xFF091D2A))))) {
            Column(Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = { (fadeIn(tween(220)) + scaleIn(initialScale = .985f, animationSpec = tween(220))) togetherWith fadeOut(tween(150)) },
                    label = "navigation"
                ) { target ->
                    when (target) {
                        Screen.HOME -> HomeScreen(
                            catalog, game,
                            onPlay = { screen = Screen.PLAY },
                            onCollection = { screen = Screen.COLLECTION },
                            onShop = { screen = Screen.SHOP },
                            onProfile = { screen = Screen.PROFILE },
                            onAchievements = { screen = Screen.ACHIEVEMENTS },
                            onChests = { screen = Screen.CHESTS },
                            onFeatures = { screen = Screen.FEATURES },
                            onWorlds = { screen = Screen.WORLDS },
                            onGolden = {
                                val result = GameEngineAdvanced.startGoldenLevel(catalog, game, java.time.LocalDate.now().toString())
                                if (result.kind == "started") { update(result.state); screen = Screen.PLAY } else toast = result.message
                            },
                            onSecret = {
                                val result = GameEngineAdvanced.startSecretLevel(catalog, game)
                                if (result.kind == "started") { update(result.state); screen = Screen.PLAY } else toast = result.message
                            }
                        )
                        Screen.PLAY -> PlayScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.COLLECTION -> CollectionScreen(catalog, game, ::update, { screen = Screen.HOME })
                        Screen.SHOP -> ShopScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.PROFILE -> ProfileScreen(catalog, game, { screen = Screen.ACHIEVEMENTS }, { exportLauncher.launch("pryatki-words-save.json") }, { importLauncher.launch(arrayOf("application/json", "text/plain")) }, { screen = Screen.HOME })
                        Screen.ACHIEVEMENTS -> AchievementsScreen(catalog, game, { screen = Screen.PROFILE })
                        Screen.CHESTS -> ChestScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.FEATURES -> FeatureHubScreen(game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.WORLDS -> AdventureMapScreen(game, catalog, ::update, { toast = it }, { screen = Screen.HOME })
                    }
                }
                if (screen != Screen.PLAY) BottomBar(screen) { screen = it }
            }
            if (toast.isNotBlank()) {
                LaunchedEffect(toast) { kotlinx.coroutines.delay(1900); toast = "" }
                Box(Modifier.align(Alignment.TopCenter).padding(top = 12.dp).clip(CircleShape).background(CardB).border(1.dp, Purple.copy(alpha = .5f), CircleShape).padding(horizontal = 18.dp, vertical = 11.dp)) {
                    Text(toast, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(catalog: GameCatalog, game: GameState, onPlay: () -> Unit, onCollection: () -> Unit, onShop: () -> Unit, onProfile: () -> Unit, onAchievements: () -> Unit, onChests: () -> Unit, onFeatures: () -> Unit, onWorlds: () -> Unit, onGolden: () -> Unit, onSecret: () -> Unit) {
    val petsComplete = game.ownedPets.size >= catalog.pets.size
    val framesComplete = game.ownedFrames.size >= catalog.frames.size
    LazyColumn(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF287DEB), Color(0xFF79C9FF), Color(0xFFB5E8FF), Color(0xFF7BCB91)))),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF243E9B), Color(0xFF405FD0)))).border(2.dp, Color.White.copy(.45f), RoundedCornerShape(24.dp)).clickable(onClick = onProfile).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(62.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Color(0xFFC28BFF), Color(0xFF6D48D8)))).border(2.dp, Color.White, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    PetArtwork(game.selectedPet.ifBlank { "fox" }, size = 49.dp)
                }
                Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(game.playerName.ifBlank { "Игрок" }, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Text("Ур. \${game.playerLevel} • \${rankName(game.playerLevel)}", color = Color(0xFFE5DCFF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    ProgressBar(game.levelXp / 100f, Color(0xFFFFD84D))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🪙 \${game.coins}", color = Color(0xFFFFE36E), fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("МОНЕТЫ", color = Color.White.copy(.8f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Column(Modifier.weight(1f).heightIn(min = 104.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFFB8D5FF), Color(0xFF7E9FF4)))).border(2.dp, Color.White.copy(.8f), RoundedCornerShape(22.dp)).clickable(onClick = onFeatures).padding(12.dp), verticalArrangement = Arrangement.Center) {
                    Text("📋  ЗАДАНИЯ", color = Color(0xFF252F80), fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text("Рулетка • титулы • бонусы", color = Color(0xFF303A8B), fontSize = 10.sp)
                    Text("Открыть задания  ›", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Column(Modifier.weight(1f).heightIn(min = 104.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFFFFE5A0), Color(0xFFFFB94E)))).border(2.dp, Color.White.copy(.85f), RoundedCornerShape(22.dp)).clickable(onClick = onChests).padding(12.dp), verticalArrangement = Arrangement.Center) {
                    Text("🎁  СУНДУКИ", color = Color(0xFF74400E), fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text("\${game.pendingChests.size} наград ждут", color = Color(0xFF855016), fontSize = 10.sp)
                    Text("Открыть  ›", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.verticalGradient(listOf(Color(0xFF6655D8), Color(0xFF4438A8), Color(0xFF292C86)))).border(2.dp, Color.White.copy(.75f), RoundedCornerShape(28.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ТВОЁ ПРИКЛЮЧЕНИЕ", color = Color(0xFFE2D9FF), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("Мир слов", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("Уровень \${game.levelIndex + 1}", color = Color.White.copy(.85f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.size(86.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFFFFE9A8), Color(0xFF9B80F4), Color(0xFF5141B4)))).border(3.dp, Color.White.copy(.8f), CircleShape), contentAlignment = Alignment.Center) {
                        PetArtwork(game.selectedPet.ifBlank { "fox" }, size = 65.dp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ПРОГРЕСС УРОВНЕЙ", color = Color(0xFFE4DEFF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("\${game.totalLevels} пройдено", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                ProgressBar((game.totalLevels.toFloat() / catalog.levels.size.coerceAtLeast(1)).coerceIn(0f, 1f), Color(0xFFFFD85A))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    MiniStat("🔤", "\${game.totalWords}", "СЛОВА", Modifier.weight(1f))
                    MiniStat("⭐", "\${game.totalBonus}", "БОНУСЫ", Modifier.weight(1f))
                    MiniStat("🏆", "\${game.achievements.size}", "НАГРАДЫ", Modifier.weight(1f))
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFFFE45C), Color(0xFFFFB72D), Color(0xFFFF8E24)))).border(3.dp, Color.White.copy(.9f), RoundedCornerShape(26.dp)).clickable(onClick = onPlay).padding(horizontal = 18.dp, vertical = 17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("▶", color = Color.White, fontSize = 32.sp)
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text("ИГРАТЬ", color = Color(0xFF7B3A13), fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("Продолжить • уровень \${game.levelIndex + 1}", color = Color(0xFF8A4B1B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("✦", color = Color.White, fontSize = 31.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                FeatureTile("🏅", "Золотой уровень", "Ежедневный вызов ×3", Modifier.weight(1f), onGolden)
                FeatureTile("🌀", "Секретный портал", if (game.savedMainJson.isNotBlank()) "Продолжить испытание" else "Особые испытания", Modifier.weight(1f), onSecret)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xFF3558B9).copy(.92f)).border(2.dp, Color.White.copy(.7f), RoundedCornerShape(22.dp)).clickable(onClick = onWorlds).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🗺️", fontSize = 32.sp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text("КАРТА МИРОВ", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    Text("\${game.completedLevelIds.size} уровней отмечено • задания миров", color = Color.White.copy(.82f), fontSize = 10.sp)
                }
                Text("›", color = Color.White, fontSize = 27.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureTile("🐾", "Питомцы", "\${game.ownedPets.size} / \${catalog.pets.size} собрано", Modifier.weight(1f), onCollection)
                FeatureTile("🖼️", "Рамки", "\${game.ownedFrames.size} / \${catalog.frames.size} собрано", Modifier.weight(1f), onCollection)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureTile("🏆", "Достижения", "\${game.achievements.size} открыто", Modifier.weight(1f), onAchievements)
                FeatureTile("✨", "Магазин", "Новые питомцы и рамки", Modifier.weight(1f), onShop)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureTile("🎁", "Сундуки", "\${game.pendingChests.size} наград", Modifier.weight(1f), onChests)
                FeatureTile("🎯", "События", "Рулетка • титулы • сезон", Modifier.weight(1f), onFeatures)
            }
        }
        item {
            Text("ПРЯТКИ WORDS • \${catalog.levels.size} уровней • \${catalog.pets.size} питомцев • \${catalog.frames.size} рамок",
                color = Color(0xFF244C72), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}
@Composable
private fun PlayScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    val level = GameEngineAdvanced.currentLevel(catalog, game) ?: return
    val crossword = remember(game.levelIndex, level.words) { CrosswordBuilder.build(level.words) }
    var selected by remember(game.levelIndex, level.letters, level.words, game.isGoldenLevel, game.isSecretLevel) { mutableStateOf(emptyList<Int>()) }
    var shuffled by remember(game.levelIndex, level.letters, game.isGoldenLevel, game.isSecretLevel) { mutableStateOf(level.letters.indices.toList().shuffled()) }
    val selectedWord = selected.joinToString("") { level.letters[it] }
    val latestSelectedWord by rememberUpdatedState(selectedWord)
    val latestGame by rememberUpdatedState(game)
    val progress = if (level.words.isEmpty()) 0f else game.found.size.toFloat() / level.words.size
    val density = androidx.compose.ui.platform.LocalDensity.current
    val hitRadius = with(density) { 32.dp.toPx() }
    val wheelSize = 190.dp
    val wheelCenter = 95.dp
    val wheelRadius = 65.dp

    fun nearestLetter(point: Offset, width: Float, height: Float): Int? {
        val cx = width / 2f
        val cy = height / 2f
        val radius = width * .34f
        var bestIndex: Int? = null
        var bestDistance = Float.MAX_VALUE
        shuffled.forEachIndexed { slot, actualIndex ->
            val angle = -Math.PI / 2.0 + 2.0 * Math.PI * slot / shuffled.size
            val x = cx + kotlin.math.cos(angle).toFloat() * radius
            val y = cy + kotlin.math.sin(angle).toFloat() * radius
            val distance = (point - Offset(x, y)).getDistance()
            if (distance < bestDistance) {
                bestDistance = distance
                bestIndex = actualIndex
            }
        }
        return bestIndex.takeIf { bestDistance <= hitRadius }
    }

    fun submitSelection() {
        if (selected.isEmpty()) return
        val wordAtRelease = latestSelectedWord
        val result = GameEngine.submit(catalog, latestGame, wordAtRelease)
        if (result.kind != "error") onUpdate(result.state)
        notify(result.message)
        selected = emptyList()
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Lilac, fontSize = 32.sp, modifier = Modifier.clickable(onClick = onBack))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                val secretPending = GameEngineAdvanced.isSecretCompletionPending(game)
                Text(
                    when {
                        game.isGoldenLevel -> "🏆 ЗОЛОТОЙ УРОВЕНЬ"
                        game.isSecretLevel || secretPending -> "🌀 СЕКРЕТНОЕ ИСПЫТАНИЕ"
                        else -> "ГЛАВА ${game.levelIndex + 1}"
                    },
                    color = if (game.isGoldenLevel || game.isSecretLevel || secretPending) Gold else Aqua,
                    fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                )
            }
            CoinPill(game.coins)
        }
        GlassCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("НАЙДЕНО СЛОВ", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("${game.found.size} / ${level.words.size}", color = Aqua, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            ProgressBar(progress, Aqua)
            Text("Бонусных слов: ${game.foundBonus.size}", color = Gold, fontSize = 11.sp)
        }
        GlassCard(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("КРОССВОРД", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("${crossword.rows} × ${crossword.cols}", color = TextMuted, fontSize = 9.sp)
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val rows = crossword.rows.coerceAtLeast(1)
                val cols = crossword.cols.coerceAtLeast(1)
                val cellSize = minOf(29.dp, maxWidth / cols, maxHeight / rows)
                Column(Modifier.width(cellSize * cols).height(cellSize * rows), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(rows) { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(cols) { col ->
                                val key = (row + crossword.minRow) to (col + crossword.minCol)
                                val letter = crossword.cells[key]
                                val cellKey = "${key.first},${key.second}"
                                val hinted = cellKey in game.hintedCells
                                val revealed = letter != null && (hinted || crossword.placements.any { placement ->
                                    placement.word in game.found && (0 until placement.word.length).any { i ->
                                        (if (placement.vertical) placement.row + i else placement.row) == key.first &&
                                            (if (placement.vertical) placement.col else placement.col + i) == key.second
                                    }
                                })
                                Box(
                                    Modifier.size(cellSize).clip(RoundedCornerShape(5.dp))
                                        .background(if (letter == null) Color.Transparent else if (revealed) Color(0xFF278F98) else Color(0xFF211E3D))
                                        .border(if (letter == null) 0.dp else 1.dp, if (revealed) Aqua.copy(.65f) else Color.White.copy(.07f), RoundedCornerShape(5.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (revealed && letter != null) Text(letter, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        GlassCard(Modifier.weight(1f)) {
            Text(selectedWord.ifBlank { "ПРОВЕДИ ПО БУКВАМ" }, color = if (selected.isEmpty()) TextMuted else Gold, fontSize = 22.sp, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            BoxWithConstraints(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val wheelSize = minOf(190.dp, maxWidth, maxHeight)
                val wheelCenter = wheelSize / 2
                val wheelRadius = wheelSize * .34f
                val letterSize = minOf(44.dp, wheelSize * .24f)
                Box(
                    Modifier.size(wheelSize).pointerInput(level.letters, shuffled, game.levelIndex, wheelSize) {
                        detectDragGestures(
                            onDragStart = { point ->
                                nearestLetter(point, size.width.toFloat(), size.height.toFloat())?.let { index ->
                                    if (index !in selected) selected = selected + index
                                }
                            },
                            onDrag = { change, _ ->
                                nearestLetter(change.position, size.width.toFloat(), size.height.toFloat())?.let { index ->
                                    if (selected.lastOrNull() != index) {
                                        selected = if (selected.size >= 2 && selected[selected.lastIndex - 1] == index) selected.dropLast(1)
                                        else if (index !in selected) selected + index else selected
                                    }
                                }
                                change.consume()
                            },
                            onDragEnd = { submitSelection() },
                            onDragCancel = { selected = emptyList() }
                        )
                    },
                    contentAlignment = Alignment.TopStart
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val points = selected.mapNotNull { actual ->
                            val slot = shuffled.indexOf(actual)
                            if (slot < 0) null else {
                                val angle = -Math.PI / 2.0 + 2.0 * Math.PI * slot / shuffled.size
                                Offset(size.width / 2f + kotlin.math.cos(angle).toFloat() * size.width * .34f,
                                    size.height / 2f + kotlin.math.sin(angle).toFloat() * size.height * .34f)
                            }
                        }
                        points.zipWithNext().forEach { (a, b) ->
                            drawLine(Aqua.copy(alpha = .85f), a, b, strokeWidth = 7.dp.toPx())
                        }
                    }
                    shuffled.forEachIndexed { slot, actualIndex ->
                        val angle = -Math.PI / 2.0 + 2.0 * Math.PI * slot / shuffled.size
                        val x = wheelCenter + wheelRadius * kotlin.math.cos(angle).toFloat() - letterSize / 2
                        val y = wheelCenter + wheelRadius * kotlin.math.sin(angle).toFloat() - letterSize / 2
                        val active = actualIndex in selected
                        Box(
                            Modifier.offset(x = x, y = y).size(letterSize)
                                .shadow(if (active) 12.dp else 5.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (active) Brush.linearGradient(listOf(Aqua, Purple)) else Brush.linearGradient(listOf(Color(0xFF393064), Color(0xFF211D43))))
                                .border(1.5.dp, if (active) Color.White else Lilac.copy(.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(level.letters[actualIndex], color = Color.White, fontSize = (letterSize.value * .46f).sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameActionButton("↺", "СБРОС", Modifier.weight(1f), listOf(Color(0xFF55408D), Color(0xFF33245E)), enabled = !game.levelCompleted) {
                    selected = emptyList()
                }
                GameActionButton("✦", "МЕШАТЬ", Modifier.weight(1f), listOf(Color(0xFF236F89), Color(0xFF23476F)), enabled = !game.levelCompleted) {
                    shuffled = shuffled.shuffled()
                    selected = emptyList()
                }
                GameActionButton("💡", "ПОДСКАЗКА · ${game.hints}", Modifier.weight(1.25f), listOf(Color(0xFF98702C), Color(0xFF65401E)), enabled = !game.levelCompleted) {
                    val result = GameEngineAdvanced.revealLetter(game, crossword)
                    if (result.kind == "letter_hint") onUpdate(result.state)
                    notify(result.message)
                }
            }
        }
        if (game.foundBonus.isNotEmpty()) {
            Text("БОНУСЫ: ${game.foundBonus.joinToString(" • ")}", color = Gold, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }

    if (game.levelCompleted) {
        val secretPending = GameEngineAdvanced.isSecretCompletionPending(game)
        val isSpecial = game.isGoldenLevel || secretPending
        val isLastMainLevel = !isSpecial && game.levelIndex >= catalog.levels.lastIndex
        CompletionDialog(
            game = game,
            onNext = {
                when {
                    isSpecial -> {
                        val result = GameEngineAdvanced.finishSpecialAndReturn(game)
                        if (result.kind == "returned") {
                            onUpdate(result.state)
                            selected = emptyList()
                            val restored = GameEngineAdvanced.currentLevel(catalog, result.state)
                            shuffled = restored?.letters?.indices?.toList()?.shuffled() ?: emptyList()
                            notify("Основной уровень восстановлен")
                        } else notify(result.message)
                    }
                    isLastMainLevel -> {
                        notify("Ты прошёл все уровни! Отличный результат!")
                        onBack()
                    }
                    else -> {
                        val nextState = GameEngine.nextLevel(catalog, game)
                        onUpdate(nextState)
                        selected = emptyList()
                        val nextLevel = GameEngineAdvanced.currentLevel(catalog, nextState)
                        shuffled = nextLevel?.letters?.indices?.toList()?.shuffled() ?: emptyList()
                        notify("Следующий уровень открыт!")
                    }
                }
            }
        )
    }
}

@Composable
private fun GameActionButton(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    gradient: List<Color>,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .height(52.dp)
            .shadow(if (enabled) 9.dp else 0.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(gradient.map { it.copy(alpha = if (enabled) 1f else .45f) }))
            .border(1.dp, Color.White.copy(if (enabled) .20f else .07f), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White.copy(if (enabled) 1f else .55f), fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = .35.sp, maxLines = 1)
    }
}

@Composable
private fun CompletionDialog(game: GameState, onNext: () -> Unit) {
    val secret = GameEngineAdvanced.isSecretCompletionPending(game)
    val golden = game.isGoldenLevel
    val accent = when {
        secret -> Color(0xFF9B80FF)
        golden -> Gold
        else -> Aqua
    }
    val title = when {
        secret -> "Испытание пройдено!"
        golden -> "Золотой уровень!"
        else -> "Уровень пройден!"
    }
    val subtitle = when {
        secret -> "Портал покорён. Секретный сундук уже ждёт тебя."
        golden -> "Блестящая победа! Ежедневное испытание завершено."
        else -> "Отличная работа! Все слова найдены."
    }
    val emblem = when {
        secret -> "🌀"
        golden -> "🏆"
        else -> "🏅"
    }

    Dialog(onDismissRequest = { }) {
        Box(
            Modifier
                .fillMaxWidth()
                .shadow(30.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF30265F), Color(0xFF1B193D), Color(0xFF101A32))
                    )
                )
                .border(1.dp, accent.copy(alpha = .55f), RoundedCornerShape(30.dp))
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Box(Modifier.size(94.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.fillMaxSize()
                            .shadow(18.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(accent.copy(.42f), accent.copy(.10f), Color.Transparent)))
                            .border(1.5.dp, accent.copy(.75f), CircleShape)
                    )
                    Text(emblem, fontSize = 48.sp)
                }
                Text(
                    "ПОБЕДА",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Text(
                    title,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    subtitle,
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompletionStat("🔤", "${game.found.size}", "СЛОВА", Modifier.weight(1f))
                    CompletionStat("⭐", "${game.foundBonus.size}", "БОНУСЫ", Modifier.weight(1f))
                    CompletionStat("🪙", "${game.coins}", "МОНЕТЫ", Modifier.weight(1f))
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(15.dp, RoundedCornerShape(19.dp))
                        .clip(RoundedCornerShape(19.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF40C9C6), Color(0xFF7662E8), Color(0xFFB05CD6))
                            )
                        )
                        .border(1.dp, Color.White.copy(.28f), RoundedCornerShape(19.dp))
                        .clickable(onClick = onNext)
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Следующий уровень", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Text("➜", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
                Text(
                    "Прогресс сохранён автоматически",
                    color = Color.White.copy(.42f),
                    fontSize = 9.sp,
                    letterSpacing = .5.sp
                )
            }
            if (GameFeatures.snowEnabled(game)) SnowfallOverlay(Modifier.matchParentSize())
        }
    }
}

@Composable
private fun CompletionStat(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(.055f))
            .border(1.dp, Color.White.copy(.08f), RoundedCornerShape(15.dp))
            .padding(vertical = 11.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text("$icon  $value", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
        Text(label, color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
    }
}

@Composable
private fun CollectionScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("ТВОЯ КОЛЛЕКЦИЯ", "Питомцы и рамки", onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            item {
                Eyebrow("ПИТОМЦЫ • ${game.ownedPets.size} / ${catalog.pets.size}")
                Text(if (game.petsCollectionRewardClaimed) "✓ Награда за всех питомцев получена" else "Полная коллекция: +1500 🪙", color = Gold, fontSize = 10.sp)
            }
            items(catalog.pets) { pet ->
                CollectionItem(pet.emoji, pet.name, if (pet.id in game.ownedPets) "${pet.desc}\nУровень ${GameEngine.petLevel(game, pet.id)} / 10 • ${GameEngine.petXpProgress(game, pet.id)} / 100 XP" else pet.desc, pet.id in game.ownedPets, pet.id == game.selectedPet, petId = pet.id) {
                    if (pet.id in game.ownedPets) onUpdate(game.copy(selectedPet = if (game.selectedPet == pet.id) "" else pet.id))
                }
            }
            item { Spacer(Modifier.height(8.dp)); Eyebrow("РАМКИ • ${game.ownedFrames.size} / ${catalog.frames.size}"); Text(if (game.framesCollectionRewardClaimed) "✓ Награда за все рамки получена" else "Полная коллекция: +1000 🪙", color = Gold, fontSize = 10.sp) }
            items(catalog.frames) { frame ->
                CollectionItem(frame.emoji, frame.name, "Косметическое оформление профиля", frame.id in game.ownedFrames, frame.id == game.selectedFrame, frameId = frame.id) {
                    if (frame.id in game.ownedFrames) onUpdate(game.copy(selectedFrame = if (game.selectedFrame == frame.id) "" else frame.id))
                }
            }
        }
    }
}

@Composable
private fun ShopScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("МАГАЗИН", "Открой новых спутников и эффекты", onBack)
        CoinPill(game.coins)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp)) {
            item { Eyebrow("ПИТОМЦЫ • 1 500 МОНЕТ") }
            items(catalog.pets) { pet ->
                val owned = pet.id in game.ownedPets
                ShopItem(pet.emoji, pet.name, pet.desc, 1500, owned, game.coins >= 1500, petId = pet.id) {
                    if (!owned && game.coins >= 1500) { onUpdate(game.copy(coins = game.coins - 1500, ownedPets = game.ownedPets + pet.id)); notify("${pet.name} теперь твой!") }
                    else if (!owned) notify("Не хватает монет")
                }
            }
            item { Spacer(Modifier.height(8.dp)); Eyebrow("РАМКИ И ЭФФЕКТЫ") }
            items(catalog.frames) { frame ->
                val owned = frame.id in game.ownedFrames
                val price = frame.price.coerceAtLeast(1000)
                ShopItem(frame.emoji, frame.name, if (frame.shopOnly) "Рамка с визуальным эффектом" else "Косметическая рамка", price, owned, game.coins >= price, frameId = frame.id) {
                    if (!owned && game.coins >= price) { onUpdate(game.copy(coins = game.coins - price, ownedFrames = game.ownedFrames + frame.id)); notify("${frame.name} куплена!") }
                    else if (!owned) notify("Не хватает монет")
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(catalog: GameCatalog, game: GameState, onAchievements: () -> Unit, onExport: () -> Unit, onImport: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeader("ПРОФИЛЬ", "Твой путь в мире слов", onBack)
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(82.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(70.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Purple, CardB))), contentAlignment = Alignment.Center) { PetArtwork(game.selectedPet.ifBlank { "fox" }, size = 58.dp) }
                    if (game.selectedFrame.isNotBlank()) FrameArtwork(game.selectedFrame, Modifier.fillMaxSize(), 82.dp, circular = true)
                    else Box(Modifier.fillMaxSize().border(2.dp, Lilac, CircleShape))
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(game.playerName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("${rankName(game.playerLevel)} • уровень ${game.playerLevel}", color = Aqua, fontSize = 11.sp)
                    Text("Игровой уровень ${game.levelIndex + 1}", color = TextMuted, fontSize = 10.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat("🔤", "${game.totalWords}", "СЛОВ")
            MiniStat("🏁", "${game.totalLevels}", "УРОВНЕЙ", Modifier.weight(1f))
            MiniStat("🪙", "${game.totalCoinsEarned}", "ЗАРАБОТАНО", Modifier.weight(1f))
        }
        ActionRow("🏆", "Достижения", "${game.achievements.size} открыто", onAchievements)
        ActionRow("📤", "Экспорт сохранения", "Сохранить прогресс в JSON", onExport)
        ActionRow("📥", "Импорт сохранения", "Перенести сохранение браузерной версии", onImport)
        Text("Импорт не удаляет исходное сохранение в браузере.", color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun ChestScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("СУНДУКИ", "Награды за пройденные уровни", onBack)
        CoinPill(game.coins)
        if (game.pendingChests.isEmpty()) {
            GlassCard { Text("🎁", fontSize = 42.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center); Text("Пока сундуков нет", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center); Text("Проходи уровни: за каждый ждёт сундук, а каждый пятый — золотой!", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(game.pendingChests, key = { it.id }) { chest ->
                    val gold = chest.kind == "gold"; val secret = chest.kind == "secret"
                    GlassCard { Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (secret) "🌌" else if (gold) "🟨" else "🎁", fontSize = 34.sp)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(if (secret) "Секретный сундук" else if (gold) "Золотой сундук" else "Сундук уровня", color = if (gold || secret) Gold else Color.White, fontWeight = FontWeight.Bold)
                            Text(if (secret) "Редкие предметы и крупная награда" else if (gold) "100–200 монет и 1–2 подсказки" else "35–80 монет и шанс получить подсказку", color = TextMuted, fontSize = 10.sp)
                        }
                        Button(onClick = { val result = GameEngine.openChest(catalog, game, chest.id); onUpdate(result.state); notify(result.message) }) { Text("Открыть") }
                    } }
                }
            }
        }
    }
}
@Composable
private fun AchievementsScreen(catalog: GameCatalog, game: GameState, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("ДОСТИЖЕНИЯ", "${game.achievements.size} / ${catalog.achievements.size} открыто", onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(catalog.achievements) { a ->
                val unlocked = a.id in game.achievements
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(a.icon, fontSize = 27.sp)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(a.title, color = if (unlocked) Gold else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(a.desc, color = TextMuted, fontSize = 10.sp)
                        }
                        Text(if (unlocked) "✓" else "🔒", color = if (unlocked) Aqua else TextMuted, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(current: Screen, onSelect: (Screen) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xF5111027)).border(1.dp, Color.White.copy(.05f)).padding(horizontal = 6.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        NavButton("⌂", "Главная", current == Screen.HOME) { onSelect(Screen.HOME) }
        NavButton("🐾", "Коллекция", current == Screen.COLLECTION) { onSelect(Screen.COLLECTION) }
        NavButton("✦", "Магазин", current == Screen.SHOP) { onSelect(Screen.SHOP) }
        NavButton("♙", "Профиль", current == Screen.PROFILE || current == Screen.ACHIEVEMENTS) { onSelect(Screen.PROFILE) }
    }
}
@Composable private fun NavButton(icon: String, label: String, active: Boolean, click: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = click).padding(horizontal = 14.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, color = if (active) Aqua else TextMuted, fontSize = 19.sp)
        Text(label, color = if (active) Color.White else TextMuted, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
    }
}
@Composable private fun PageHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("‹", color = Lilac, fontSize = 31.sp, modifier = Modifier.clickable(onClick = onBack))
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(subtitle, color = TextMuted, fontSize = 10.sp)
        }
    }
}
@Composable private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(CardA, Color(0xFF15142D)))).border(1.dp, Color.White.copy(.075f), RoundedCornerShape(22.dp)).padding(15.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(11.dp), content = content)
}
@Composable private fun ProgressBar(value: Float, color: Color) {
    val animated by animateFloatAsState(value.coerceIn(0f, 1f), tween(500, easing = FastOutSlowInEasing), label = "progress")
    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(.09f))) {
        Box(Modifier.fillMaxWidth(animated).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(color, Purple))))
    }
}
@Composable private fun Eyebrow(text: String) { Text(text, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp) }
@Composable private fun CoinPill(coins: Int) { Box(Modifier.clip(CircleShape).background(Color(0x332B2547)).border(1.dp, Gold.copy(.35f), CircleShape).padding(horizontal = 13.dp, vertical = 8.dp)) { Text("🪙 $coins", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) } }
@Composable private fun MiniStat(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(15.dp)).background(Color.White.copy(.055f)).padding(vertical = 10.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$icon  $value", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = TextMuted, fontSize = 8.sp, letterSpacing = .8.sp)
    }
}
@Composable private fun FeatureTile(icon: String, title: String, sub: String, modifier: Modifier, click: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(CardB, CardA))).border(1.dp, Purple.copy(.18f), RoundedCornerShape(20.dp)).clickable(onClick = click).padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(icon, fontSize = 25.sp); Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold); Text(sub, color = TextMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
@Composable private fun SmallAction(icon: String, label: String, modifier: Modifier, click: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(13.dp)).background(Color.White.copy(.06f)).clickable(onClick = click).padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, color = Lilac, fontSize = 17.sp); Text(label, color = TextMuted, fontSize = 9.sp)
    }
}
@Composable private fun CollectionItem(icon: String, title: String, desc: String, owned: Boolean, selected: Boolean, petId: String? = null, frameId: String? = null, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(if (selected) Color(0x443B3471) else CardA).border(1.dp, if (selected) Aqua.copy(.5f) else Color.White.copy(.05f), RoundedCornerShape(17.dp)).clickable(onClick = click).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (petId != null) PetArtwork(petId, size = 58.dp) else if (frameId != null) FrameArtwork(frameId, size = 58.dp) else Text(icon, fontSize = 26.sp)
        Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(desc, color = TextMuted, fontSize = 9.sp, maxLines = 2) }
        Text(if (selected) "АКТИВЕН" else if (owned) "ВЫБРАТЬ" else "ЗАКРЫТО", color = if (selected) Aqua else TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable private fun ShopItem(icon: String, title: String, desc: String, price: Int, owned: Boolean, affordable: Boolean, petId: String? = null, frameId: String? = null, buy: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardA).border(1.dp, Color.White.copy(.055f), RoundedCornerShape(17.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (petId != null) PetArtwork(petId, size = 58.dp) else if (frameId != null) FrameArtwork(frameId, size = 58.dp) else Text(icon, fontSize = 27.sp)
        Column(Modifier.weight(1f).padding(start = 11.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(desc, color = TextMuted, fontSize = 9.sp, maxLines = 2) }
        if (owned) Text("КУПЛЕНО", color = Aqua, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        else Button(onClick = buy, enabled = affordable, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple, disabledContainerColor = Color(0xFF39354E))) {
            Text("🪙 $price", fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable private fun ActionRow(icon: String, title: String, desc: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardA).clickable(onClick = click).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 23.sp); Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(desc, color = TextMuted, fontSize = 10.sp) }; Text("›", color = Purple, fontSize = 24.sp)
    }
}
private fun rankName(level: Int) = when { level >= 51 -> "Легенда"; level >= 36 -> "Архивариус"; level >= 21 -> "Эрудит"; level >= 11 -> "Словесный мастер"; level >= 6 -> "Искатель"; else -> "Новичок" }
