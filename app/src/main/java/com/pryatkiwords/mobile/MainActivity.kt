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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import kotlin.math.sin

private enum class Screen { HOME, PLAY, COLLECTION, SHOP, WINTER_SHOP, NEW_YEAR_EVENT, PROFILE, ACHIEVEMENTS, CHESTS, FEATURES, ROULETTE, WORLDS, WORD_BOOK, DAILY_CALENDAR }

private data class UiTheme(val id: String, val name: String, val bg: Color, val deep: Color, val card: Color, val cardAlt: Color, val accent: Color, val soft: Color, val secondary: Color, val muted: Color)
private object UiThemes {
    val all = listOf(
        UiTheme("default","Фиолетовая",Color(0xFF17143B),Color(0xFF080714),Color(0xFF1A1836),Color(0xFF24204A),Color(0xFF9A7BFF),Color(0xFFC9B9FF),Color(0xFF63E4E8),Color(0xFFAAA6C9)),
        UiTheme("colosseum","Колизей",Color(0xFF50331F),Color(0xFF160D08),Color(0xFF352116),Color(0xFF523522),Color(0xFFE8B87A),Color(0xFFFFD7A6),Color(0xFFD99A68),Color(0xFFC6A98D)),
        UiTheme("greatwall","Великая стена",Color(0xFF581D17),Color(0xFF170705),Color(0xFF35120F),Color(0xFF4A1D18),Color(0xFFFF987B),Color(0xFFFFC0A8),Color(0xFFE6A06C),Color(0xFFC99B91)),
        UiTheme("petra","Петра",Color(0xFF512536),Color(0xFF160912),Color(0xFF351827),Color(0xFF4A2438),Color(0xFFFF91B2),Color(0xFFFFC0D2),Color(0xFFE7A0B4),Color(0xFFC8A0AE)),
        UiTheme("machu","Мачу-Пикчу",Color(0xFF174334),Color(0xFF06140E),Color(0xFF123326),Color(0xFF1D4B38),Color(0xFF72D7A4),Color(0xFFB5F1CF),Color(0xFF80D7C0),Color(0xFFA0C7B0)),
        UiTheme("chichen","Чичен-Ица",Color(0xFF414B1C),Color(0xFF111306),Color(0xFF2B3215),Color(0xFF414A20),Color(0xFFC9E879),Color(0xFFE8F6B1),Color(0xFFB7CF75),Color(0xFFB7C09A)),
        UiTheme("taj","Тадж-Махал",Color(0xFF30366C),Color(0xFF090B1D),Color(0xFF20264D),Color(0xFF303A70),Color(0xFFA9B8FF),Color(0xFFD3DCFF),Color(0xFF83D8E9),Color(0xFFAAB3D4)),
        UiTheme("christ","Христос-Искупитель",Color(0xFF17446D),Color(0xFF061322),Color(0xFF123252),Color(0xFF1B4770),Color(0xFF78C8FF),Color(0xFFB9E4FF),Color(0xFF71E0D0),Color(0xFFA1BBD0)),
        UiTheme("savanna","Саванна",Color(0xFF65401C),Color(0xFF1A1006),Color(0xFF422B15),Color(0xFF60401F),Color(0xFFFFC45E),Color(0xFFFFE0A1),Color(0xFFE6A45C),Color(0xFFC7AE88)),
        UiTheme("night","Ночь",Color(0xFF18244F),Color(0xFF050817),Color(0xFF111A39),Color(0xFF202D59),Color(0xFFA8C8FF),Color(0xFFD7E5FF),Color(0xFF8BD7F2),Color(0xFFA7B4D1)),
        UiTheme("jungle","Джунгли",Color(0xFF164323),Color(0xFF061408),Color(0xFF12321A),Color(0xFF1D4A26),Color(0xFF9BE879),Color(0xFFD1F7B5),Color(0xFF69D8A5),Color(0xFFA7C6A0)),
        UiTheme("desert","Пустыня",Color(0xFF66501F),Color(0xFF1B1407),Color(0xFF443516),Color(0xFF604A20),Color(0xFFFFD98A),Color(0xFFFFEBC0),Color(0xFFE9B56D),Color(0xFFC8B891)),
        UiTheme("space","Космос",Color(0xFF29165B),Color(0xFF070318),Color(0xFF1B103F),Color(0xFF302064),Color(0xFFB99AFF),Color(0xFFE1D0FF),Color(0xFF76DFFF),Color(0xFFB4A6D0)),
        UiTheme("ocean","Океан",Color(0xFF0A4268),Color(0xFF03121D),Color(0xFF0B2F4A),Color(0xFF124A6D),Color(0xFF72D9FF),Color(0xFFC2F0FF),Color(0xFF6CE7D8),Color(0xFF9BBFCB)),
        UiTheme("autumn","Осень",Color(0xFF60300F),Color(0xFF190B04),Color(0xFF3D1D0B),Color(0xFF5A2D12),Color(0xFFFFA45F),Color(0xFFFFD0A8),Color(0xFFE5C06A),Color(0xFFC7A58B)),
        UiTheme("volcano","Вулкан",Color(0xFF54180B),Color(0xFF170502),Color(0xFF361008),Color(0xFF571B0D),Color(0xFFFF7845),Color(0xFFFFB39A),Color(0xFFFFC45E),Color(0xFFC99A88)),
        UiTheme("aurora","Сияние",Color(0xFF104235),Color(0xFF03130F),Color(0xFF0D3028),Color(0xFF155044),Color(0xFF7AFFC8),Color(0xFFC0FFE5),Color(0xFF79DFFF),Color(0xFF9FC7B9)),
        UiTheme("rainbow","Радуга",Color(0xFF35245D),Color(0xFF0D0719),Color(0xFF24183F),Color(0xFF3D2B66),Color(0xFFFFA8D9),Color(0xFFFFD1ED),Color(0xFF78E4F0),Color(0xFFC0AED2)),
        UiTheme("pyramids","Пирамиды",Color(0xFF6A5124),Color(0xFF1B1306),Color(0xFF453517),Color(0xFF624A20),Color(0xFFFFD88A),Color(0xFFFFEBC0),Color(0xFFE6B96C),Color(0xFFC8B891)),
        UiTheme("eiffel","Эйфелева башня",Color(0xFF382653),Color(0xFF0D0716),Color(0xFF241A3A),Color(0xFF3B2A5D),Color(0xFFC9A8FF),Color(0xFFE8D9FF),Color(0xFF83D8E9),Color(0xFFB8A9CC)),
        UiTheme("liberty","Статуя Свободы",Color(0xFF164452),Color(0xFF041319),Color(0xFF10323D),Color(0xFF1B4D5A),Color(0xFF78D8E8),Color(0xFFC3F5F5),Color(0xFF83D6FF),Color(0xFFA4C4C9)),
        UiTheme("bigben","Биг-Бен",Color(0xFF4C263A),Color(0xFF140710),Color(0xFF321A29),Color(0xFF512A40),Color(0xFFE8A8C8),Color(0xFFFFD6E8),Color(0xFFA8C8FF),Color(0xFFC5A8B9)),
        UiTheme("windmill","Мельница",Color(0xFF514329),Color(0xFF151108),Color(0xFF372D1B),Color(0xFF55462A),Color(0xFFE8D88A),Color(0xFFFFF0B8),Color(0xFF9BD8C0),Color(0xFFC3B99A)),
        UiTheme("lighthouse","Маяк",Color(0xFF18375F),Color(0xFF050F1D),Color(0xFF122A49),Color(0xFF1B426B),Color(0xFFA8D8FF),Color(0xFFD9F0FF),Color(0xFFFFD477),Color(0xFFA9BED0))
    )
    fun get(id: String) = all.firstOrNull { it.id == id } ?: all.first()
}
private var activeUiTheme: UiTheme = UiThemes.get("default")
private var girlyThemeActive = false
private var garlandThemeActive = false
private val Void: Color get() = if (girlyThemeActive) Color(0xFF1A0914) else activeUiTheme.deep
private val Deep: Color get() = if (girlyThemeActive) Color(0xFF2A1020) else activeUiTheme.bg
private val CardA: Color get() = if (girlyThemeActive) Color(0xFF3B1A2D) else activeUiTheme.card
private val CardB: Color get() = if (girlyThemeActive) Color(0xFF54233F) else activeUiTheme.cardAlt
private val Purple: Color get() = if (girlyThemeActive) Color(0xFFFF5B9B) else activeUiTheme.accent
private val Lilac: Color get() = if (girlyThemeActive) Color(0xFFFFB6D0) else activeUiTheme.soft
private val Aqua: Color get() = if (girlyThemeActive) Color(0xFFFFDCE9) else activeUiTheme.secondary
private val Gold = Color(0xFFFFD477)
private val TextMuted: Color get() = if (girlyThemeActive) Color(0xFFD9A9BC) else activeUiTheme.muted
private val Pink: Color get() = if (girlyThemeActive) Color(0xFFFF83C5) else activeUiTheme.accent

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
        val petLevelUps = enriched.ownedPets.mapNotNull { petId ->
            val oldLevel = GameEngine.petLevel(game, petId)
            val newLevel = GameEngine.petLevel(enriched, petId)
            if (newLevel > oldLevel) catalog.pets.firstOrNull { it.id == petId }?.let { it.name to newLevel } else null
        }
        val notices = buildList {
            addAll(rewardMessages)
            petLevelUps.forEach { (name, level) -> add("🐾 $name достиг $level уровня!") }
        }
        if (notices.isNotEmpty()) toast = notices.joinToString(" · ")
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
    activeUiTheme = UiThemes.get(game.uiThemeId)
    val girly = GameFeatures.girlyEnabled(game)
    girlyThemeActive = girly
    garlandThemeActive = GameFeatures.garlandThemeEnabled(game)
    val appPrimary = if (girly) Color(0xFFFF6FA5) else Purple
    val appSecondary = if (girly) Color(0xFFFFA8C8) else Aqua
    val appBackground = if (girly) listOf(Color(0xFF35152B), Color(0xFF170A18), Color(0xFF260F25)) else listOf(activeUiTheme.bg, Void, activeUiTheme.deep)
    MaterialTheme(colorScheme = darkColorScheme(primary = appPrimary, secondary = appSecondary, background = Void, surface = if (girly) Color(0xFF2A1428) else CardA, onSurface = Color.White)) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(appBackground))) {
            Column(Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = { (fadeIn(tween(220)) + scaleIn(initialScale = .985f, animationSpec = tween(220))) togetherWith fadeOut(tween(150)) },
                    label = "navigation"
                ) { target ->
                    when (target) {
                        Screen.HOME -> HomeScreen(
                            catalog, game,
                            onUpdate = ::update,
                            notify = { toast = it },
                            onPlay = {
                                if (game.isGoldenLevel || game.isSecretLevel || game.savedMainJson.isNotBlank()) {
                                    update(GameEngineAdvanced.cancelSpecialAndReturn(game))
                                }
                                screen = Screen.PLAY
                            },
                            onCollection = { screen = Screen.PROFILE },
                            onShop = { screen = Screen.SHOP },
                            onWinterShop = { screen = Screen.NEW_YEAR_EVENT },
                            onProfile = { screen = Screen.PROFILE },
                            onAchievements = { screen = Screen.ACHIEVEMENTS },
                            onChests = { screen = Screen.CHESTS },
                            onFeatures = { screen = Screen.FEATURES },
                            onRoulette = { screen = Screen.ROULETTE },
                            onWorlds = { screen = Screen.WORLDS },
                            onWordBook = { screen = Screen.WORD_BOOK },
                            onDailyCalendar = { screen = Screen.DAILY_CALENDAR },
                            onGolden = {
                                val result = GameEngineAdvanced.startGoldenLevel(catalog, game, java.time.LocalDate.now().toString())
                                if (result.kind == "started") { update(result.state); screen = Screen.PLAY } else toast = result.message
                            },
                            onSecret = {
                                val result = GameEngineAdvanced.startSecretLevel(catalog, game)
                                if (result.kind == "started") { update(result.state); screen = Screen.PLAY } else toast = result.message
                            }
                        )
                        Screen.PLAY -> PlayScreen(catalog, game, ::update, { toast = it }, {
                            if (game.isGoldenLevel || game.isSecretLevel || game.savedMainJson.isNotBlank()) {
                                update(GameEngineAdvanced.cancelSpecialAndReturn(game))
                            }
                            screen = Screen.HOME
                        })
                        Screen.COLLECTION -> CollectionScreen(catalog, game, ::update, { screen = Screen.HOME })
                        Screen.SHOP -> ShopScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.WINTER_SHOP -> NewYearEventScreen(game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.NEW_YEAR_EVENT -> NewYearEventScreen(game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.PROFILE -> ProfileScreen(catalog, game, { screen = Screen.ACHIEVEMENTS }, { exportLauncher.launch("pryatki-words-save.json") }, { importLauncher.launch(arrayOf("application/json", "text/plain")) }, { screen = Screen.HOME }, ::update)
                        Screen.ACHIEVEMENTS -> AchievementsScreen(catalog, game, { screen = Screen.PROFILE })
                        Screen.CHESTS -> ChestScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.FEATURES -> FeatureHubScreen(game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.ROULETTE -> RouletteScreen(game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.WORLDS -> AdventureMapScreen(game, catalog, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.WORD_BOOK -> WordBookScreen(catalog, game, { screen = Screen.HOME })
                        Screen.DAILY_CALENDAR -> DailyCalendarScreen(game, ::update, { toast = it }, { screen = Screen.HOME })
                    }
                }
                if (screen != Screen.PLAY) BottomBar(screen) { screen = it }
            }
            if (GameFeatures.snowMode(game) == "always") SnowfallOverlay(Modifier.matchParentSize())
            if (toast.isNotBlank()) {
                LaunchedEffect(toast) { kotlinx.coroutines.delay(1900); toast = "" }
                Box(Modifier.align(Alignment.TopCenter).padding(top = 12.dp).clip(CircleShape).background(CardB).border(1.dp, Purple.copy(alpha = .5f), CircleShape).padding(horizontal = 18.dp, vertical = 11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        if (toast.contains("подсказ", ignoreCase = true)) HintIcon(Modifier.size(20.dp).padding(end = 3.dp))
                        Text(toast, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onPlay: () -> Unit, onCollection: () -> Unit, onShop: () -> Unit, onWinterShop: () -> Unit, onProfile: () -> Unit, onAchievements: () -> Unit, onChests: () -> Unit, onFeatures: () -> Unit, onRoulette: () -> Unit, onWorlds: () -> Unit, onWordBook: () -> Unit, onDailyCalendar: () -> Unit, onGolden: () -> Unit, onSecret: () -> Unit) {
    val level = catalog.levels.getOrNull(game.levelIndex)
    val selectedPetId = game.selectedPet.takeIf { it in game.ownedPets }
    val selectedPetLevel = selectedPetId?.let { GameEngine.petLevel(game, it) } ?: 0
    val selectedPetXp = selectedPetId?.let { GameEngine.petXpProgress(game, it) } ?: 0
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 24.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ПРЯТКИ", color = if (GameFeatures.girlyEnabled(game)) Color(0xFFFFA8C8) else Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("W O R D S   •   M O B I L E", color = Aqua, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) { CoinIcon(Modifier.size(23.dp)); Spacer(Modifier.width(6.dp)); Text("${game.coins}", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp) }
                    Text("МОНЕТЫ", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(if (GameFeatures.girlyEnabled(game)) listOf(Color(0xFF9B4777), Color(0xFF642D62), Color(0xFF3B285F)) else listOf(Color(0xFF6549B8), Color(0xFF332B72), Color(0xFF14516A)))).border(1.dp, Lilac.copy(.35f), RoundedCornerShape(30.dp)).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ТВОЯ ВСЕЛЕННАЯ СЛОВ", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Уровень ${game.levelIndex + 1}", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        }
                        if (selectedPetId != null) {
                            EquippedPetAvatar(
                                petId = selectedPetId,
                                frameId = game.selectedFrame,
                                size = 86.dp,
                                petSize = 48.dp,
                                glow = true
                            )
                        }
                    }
                    if (selectedPetId != null) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🐾 ПИТОМЕЦ • УРОВЕНЬ $selectedPetLevel / 10", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(if (selectedPetLevel >= 10) "МАКСИМУМ" else "$selectedPetXp / 100 XP", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        ProgressBar(selectedPetXp / 100f, Pink)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ОПЫТ ДО СЛЕДУЮЩЕГО УРОВНЯ", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${game.levelXp} / ${game.levelXpRequired} XP", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    ProgressBar(game.levelXp.toFloat() / game.levelXpRequired.coerceAtLeast(1), Aqua)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStat("levels", "${game.totalLevels}", "УРОВНЕЙ", Modifier.weight(1f))
                        MiniStat("wordbook", "${game.totalWords}", "СЛОВ", Modifier.weight(1f))
                        MiniStat("bonus", "${game.totalBonus}", "БОНУСНЫЕ СЛОВА", Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Eyebrow("ПРОДОЛЖИТЬ ПРИКЛЮЧЕНИЕ")
                Box(Modifier.fillMaxWidth().shadow(14.dp, RoundedCornerShape(23.dp)).clip(RoundedCornerShape(23.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF9A70FF), Color(0xFF6151D7), Color(0xFF397EAC)))).clickable(onClick = onPlay).padding(horizontal = 20.dp, vertical = 19.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ИГРАТЬ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                            Text("Собери слова из букв", color = Color.White.copy(.8f), fontSize = 12.sp)
                        }
                        Text("✦", color = Gold, fontSize = 34.sp)
                    }
                }
            }
        }
        item {
            Eyebrow("ТВОИ ВОЗМОЖНОСТИ")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFeatureTile("collection", "Коллекция", "Питомцы и рамки", Modifier.weight(1f), onCollection)
                CompactFeatureTile("shop", "Магазин", "Редкие предметы", Modifier.weight(1f), onShop)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFeatureTile("achievements", "Достижения", "${game.achievements.size} открыто", Modifier.weight(1f), onAchievements)
                CompactFeatureTile("profile", "Профиль", "Твоя статистика", Modifier.weight(1f), onProfile)
            }
        }
        item {
            val goldenPlayedToday = game.goldenLevelDate == java.time.LocalDate.now().toString()
            val secretMilestone = GameEngineAdvanced.availableSecretMilestone(game)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFeatureTile("golden", "Золотой уровень", if (goldenPlayedToday) "Уже пройден сегодня" else "Ежедневный вызов ×3", Modifier.weight(1f), onGolden)
                CompactFeatureTile("secret", "Секретный портал", when {
                    game.savedMainJson.isNotBlank() -> "Продолжи испытание"
                    secretMilestone > 0 -> "Открыт этап $secretMilestone"
                    else -> "Каждые 5 уровней"
                }, Modifier.weight(1f), onSecret)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFeatureTile("chests", "Сундуки", "${game.pendingChests.size} ожидает", Modifier.weight(1f), onChests)
                CompactFeatureTile("worlds", "Карта миров", "${game.completedLevelIds.size} уровней", Modifier.weight(1f), onWorlds)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFeatureTile("events", "События и задания", "Ежедневные и недельные", Modifier.weight(1f), onFeatures)
                CompactFeatureTile("roulette", "Рулетка", "Колесо наград", Modifier.weight(1f), onRoulette)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactFeatureTile("wordbook", "Книга слов", "${game.bookFoundWords.size} найдено", Modifier.weight(1f), onWordBook)
                CompactFeatureTile("calendar", "Календарь наград", "30 дней подарков", Modifier.weight(1f), onDailyCalendar)
            }
        }
        item { NewYearEventPanel(game, onUpdate, notify) { onWinterShop() } }

    }
}

@Composable
private fun LevelThemeBackdrop(modifier: Modifier = Modifier, levelIndex: Int, golden: Boolean, secret: Boolean) {
    val theme = UiThemes.all[(levelIndex.coerceAtLeast(0) + if (golden) 7 else if (secret) 13 else 0) % UiThemes.all.size]
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(theme.bg.copy(alpha = .92f), theme.deep.copy(alpha = .97f), Color.Black.copy(alpha = .98f))))
        val horizon = size.height * .72f
        val glow = theme.accent.copy(alpha = .12f)
        drawCircle(glow, radius = size.minDimension * .34f, center = Offset(size.width * .78f, size.height * .22f))
        val silhouette = Path().apply {
            moveTo(0f, horizon)
            when (levelIndex % 8) {
                0 -> { lineTo(size.width*.12f,horizon*.65f); lineTo(size.width*.22f,horizon*.82f); lineTo(size.width*.38f,horizon*.48f); lineTo(size.width*.52f,horizon*.78f); lineTo(size.width*.72f,horizon*.58f); lineTo(size.width,horizon*.82f) }
                1 -> { lineTo(size.width*.12f,horizon*.72f); lineTo(size.width*.2f,horizon*.3f); lineTo(size.width*.28f,horizon*.72f); lineTo(size.width*.48f,horizon*.52f); lineTo(size.width*.65f,horizon*.75f); lineTo(size.width*.82f,horizon*.4f); lineTo(size.width,horizon*.7f) }
                2 -> { lineTo(size.width*.15f,horizon*.85f); lineTo(size.width*.25f,horizon*.4f); lineTo(size.width*.35f,horizon*.85f); lineTo(size.width*.55f,horizon*.5f); lineTo(size.width*.75f,horizon*.85f); lineTo(size.width*.88f,horizon*.55f) }
                3 -> { lineTo(size.width*.1f,horizon*.6f); lineTo(size.width*.2f,horizon*.52f); lineTo(size.width*.28f,horizon*.66f); lineTo(size.width*.4f,horizon*.45f); lineTo(size.width*.54f,horizon*.68f); lineTo(size.width*.7f,horizon*.5f); lineTo(size.width,horizon*.7f) }
                4 -> { lineTo(size.width*.08f,horizon*.7f); lineTo(size.width*.18f,horizon*.4f); lineTo(size.width*.28f,horizon*.7f); lineTo(size.width*.4f,horizon*.35f); lineTo(size.width*.52f,horizon*.7f); lineTo(size.width*.7f,horizon*.42f); lineTo(size.width*.84f,horizon*.7f) }
                5 -> { lineTo(size.width*.12f,horizon*.78f); lineTo(size.width*.25f,horizon*.5f); lineTo(size.width*.4f,horizon*.78f); lineTo(size.width*.55f,horizon*.42f); lineTo(size.width*.72f,horizon*.78f); lineTo(size.width*.9f,horizon*.52f) }
                6 -> { lineTo(size.width*.1f,horizon*.68f); lineTo(size.width*.18f,horizon*.58f); lineTo(size.width*.3f,horizon*.68f); lineTo(size.width*.42f,horizon*.5f); lineTo(size.width*.58f,horizon*.68f); lineTo(size.width*.76f,horizon*.48f); lineTo(size.width,horizon*.68f) }
                else -> { lineTo(size.width*.12f,horizon*.76f); lineTo(size.width*.28f,horizon*.38f); lineTo(size.width*.44f,horizon*.76f); lineTo(size.width*.6f,horizon*.44f); lineTo(size.width*.78f,horizon*.76f); lineTo(size.width*.9f,horizon*.55f) }
            }
            lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(silhouette, Brush.verticalGradient(listOf(theme.accent.copy(alpha = .24f), theme.deep.copy(alpha = .72f)), startY = horizon * .35f, endY = size.height))
        // Fine skyline details make each level's scene feel layered rather than a flat gradient.
        for (i in 0..11) {
            val x = size.width * (i / 11f)
            val h = size.height * (.035f + ((i * 17 + levelIndex * 7) % 9) * .012f)
            drawLine(theme.soft.copy(alpha = .12f), Offset(x, horizon - h), Offset(x, horizon), strokeWidth = 1.dp.toPx())
        }
        if (levelIndex % 3 == 0 || secret) {
            for (i in 0..17) {
                val x = size.width * ((i * 37 % 97) / 97f)
                val y = size.height * ((i * 19 % 53) / 100f)
                drawCircle(theme.soft.copy(alpha = .28f), radius = (i % 3 + 1).dp.toPx(), center = Offset(x,y))
            }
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
        val radius = width * .40f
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

    Box(Modifier.fillMaxSize()) {
    LevelThemeBackdrop(Modifier.matchParentSize(), game.levelIndex, game.isGoldenLevel, game.isSecretLevel)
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
                // Include every inter-cell gap in the available space calculation.
                // Otherwise the last row/column can extend beyond the measured bounds.
                val cellGap = 2.dp
                val totalHorizontalGaps = cellGap * (cols - 1)
                val totalVerticalGaps = cellGap * (rows - 1)
                val cellWidth = ((maxWidth - totalHorizontalGaps) / cols).coerceAtLeast(1.dp)
                val cellHeight = ((maxHeight - totalVerticalGaps) / rows).coerceAtLeast(1.dp)
                val cellSize = minOf(32.dp, cellWidth, cellHeight)
                val boardWidth = cellSize * cols + totalHorizontalGaps
                val boardHeight = cellSize * rows + totalVerticalGaps
                Box(Modifier.width(boardWidth).height(boardHeight)) {
                    // Render only occupied crossword positions; empty bounding-box slots are not cells.
                    crossword.cells.forEach { (key, letter) ->
                        val row = key.first - crossword.minRow
                        val col = key.second - crossword.minCol
                        val cellKey = "${key.first},${key.second}"
                        val hinted = cellKey in game.hintedCells
                        val revealed = hinted || crossword.placements.any { placement ->
                            placement.word in game.found && (0 until placement.word.length).any { i ->
                                (if (placement.vertical) placement.row + i else placement.row) == key.first &&
                                    (if (placement.vertical) placement.col else placement.col + i) == key.second
                            }
                        }
                        Box(
                            Modifier.offset(x = (cellSize + cellGap) * col, y = (cellSize + cellGap) * row)
                                .size(cellSize).clip(RoundedCornerShape(5.dp))
                                .background(if (revealed) Color(0xFF278F98) else Color(0xFF34304F))
                                .border(
                                    1.25.dp,
                                    if (revealed) Aqua.copy(.85f) else Color(0xFF9B93BE).copy(.58f),
                                    RoundedCornerShape(5.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (revealed) Text(
                                text = letter,
                                modifier = Modifier.offset(y = 3.dp),
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = (cellSize.value * .58f).coerceIn(8f, 16f).sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip,
                                style = androidx.compose.ui.text.TextStyle(
                                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                )
                            )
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
                val wheelRadius = wheelSize * .40f
                val letterSize = minOf(38.dp, wheelSize * .21f)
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
                                Offset(size.width / 2f + kotlin.math.cos(angle).toFloat() * size.width * .40f,
                                    size.height / 2f + kotlin.math.sin(angle).toFloat() * size.height * .40f)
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
                HintActionButton("ПОДСКАЗКА · ${game.hints}", Modifier.weight(1.25f), enabled = !game.levelCompleted) {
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
        if (GameFeatures.snowMode(game) == "gameplay") SnowfallOverlay(Modifier.matchParentSize())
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
private fun HintActionButton(label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(modifier.height(52.dp).shadow(if (enabled) 9.dp else 0.dp, shape).clip(shape)
        .background(Brush.linearGradient(listOf(Color(0xFFFFD978), Color(0xFFEE9B35), Color(0xFF9B552A))))
        .border(1.dp, Color.White.copy(if (enabled) .24f else .08f), shape)
        .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        HintIcon(Modifier.size(25.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White.copy(if (enabled) 1f else .55f), fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = .3.sp, maxLines = 1)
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
private fun DepthText(
    value: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 22.sp,
    textAlign: TextAlign = TextAlign.Start
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(
            value,
            modifier = Modifier.offset(x = 0.dp, y = 2.dp),
            color = Color(0xFF17132F),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = .2.sp,
            textAlign = textAlign,
            lineHeight = fontSize * 1.18
        )
        Text(
            value,
            style = androidx.compose.ui.text.TextStyle(
                brush = Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFD8D0FF), Color(0xFF9FEFF0)))
            ),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = .2.sp,
            textAlign = textAlign,
            lineHeight = fontSize * 1.18
        )
    }
}

@Composable
private fun ProfileStat(symbol: String, value: String, label: String, modifier: Modifier = Modifier, coin: Boolean = false, onClick: (() -> Unit)? = null) {
    Column(
        (if (onClick != null) modifier.clickable(onClick = onClick) else modifier)
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF211E43), Color(0xFF17162F))))
            .border(1.dp, Purple.copy(alpha = .16f), RoundedCornerShape(18.dp))
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (coin) CoinIcon(Modifier.size(22.dp)) else Text(symbol, color = Aqua, fontSize = 17.sp, fontWeight = FontWeight.Black)
        DepthText(value, Modifier.fillMaxWidth(), fontSize = 21.sp, textAlign = TextAlign.Center)
        Text(
            label,
            color = TextMuted,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = .45.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 9.sp
        )
    }
}

@Composable
private fun VictoryMedal(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val medalCenter = Offset(cx, h * .65f)
        // Split enamel ribbons with folded tails.
        val leftRibbon = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx - w * .23f, h * .05f); lineTo(cx - w * .035f, h * .05f)
            lineTo(cx - w * .11f, h * .43f); lineTo(cx - w * .29f, h * .34f); close()
        }
        val rightRibbon = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx + w * .035f, h * .05f); lineTo(cx + w * .23f, h * .05f)
            lineTo(cx + w * .29f, h * .34f); lineTo(cx + w * .11f, h * .43f); close()
        }
        drawPath(leftRibbon, Brush.linearGradient(listOf(Color(0xFF75E7FF), Color(0xFF176DDA))))
        drawPath(rightRibbon, Brush.linearGradient(listOf(Color(0xFF3188FF), Color(0xFF173A9B))))
        drawLine(Color.White.copy(.55f), Offset(cx - w * .17f, h * .08f), Offset(cx - w * .12f, h * .30f), w * .018f)
        drawLine(Color.White.copy(.35f), Offset(cx + w * .12f, h * .08f), Offset(cx + w * .17f, h * .28f), w * .018f)
        // Laurel wreath behind the medal.
        for (side in listOf(-1f, 1f)) {
            for (i in 0..4) {
                val y = h * (.48f + i * .065f)
                val x = cx + side * w * (.31f - i * .012f)
                val leaf = androidx.compose.ui.graphics.Path().apply {
                    moveTo(x, y)
                    quadraticTo(x + side * w * .12f, y - h * .055f, x + side * w * .13f, y)
                    quadraticTo(x + side * w * .12f, y + h * .055f, x, y)
                    close()
                }
                drawPath(leaf, Color(0xFF56D6C1))
            }
        }
        drawCircle(Color(0xFF7B3D12), w * .315f, medalCenter.copy(y = medalCenter.y + h * .012f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3A8), Color(0xFFFFC33F), Color(0xFFB96813)), center = Offset(cx - w * .07f, medalCenter.y - h * .10f), radius = w * .40f), w * .29f, medalCenter)
        drawCircle(Color(0xFFFFE99B), w * .255f, medalCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(w * .025f))
        drawCircle(Color(0xFFDA8B22), w * .225f, medalCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(w * .012f))
        val star = androidx.compose.ui.graphics.Path().apply {
            for (i in 0 until 10) {
                val angle = -Math.PI / 2.0 + i * Math.PI / 5.0
                val radius = if (i % 2 == 0) w * .17f else w * .078f
                val x = cx + kotlin.math.cos(angle).toFloat() * radius
                val y = medalCenter.y + kotlin.math.sin(angle).toFloat() * radius
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(star, Brush.linearGradient(listOf(Color(0xFFFFF7B2), Color(0xFFFFA51E))))
        drawCircle(Color.White.copy(.72f), w * .035f, Offset(cx - w * .12f, medalCenter.y - h * .12f))
        drawCircle(Color.White.copy(.38f), w * .018f, Offset(cx + w * .15f, medalCenter.y + h * .10f))
    }
}

@Composable
// Winter event release: full-screen snowfall overlay.
private fun CompletionDialog(game: GameState, onNext: () -> Unit) {
    val secret = GameEngineAdvanced.isSecretCompletionPending(game)
    val golden = game.isGoldenLevel
    val candyReward = GameFeatures.lastLevelCandyReward(game)
    val girly = GameFeatures.girlyEnabled(game)
    val accent = if (girly) Color(0xFFFF8DBB) else when {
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
    // Full-window dialog lets the snow layer cover the complete game viewport.
    Dialog(onDismissRequest = onNext, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (GameFeatures.snowMode(game) in setOf("victory", "gameplay", "always")) {
            SnowfallOverlay(Modifier.matchParentSize())
        }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .shadow(30.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        if (girly) listOf(Color(0xFF642A4A), Color(0xFF3B1A31), Color(0xFF241222)) else listOf(Color(0xFF30265F), Color(0xFF1B193D), Color(0xFF101A32))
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
                    VictoryMedal(Modifier.size(76.dp))
                }
                Text(
                    "ПОБЕДА",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                DepthText(
                    title,
                    Modifier.fillMaxWidth(),
                    fontSize = 23.sp,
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
                    CompletionStat("Aa", "${game.found.size}", "СЛОВА", Modifier.weight(1f))
                    CompletionStat("✦", "${game.foundBonus.size}", "БОНУСНЫЕ СЛОВА", Modifier.weight(1f))
                    CompletionStat("", "${game.coins}", "МОНЕТЫ", Modifier.weight(1f), coin = true)
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (girly) Color(0xFF71304F).copy(.75f) else Color(0xFF183D4C).copy(.72f))
                        .border(1.dp, if (girly) Color(0xFFFFA9C9).copy(.65f) else Color(0xFF63E4E8).copy(.35f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NewYearCandyIcon(Modifier.size(27.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("ЛЕДЕНЦЫ ЗА УРОВЕНЬ", color = if (girly) Color(0xFFFFC5D9) else Color(0xFFBDEBFF), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = .8.sp)
                        Text("Получено за прохождение", color = TextMuted, fontSize = 9.sp)
                    }
                    Text("+$candyReward", color = if (girly) Color(0xFFFFA6C6) else Color(0xFFFFE7A8), fontSize = 21.sp, fontWeight = FontWeight.Black)
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(15.dp, RoundedCornerShape(19.dp))
                        .clip(RoundedCornerShape(19.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (girly) listOf(Color(0xFFFF78AA), Color(0xFFDB5596), Color(0xFFB84C8B)) else listOf(Color(0xFF40C9C6), Color(0xFF7662E8), Color(0xFFB05CD6))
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
            }
        }
        }
    }
}

@Composable
private fun EquippedPetAvatar(
    petId: String?,
    frameId: String,
    size: Dp,
    petSize: Dp,
    glow: Boolean = false
) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        if (petId != null) {
            val petModifier = Modifier
                .size(if (glow) size * .88f else size * .84f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        if (glow) listOf(Color(0xFFFFE6A1), Color(0xFFB88CFF), Color(0xFF5142A0))
                        else listOf(Purple, CardB)
                    )
                )
                .then(if (glow) Modifier.shadow(18.dp, CircleShape) else Modifier)
            Box(petModifier, contentAlignment = Alignment.Center) {
                PetArtwork(petId, size = petSize)
            }
        } else {
            Box(Modifier.size(size * .78f).clip(CircleShape).background(CardB), contentAlignment = Alignment.Center) {
                Text("?", color = Lilac, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
        }
        // Draw the equipped frame last, above the pet, at the exact avatar bounds.
        if (frameId.isNotBlank()) {
            FrameArtwork(frameId, Modifier.matchParentSize(), size, circular = true)
        } else {
            Box(Modifier.matchParentSize().border(2.dp, Lilac, CircleShape))
        }
    }
}

@Composable
private fun CompletionStat(icon: String, value: String, label: String, modifier: Modifier = Modifier, coin: Boolean = false) {
    Column(
        modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(.055f))
            .border(1.dp, Color.White.copy(.08f), RoundedCornerShape(15.dp))
            .padding(vertical = 11.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (coin) CoinIcon(Modifier.size(22.dp)) else Text(icon, color = Aqua, fontSize = 15.sp, fontWeight = FontWeight.Black)
        DepthText(value, Modifier.fillMaxWidth(), fontSize = 19.sp, textAlign = TextAlign.Center)
        Text(label, color = TextMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = .45.sp, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 9.sp)
    }
}

@Composable
private fun CollectionScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("ТВОЯ КОЛЛЕКЦИЯ", "Питомцы и рамки", onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            item {
                Eyebrow("ПИТОМЦЫ • ${game.ownedPets.size} / ${catalog.pets.size}")
                Row(verticalAlignment = Alignment.CenterVertically) { Text(if (game.petsCollectionRewardClaimed) "✓ Награда за всех питомцев получена" else "Полная коллекция: +1500", color = Gold, fontSize = 10.sp); if (!game.petsCollectionRewardClaimed) { Spacer(Modifier.width(4.dp)); CoinIcon(Modifier.size(14.dp)) } }
            }
            items(catalog.pets) { pet ->
                CollectionItem(pet.emoji, pet.name, if (pet.id in game.ownedPets) "${pet.desc}\nУровень ${GameEngine.petLevel(game, pet.id)} / 10 • ${GameEngine.petXpProgress(game, pet.id)} / 100 XP" else pet.desc, pet.id in game.ownedPets, pet.id == game.selectedPet, petId = pet.id) {
                    if (pet.id in game.ownedPets) onUpdate(game.copy(selectedPet = if (game.selectedPet == pet.id) "" else pet.id))
                }
            }
            item { Spacer(Modifier.height(8.dp)); Eyebrow("РАМКИ • ${game.ownedFrames.size} / ${catalog.frames.size}"); Row(verticalAlignment = Alignment.CenterVertically) { Text(if (game.framesCollectionRewardClaimed) "✓ Награда за все рамки получена" else "Полная коллекция: +1000", color = Gold, fontSize = 10.sp); if (!game.framesCollectionRewardClaimed) { Spacer(Modifier.width(4.dp)); CoinIcon(Modifier.size(14.dp)) } } }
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


private fun titleColor(id: String): Color = when (id) {
    "starter" -> Color.White
    "collector" -> Color(0xFF55B9FF)
    "master" -> Color(0xFFB88CFF)
    "streak7" -> Color(0xFFFF914D)
    "bonus100" -> Color(0xFFFFD166)
    "gold10" -> Color(0xFFFFC43D)
    "spin25" -> Color(0xFFFF70C8)
    "title_birthday" -> Color(0xFFFF8FB8)
    "title_star" -> Color(0xFFFFD77A)
    "snowmaiden" -> Color(0xFF9FEAFF)
    else -> Lilac
}

@Composable
private fun TitleEmblem(id: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val r = size.minDimension * .39f
        drawCircle(tint.copy(alpha = .16f), r * 1.45f, c)
        drawCircle(tint, r, c, style = androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension * .075f))
        when (id) {
            "snowmaiden" -> {
                for (arm in 0 until 6) {
                    val angle = Math.PI * arm / 3.0
                    val dx = kotlin.math.cos(angle).toFloat() * r * .8f
                    val dy = kotlin.math.sin(angle).toFloat() * r * .8f
                    drawLine(tint, Offset(c.x - dx, c.y - dy), Offset(c.x + dx, c.y + dy), size.minDimension * .09f)
                }
                drawCircle(Color.White, r * .17f, c)
            }
            "starter" -> {
                val p = androidx.compose.ui.graphics.Path().apply { moveTo(c.x, c.y+r*.8f); quadraticTo(c.x-r*1.1f,c.y-r*.1f,c.x-r*.25f,c.y-r*.85f); quadraticTo(c.x+r*.15f,c.y-r*.3f,c.x+r*.9f,c.y-r*.25f); quadraticTo(c.x+r*.55f,c.y+r*.65f,c.x,c.y+r*.8f); close() }
                drawPath(p,tint); drawLine(Color.White,c,Offset(c.x+r*.28f,c.y-r*.35f),size.minDimension*.045f)
            }
            "collector" -> {
                repeat(3) { n -> val x=c.x-r*.48f+n*r*.45f; drawRoundRect(tint,Offset(x-r*.16f,c.y-r*.58f+n*r*.12f),androidx.compose.ui.geometry.Size(r*.42f,r*1.05f),androidx.compose.ui.geometry.CornerRadius(r*.08f)); drawLine(Color.White,Offset(x-r*.08f,c.y-r*.2f),Offset(x+r*.12f,c.y-r*.2f),size.minDimension*.035f) }
            }
            "master" -> {
                val p=androidx.compose.ui.graphics.Path().apply { moveTo(c.x-r,c.y+r*.45f); lineTo(c.x-r*.8f,c.y-r*.65f); lineTo(c.x-r*.2f,c.y-r*.12f); lineTo(c.x,c.y-r); lineTo(c.x+r*.25f,c.y-r*.12f); lineTo(c.x+r*.8f,c.y-r*.65f); lineTo(c.x+r,c.y+r*.45f); close() }; drawPath(p,tint); drawLine(Color.White,Offset(c.x-r*.7f,c.y+r*.55f),Offset(c.x+r*.7f,c.y+r*.55f),size.minDimension*.08f)
            }
            "streak7" -> {
                val p=androidx.compose.ui.graphics.Path().apply { moveTo(c.x,c.y+r); cubicTo(c.x-r*1.25f,c.y+r*.05f,c.x-r*.25f,c.y-r*.45f,c.x-r*.05f,c.y-r); cubicTo(c.x+r*.95f,c.y-r*.35f,c.x+r*1.15f,c.y+r*.15f,c.x,c.y+r); close() }; drawPath(p,tint); drawCircle(Color.White,r*.18f,Offset(c.x,c.y+r*.18f))
            }
            "bonus100" -> {
                val p=androidx.compose.ui.graphics.Path(); for(i in 0 until 10){val a=(-Math.PI/2+i*Math.PI/5).toFloat();val rr=if(i%2==0)r*.95f else r*.42f;val x=c.x+kotlin.math.cos(a)*rr;val y=c.y+kotlin.math.sin(a)*rr;if(i==0)p.moveTo(x,y)else p.lineTo(x,y)};p.close();drawPath(p,tint);drawCircle(Color.White,r*.12f,c)
            }
            "gold10" -> {
                drawCircle(tint,r*.62f,c); drawCircle(Color.White.copy(.8f),r*.4f,c,style=androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension*.05f)); drawLine(tint,Offset(c.x-r*.35f,c.y+r*.75f),Offset(c.x-r*.55f,c.y+r*1.15f),size.minDimension*.13f);drawLine(tint,Offset(c.x+r*.35f,c.y+r*.75f),Offset(c.x+r*.55f,c.y+r*1.15f),size.minDimension*.13f)
            }
            "spin25" -> {
                drawCircle(tint,r*.82f,c,style=androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension*.12f)); repeat(8){i->val a=i*Math.PI/4;drawLine(tint,Offset(c.x+kotlin.math.cos(a).toFloat()*r*.35f,c.y+kotlin.math.sin(a).toFloat()*r*.35f),Offset(c.x+kotlin.math.cos(a).toFloat()*r*.7f,c.y+kotlin.math.sin(a).toFloat()*r*.7f),size.minDimension*.08f)};drawCircle(Color.White,r*.18f,c)
            }
            "title_birthday" -> {
                drawCircle(tint,r*.52f,Offset(c.x,c.y+r*.08f)); drawLine(tint,Offset(c.x,c.y-r*.42f),Offset(c.x-r*.18f,c.y-r*.95f),size.minDimension*.04f); drawLine(tint,Offset(c.x-r*.18f,c.y-r*.95f),Offset(c.x+r*.18f,c.y-r*.95f),size.minDimension*.04f); drawCircle(Color.White,r*.13f,Offset(c.x-r*.16f,c.y-r*.05f))
            }
            else -> {
                val p=androidx.compose.ui.graphics.Path().apply { moveTo(c.x,c.y-r); lineTo(c.x+r*.25f,c.y-r*.2f); lineTo(c.x+r,c.y); lineTo(c.x+r*.25f,c.y+r*.2f); lineTo(c.x,c.y+r); lineTo(c.x-r*.25f,c.y+r*.2f); lineTo(c.x-r,c.y); lineTo(c.x-r*.25f,c.y-r*.2f); close() }; drawPath(p,tint); drawLine(Color.White,Offset(c.x-r*.5f,c.y),Offset(c.x+r*.5f,c.y),size.minDimension*.05f)
            }
        }
    }
}

@Composable
private fun MiniPencilIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * .22f, h * .72f)
            lineTo(w * .68f, h * .26f)
            lineTo(w * .82f, h * .40f)
            lineTo(w * .36f, h * .86f)
            lineTo(w * .18f, h * .90f)
            close()
        }
        drawPath(path, tint)
        drawLine(tint, Offset(w * .64f, h * .22f), Offset(w * .78f, h * .36f), size.minDimension * .12f)
        drawLine(tint, Offset(w * .16f, h * .94f), Offset(w * .36f, h * .86f), size.minDimension * .08f)
    }
}

@Composable
private fun ProfileScreen(catalog: GameCatalog, game: GameState, onAchievements: () -> Unit, onExport: () -> Unit, onImport: () -> Unit, onBack: () -> Unit, onUpdate: (GameState) -> Unit) {
    var selectedTitle by remember(game.featureStateJson) { mutableStateOf(GameFeatures.selectedTitle(game)) }
    var coinTapCount by remember { mutableIntStateOf(0) }
    var showAdminLogin by remember { mutableStateOf(false) }
    var adminUnlocked by remember { mutableStateOf(false) }
    var adminPassword by remember { mutableStateOf("") }
    var showNameDialog by remember { mutableStateOf(false) }
    var nicknameDraft by remember(game.playerName) { mutableStateOf(game.playerName) }
    DisposableEffect(Unit) {
        onDispose {
            adminUnlocked = false
            showAdminLogin = false
            adminPassword = ""
        }
    }
    LaunchedEffect(coinTapCount) {
        if (coinTapCount > 0) {
            kotlinx.coroutines.delay(1800)
            coinTapCount = 0
        }
    }
    val selectedThemes = GameFeatures.selectedEventItems(game)
    fun chooseTitle(id: String) {
        if (id == "snowmaiden" && !GameFeatures.ownsSnowMaidenTitle(game)) return
        selectedTitle = id
        onUpdate(GameFeatures.selectTitle(game, id))
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeader("ПРОФИЛЬ", "Твой путь в мире слов", onBack) }
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EquippedPetAvatar(
                        petId = game.selectedPet.takeIf { it in game.ownedPets },
                        frameId = game.selectedFrame,
                        size = 86.dp,
                        petSize = 60.dp
                    )
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            DepthText(game.playerName, modifier = Modifier.weight(1f), fontSize = 21.sp)
                            Box(
                                Modifier.size(34.dp).clip(CircleShape)
                                    .background(Purple.copy(alpha = .16f))
                                    .border(1.dp, Purple.copy(alpha = .55f), CircleShape)
                                    .clickable { nicknameDraft = game.playerName; showNameDialog = true },
                                contentAlignment = Alignment.Center
                            ) { MiniPencilIcon(Modifier.size(17.dp), Lilac) }
                        }
                        val activeTitleId = GameFeatures.selectedTitle(game)
                        val activeTitleName = GameFeatures.titles(game).firstOrNull { it.first == activeTitleId }?.second?.substringAfter(' ') ?: "Новичок"
                        val activeTitleColor = titleColor(activeTitleId)
                        Row(
                            modifier = Modifier.padding(top = 3.dp).clip(RoundedCornerShape(50))
                                .background(activeTitleColor.copy(alpha = .13f))
                                .border(1.dp, activeTitleColor.copy(alpha = .42f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TitleEmblem(activeTitleId, activeTitleColor, Modifier.size(19.dp))
                            Text(activeTitleName, color = activeTitleColor, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(Color.White.copy(.055f)).padding(10.dp)) {
                                Text("УРОВЕНЬ ПРОФИЛЯ", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text("${game.playerLevel}", color = Aqua, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).background(Color.White.copy(.055f)).padding(10.dp)) {
                                Text("ИГРОВОЙ УРОВЕНЬ", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text("${game.levelIndex + 1}", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ОПЫТ ИГРОКА", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("${game.levelXp} / ${game.levelXpRequired} XP", color = Aqua, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                ProgressBar(game.levelXp.toFloat() / game.levelXpRequired.coerceAtLeast(1), Aqua)
                Text("Всего опыта: ${game.xp} XP • Следующий уровень требует на 25 XP больше предыдущего", color = TextMuted, fontSize = 9.sp)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileStat("Aa", game.totalWords.toString(), "СЛОВ", Modifier.weight(1f).fillMaxWidth())
                ProfileStat("✦", game.totalBonus.toString(), "БОНУСНЫЕ СЛОВА", Modifier.weight(1f).fillMaxWidth())
                ProfileStat("", game.totalCoinsEarned.toString(), "МОНЕТЫ", Modifier.weight(1f).fillMaxWidth(), coin = true, onClick = { coinTapCount++; if (coinTapCount >= 7) { coinTapCount = 0; showAdminLogin = true } })
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardA)
                    .clickable(onClick = onAchievements).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VictoryMedal(Modifier.size(48.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Достижения", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${game.achievements.size} открыто", color = TextMuted, fontSize = 10.sp)
                }
                Text("›", color = Purple, fontSize = 24.sp)
            }
        }
        item { Eyebrow("ТИТУЛЫ") }
        item {
            GlassCard {
                Text("Выбери отображаемое звание", color = TextMuted, fontSize = 11.sp)
                GameFeatures.titles(game).forEach { (id, name) ->
                    val tint = titleColor(id)
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(tint.copy(alpha = .07f)).border(1.dp, tint.copy(alpha = .25f), RoundedCornerShape(13.dp)).clickable { chooseTitle(id) }.padding(vertical = 9.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TitleEmblem(id, tint, Modifier.size(34.dp))
                        Text(name.substringAfter(' '), color = tint, modifier = Modifier.weight(1f).padding(start = 10.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        RadioButton(selected = selectedTitle == id, onClick = { chooseTitle(id) }, colors = RadioButtonDefaults.colors(selectedColor = tint))
                    }
                }
            }
        }
        item { Eyebrow("АВАТАРЫ И ПИТОМЦЫ • ${game.ownedPets.size} / ${catalog.pets.size}") }
        items(catalog.pets, key = { "profile_pet_${it.id}" }) { pet ->
            CollectionItem(pet.emoji, pet.name, if (pet.id in game.ownedPets) "${pet.desc}\nУровень ${GameEngine.petLevel(game, pet.id)} / 10" else pet.desc, pet.id in game.ownedPets, pet.id == game.selectedPet, petId = pet.id) {
                if (pet.id in game.ownedPets) onUpdate(game.copy(selectedPet = if (game.selectedPet == pet.id) "" else pet.id))
            }
        }
        item { Eyebrow("РАМКИ • ${game.ownedFrames.size} / ${catalog.frames.size}") }
        items(catalog.frames, key = { "profile_frame_${it.id}" }) { frame ->
            CollectionItem(frame.emoji, frame.name, "Круглая рамка профиля", frame.id in game.ownedFrames, frame.id == game.selectedFrame, frameId = frame.id) {
                if (frame.id in game.ownedFrames) onUpdate(game.copy(selectedFrame = if (game.selectedFrame == frame.id) "" else frame.id))
            }
        }
        item { Eyebrow("ОФОРМЛЕНИЕ ПРОФИЛЯ И ИГРЫ") }
        item { Eyebrow("ЦВЕТОВАЯ ТЕМА") }
        item {
            GlassCard {
                Text("Выбери оформление всего приложения. Фиолетовая — стандартная тема.", color = TextMuted, fontSize = 10.sp)
                UiThemes.all.chunked(2).forEach { rowThemes ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowThemes.forEach { theme ->
                            val active = game.uiThemeId == theme.id
                            Column(
                                Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                                    .background(Brush.linearGradient(listOf(theme.card, theme.bg)))
                                    .border(if (active) 2.dp else 1.dp, if (active) theme.accent else Color.White.copy(.12f), RoundedCornerShape(13.dp))
                                    .clickable { onUpdate(game.copy(uiThemeId = theme.id)) }
                                    .padding(9.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(theme.accent, theme.soft, theme.secondary, theme.bg).forEach { swatch ->
                                        Box(Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(5.dp)).background(swatch))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(theme.name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (active) Text("✓", color = theme.accent, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        if (rowThemes.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            GlassCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("🌸 Девчачье оформление", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Розовая тема главного экрана и игры", color = TextMuted, fontSize = 10.sp)
                    }
                    Switch(checked = GameFeatures.girlyEnabled(game), onCheckedChange = { onUpdate(GameFeatures.setGirlyEnabled(game, it)) })
                }
                val snowOwned = GameFeatures.snowOwned(game)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Зимний снегопад", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (snowOwned) {
                        Text("Выбери, когда должен идти снег", color = TextMuted, fontSize = 10.sp)
                        listOf(
                            "off" to "Отключить",
                            "victory" to "Только на экране победы",
                            "gameplay" to "Во время сбора слов",
                            "always" to "Всегда"
                        ).forEach { (mode, label) ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
                                    .background(if (GameFeatures.snowMode(game) == mode) Aqua.copy(.10f) else Color.White.copy(.035f))
                                    .clickable { onUpdate(GameFeatures.setSnowMode(game, mode)) }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = GameFeatures.snowMode(game) == mode,
                                    onClick = { onUpdate(GameFeatures.setSnowMode(game, mode)) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Aqua)
                                )
                                Text(label, color = Color.White, fontSize = 10.sp)
                            }
                        }
                    } else {
                        Text("Эффект ещё не приобретён · доступен в зимнем магазине", color = TextMuted, fontSize = 10.sp)
                    }
                }
                val legacyNames = mapOf("party_skin" to "Праздничная тема меню", "cake_skin" to "Тема игрового поля", "sparkle_skin" to "Эффект конфетти")
                val ownedLegacy = GameFeatures.legacyEventItems(game).filter { it in legacyNames.keys }
                ownedLegacy.forEach { id ->
                    Row(Modifier.fillMaxWidth().clickable { onUpdate(GameFeatures.toggleEventItem(game, id)) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(legacyNames[id] ?: id, color = Color.White, modifier = Modifier.weight(1f), fontSize = 11.sp)
                        Switch(checked = id in selectedThemes, onCheckedChange = { onUpdate(GameFeatures.toggleEventItem(game, id)) })
                    }
                }
                if (ownedLegacy.isEmpty()) Text("Праздничные оформления появятся здесь, если они есть в сохранении.", color = TextMuted, fontSize = 10.sp)
            }
        }
        item { ActionRow("📤", "Экспорт сохранения", "Сохранить прогресс в JSON", onExport) }
        item { ActionRow("📥", "Импорт сохранения", "Перенести сохранение браузерной версии", onImport) }
        item { Text("Импорт не удаляет исходное сохранение в браузере.", color = TextMuted, fontSize = 10.sp) }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = CardA,
            title = { Text("Изменить ник", color = Color.White, fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = nicknameDraft,
                    onValueChange = { nicknameDraft = it.take(18) },
                    singleLine = true,
                    label = { Text("Новый ник") },
                    supportingText = { Text("От 1 до 18 символов") }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = nicknameDraft.trim().isNotEmpty(),
                    onClick = {
                        onUpdate(game.copy(playerName = nicknameDraft.trim()))
                        showNameDialog = false
                    }
                ) { Text("Сохранить", color = Purple) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Отмена", color = TextMuted) }
            }
        )
    }
    if (showAdminLogin) {
        Dialog(onDismissRequest = { showAdminLogin = false; adminPassword = "" }) {
            GlassCard {
                Text("🔐 АДМИНИСТРАТОР", color = Gold, fontSize = 17.sp, fontWeight = FontWeight.Black)
                Text("Введите пароль для открытия панели", color = TextMuted, fontSize = 11.sp)
                OutlinedTextField(
                    value = adminPassword,
                    onValueChange = { adminPassword = it },
                    label = { Text("Пароль") },
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showAdminLogin = false; adminPassword = "" }, modifier = Modifier.weight(1f)) { Text("Отмена") }
                    Button(onClick = {
                        if (adminPassword == "GLo8dx!skpbrcc") {
                            showAdminLogin = false
                            adminUnlocked = true
                            adminPassword = ""
                        } else {
                            adminPassword = ""
                        }
                    }, modifier = Modifier.weight(1f)) { Text("Войти") }
                }
            }
        }
    }
    if (adminUnlocked) {
        AdminPanelDialog(catalog, game, onUpdate) { adminUnlocked = false; adminPassword = "" }
    }
}

@Composable
private fun AdminPanelDialog(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, onClose: () -> Unit) {
    var coins by remember { mutableStateOf("1000") }
    var words by remember { mutableStateOf("100") }
    var xp by remember { mutableStateOf("1000") }
    var hints by remember { mutableStateOf("50") }
    var candies by remember { mutableStateOf("100") }
    var showResetConfirm by remember { mutableStateOf(false) }
    fun amount(raw: String): Int = raw.toIntOrNull()?.coerceIn(0, 1_000_000) ?: 0
    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp),
            shape = RoundedCornerShape(26.dp),
            color = Deep,
            border = androidx.compose.foundation.BorderStroke(1.dp, Purple.copy(.7f)),
            tonalElevation = 12.dp
        ) {
            LazyColumn(
                modifier = Modifier.padding(18.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("⚙ АДМИН-ПАНЕЛЬ", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text("Выдача ресурсов и разблокировка контента", color = TextMuted, fontSize = 10.sp)
                        }
                        Text("✕", color = TextMuted, fontSize = 22.sp, modifier = Modifier.clickable(onClick = onClose).padding(5.dp))
                    }
                }
                item { AdminAmountField("Монеты", coins, { coins = it }) }
                item { Button(onClick = { val n=amount(coins); if(n>0) onUpdate(game.copy(coins=(game.coins.toLong()+n).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),totalCoinsEarned=(game.totalCoinsEarned.toLong()+n).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())) }, modifier = Modifier.fillMaxWidth()) { Text("➕ Выдать монеты") } }
                item { AdminAmountField("Слова в статистику", words, { words = it }) }
                item {
                    Button(onClick = {
                        val n=amount(words)
                        if(n>0) {
                            val validWords=catalog.levels.flatMap { it.words + it.bonus }.distinct()
                            val found=game.bookFoundWords + validWords.take(n)
                            onUpdate(game.copy(totalWords=(game.totalWords.toLong()+n).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),bookFoundWords=found))
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("🔤 Выдать слова") }
                }
                item { AdminAmountField("Опыт", xp, { xp = it }) }
                item { Button(onClick = { val n=amount(xp); if(n>0) onUpdate(game.copy(xp=(game.xp.toLong()+n).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())) }, modifier = Modifier.fillMaxWidth()) { Text("⭐ Выдать опыт") } }
                item { AdminAmountField("Подсказки", hints, { hints = it }) }
                item { Button(onClick = { val n=amount(hints); if(n>0) onUpdate(game.copy(hints=(game.hints.toLong()+n).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())) }, modifier = Modifier.fillMaxWidth()) { Text("💡 Выдать подсказки") } }
                item { AdminAmountField("Новогодние леденцы", candies, { candies = it }) }
                item { Button(onClick = { val n=amount(candies); if(n>0) onUpdate(GameFeatures.addNewYearCandies(game,n)) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF287C91))) { Text("🍬 Выдать леденцы") } }
                item { Divider(color = Purple.copy(.35f)) }
                item {
                    Button(onClick = { onUpdate(game.copy(ownedPets=game.ownedPets+catalog.pets.map { it.id })) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF426B91))) { Text("🐾 Выдать ВСЕХ питомцев (${game.ownedPets.size}/${catalog.pets.size})") }
                }
                item {
                    Button(onClick = { onUpdate(game.copy(ownedFrames=game.ownedFrames+catalog.frames.map { it.id })) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF66539D))) { Text("🖼 Выдать ВСЕ рамки (${game.ownedFrames.size}/${catalog.frames.size})") }
                }
                item {
                    Button(onClick = { onUpdate(game.copy(achievements=game.achievements+catalog.achievements.map { it.id })) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A642D))) { Text("🏆 Открыть все достижения") }
                }
                item {
                    Button(onClick = { onUpdate(GameFeatures.grantAllTitles(game)) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A4F9D))) { Text("🏅 Выдать ВСЕ титулы") }
                }
                item {
                    Button(onClick = {
                        val allPetXp=catalog.pets.associate { it.id to 900 }
                        onUpdate(game.copy(petXp=game.petXp+allPetXp))
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF287C78))) { Text("🐉 Максимальный уровень всех питомцев") }
                }
                item {
                    Button(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9B354F))
                    ) { Text("🗑 Сбросить прогресс") }
                }
                item { OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Закрыть админку") } }
                item { Text("Изменения сохраняются в текущем игровом сохранении.", color = TextMuted, fontSize = 9.sp) }
            }
        }
    }
    if (showResetConfirm) {
        Dialog(onDismissRequest = { showResetConfirm = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Deep,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE56D86)),
                tonalElevation = 12.dp
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("СБРОС ПРОГРЕССА", color = Color(0xFFFF8298), fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("Будут удалены уровень, монеты, слова, питомцы, рамки, достижения, задания и сезонные награды. Импортированный и экспортированный файлы не затрагиваются.", color = Color.White, fontSize = 12.sp)
                    Text("Это действие нельзя отменить.", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showResetConfirm = false }, modifier = Modifier.weight(1f)) { Text("Отмена") }
                        Button(
                            onClick = {
                                val fresh = GameState(
                                    playerName = game.playerName,
                                    soundEnabled = game.soundEnabled,
                                    vibrationEnabled = game.vibrationEnabled,
                                    tutorialSeen = game.tutorialSeen
                                )
                                onUpdate(fresh)
                                showResetConfirm = false
                                onClose()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB63D58))
                        ) { Text("Сбросить") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAmountField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(9)) },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
    )
}

@Composable
private fun ChestArtwork(kind: String, modifier: Modifier = Modifier) {
    val secret = kind == "secret"
    val gold = kind == "gold"
    val main = when { secret -> Color(0xFF392B78); gold -> Color(0xFFD58A20); else -> Color(0xFF52708E) }
    val light = when { secret -> Color(0xFFB18BFF); gold -> Color(0xFFFFE69A); else -> Color(0xFFB9D7F2) }
    val dark = when { secret -> Color(0xFF17113E); gold -> Color(0xFF754018); else -> Color(0xFF263D5B) }
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val cx = w / 2f
        drawOval(Color.Black.copy(.35f), topLeft = Offset(w * .12f, h * .78f), size = androidx.compose.ui.geometry.Size(w * .76f, h * .14f))
        if (secret) {
            for (i in 0..7) {
                val x = w * (.12f + ((i * 37) % 76) / 100f)
                val y = h * (.08f + ((i * 23) % 24) / 100f)
                drawCircle(Color(0xFFB9A5FF).copy(.8f), w * .012f, Offset(x, y))
            }
        }
        // Curved lid and reinforced body.
        drawRoundRect(Brush.verticalGradient(listOf(light, main, dark)), Offset(w * .17f, h * .28f), androidx.compose.ui.geometry.Size(w * .66f, h * .48f), androidx.compose.ui.geometry.CornerRadius(w * .09f))
        drawRoundRect(Brush.verticalGradient(listOf(light, main)), Offset(w * .13f, h * .22f), androidx.compose.ui.geometry.Size(w * .74f, h * .23f), androidx.compose.ui.geometry.CornerRadius(w * .12f))
        drawRoundRect(dark.copy(.75f), Offset(w * .17f, h * .40f), androidx.compose.ui.geometry.Size(w * .66f, h * .08f), androidx.compose.ui.geometry.CornerRadius(w * .025f))
        // Front panel, corner plates and bands.
        drawRoundRect(Brush.verticalGradient(listOf(main, dark)), Offset(w * .20f, h * .47f), androidx.compose.ui.geometry.Size(w * .60f, h * .29f), androidx.compose.ui.geometry.CornerRadius(w * .045f))
        drawRoundRect(light.copy(.95f), Offset(w * .29f, h * .48f), androidx.compose.ui.geometry.Size(w * .075f, h * .28f), androidx.compose.ui.geometry.CornerRadius(w * .025f))
        drawRoundRect(light.copy(.95f), Offset(w * .635f, h * .48f), androidx.compose.ui.geometry.Size(w * .075f, h * .28f), androidx.compose.ui.geometry.CornerRadius(w * .025f))
        drawRoundRect(light, Offset(w * .435f, h * .43f), androidx.compose.ui.geometry.Size(w * .13f, h * .38f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        // Tier-specific centerpiece.
        if (secret) {
            drawCircle(Color(0xFF9C78FF).copy(.35f), w * .18f, Offset(cx, h * .59f))
            drawCircle(Color(0xFFD9C8FF), w * .105f, Offset(cx, h * .59f))
            drawCircle(Color(0xFF7048C8), w * .075f, Offset(cx, h * .59f))
            drawCircle(Color.White.copy(.85f), w * .022f, Offset(cx - w * .035f, h * .56f))
        } else if (gold) {
            drawCircle(Color(0xFFFFF0B0), w * .13f, Offset(cx, h * .59f))
            drawCircle(Color(0xFFFFB52E), w * .095f, Offset(cx, h * .59f))
            drawCircle(Color(0xFFFFE98C), w * .055f, Offset(cx, h * .59f))
        } else {
            drawCircle(light, w * .105f, Offset(cx, h * .59f))
            drawCircle(dark, w * .065f, Offset(cx, h * .59f))
            drawCircle(light, w * .025f, Offset(cx, h * .59f))
        }
        // Polished highlights and tiny rivets.
        drawLine(Color.White.copy(.40f), Offset(w * .22f, h * .29f), Offset(w * .76f, h * .29f), w * .018f)
        for (x in listOf(.23f, .77f)) for (y in listOf(.35f, .70f)) drawCircle(light.copy(.85f), w * .018f, Offset(w * x, h * y))
    }
}

@Composable
private fun ChestScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    var rewardDialog by remember { mutableStateOf<Pair<String, List<RewardDisplay>>?>(null) }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("СУНДУКИ", "Награды за пройденные уровни", onBack)
        CoinPill(game.coins)
        if (game.pendingChests.isEmpty()) {
            GlassCard { ChestArtwork("silver", Modifier.fillMaxWidth().height(116.dp)); Text("Пока сундуков нет", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center); Text("Проходи уровни: за каждый ждёт сундук, а каждый пятый — золотой!", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(game.pendingChests, key = { it.id }) { chest ->
                    val gold = chest.kind == "gold"; val secret = chest.kind == "secret"
                    GlassCard { Row(verticalAlignment = Alignment.CenterVertically) {
                        ChestArtwork(chest.kind, Modifier.size(width = 104.dp, height = 88.dp))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(if (secret) "Секретный сундук" else if (gold) "Золотой сундук" else "Сундук уровня", color = if (gold || secret) Gold else Color.White, fontWeight = FontWeight.Bold)
                            if (secret) Text("Редкие предметы и крупная награда", color = TextMuted, fontSize = 10.sp)
                            else Row(verticalAlignment = Alignment.CenterVertically) {
                                if (gold) Text("100–200 монет и", color = TextMuted, fontSize = 10.sp)
                                else Text("35–80 монет • шанс на", color = TextMuted, fontSize = 10.sp)
                                HintIcon(Modifier.size(17.dp).padding(horizontal = 2.dp))
                                Text(if (gold) "1–2" else "1", color = TextMuted, fontSize = 10.sp)
                            }
                        }
                        Button(onClick = {
                            val result = GameEngine.openChest(catalog, game, chest.id)
                            val rewards = buildList {
                                val coins = (result.state.coins - game.coins).coerceAtLeast(0)
                                val hints = (result.state.hints - game.hints).coerceAtLeast(0)
                                if (coins > 0) add(RewardDisplay("+$coins", "монет", "coin"))
                                if (hints > 0) add(RewardDisplay("+$hints", "подсказки", "hint"))
                                (result.state.ownedFrames - game.ownedFrames).forEach { id ->
                                    val name = catalog.frames.firstOrNull { it.id == id }?.name ?: "Новая рамка"
                                    add(RewardDisplay("Открыто", name, "frame", id))
                                }
                                (result.state.ownedPets - game.ownedPets).forEach { id ->
                                    val name = catalog.pets.firstOrNull { it.id == id }?.name ?: "Новый питомец"
                                    add(RewardDisplay("Открыто", name, "pet", id))
                                }
                            }
                            onUpdate(result.state)
                            rewardDialog = (if (chest.kind == "secret") "СЕКРЕТНЫЙ СУНДУК" else if (chest.kind == "gold") "ЗОЛОТОЙ СУНДУК" else "СУНДУК ОТКРЫТ") to rewards
                        }) { Text("Открыть") }
                    } }
                }
            }
        }
    }
    rewardDialog?.let { (title, rewards) ->
        RewardPopup(title, "Твои награды уже добавлены в сохранение", rewards) { rewardDialog = null }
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
        NavButton("✦", "Магазин", current == Screen.SHOP) { onSelect(Screen.SHOP) }
        NavButton("♙", "Профиль", current == Screen.PROFILE || current == Screen.ACHIEVEMENTS) { onSelect(Screen.PROFILE) }
        NavButton("☼", "События", current == Screen.FEATURES) { onSelect(Screen.FEATURES) }
    }
}
@Composable private fun NavButton(icon: String, label: String, active: Boolean, click: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = click).padding(horizontal = 14.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (garlandThemeActive) GarlandDots(Modifier.width(44.dp).height(8.dp))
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
            if (garlandThemeActive) GarlandDots(Modifier.fillMaxWidth().height(8.dp))
        }
    }
}
@Composable
fun GarlandDots(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "holiday_garland")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "garland_twinkle"
    )
    Canvas(modifier) {
        val wireTop = size.height * .12f
        val wireDrop = size.height * .30f
        val start = size.width * .035f
        val end = size.width * .965f
        val wire = Path().apply {
            moveTo(start, wireTop)
            quadraticTo(size.width * .5f, wireTop + wireDrop * 2f, end, wireTop)
        }
        drawPath(
            wire,
            color = Color(0xFFB99A62).copy(alpha = .9f),
            style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round)
        )
        val bulbs = listOf(
            Color(0xFFFF5964), Color(0xFFFFD166), Color(0xFF63D69B),
            Color(0xFF65C8FF), Color(0xFFC28BFF)
        )
        val count = (size.width / 23.dp.toPx()).toInt().coerceIn(5, 16)
        repeat(count) { index ->
            val t = index.toFloat() / (count - 1).coerceAtLeast(1)
            val x = start + (end - start) * t
            val curve = 1f - (2f * t - 1f) * (2f * t - 1f)
            val wireY = wireTop + wireDrop * curve
            val bulbY = wireY + size.height * .18f
            val color = bulbs[index % bulbs.size]
            val shimmer = ((sin((phase + index * 1.17f).toDouble()).toFloat() + 1f) * .5f)
            val glowAlpha = .12f + shimmer * .24f
            val radius = (size.height * .19f).coerceAtLeast(1.65.dp.toPx())
            drawLine(
                Color(0xFFD8C28F).copy(alpha = .82f),
                Offset(x, wireY),
                Offset(x, bulbY - radius * .55f),
                strokeWidth = 1.dp.toPx()
            )
            drawCircle(color.copy(alpha = glowAlpha), radius * 2.25f, Offset(x, bulbY))
            drawCircle(color.copy(alpha = .52f + shimmer * .48f), radius, Offset(x, bulbY))
            drawCircle(Color.White.copy(alpha = .22f + shimmer * .5f), radius * .30f, Offset(x - radius * .25f, bulbY - radius * .28f))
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
@Composable
fun CoinIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * .43f
        drawCircle(Color(0xFF8A4D12), r * 1.08f, Offset(c.x, c.y + r * .08f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3A6), Color(0xFFFFC83D), Color(0xFFD98216)), center = Offset(c.x - r * .2f, c.y - r * .24f), radius = r * 1.45f), r)
        drawCircle(Color(0xFFFFE99A), r * .82f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension * .055f))
        drawCircle(Color(0xFFB76A12).copy(.55f), r * .68f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension * .035f))
        val star = androidx.compose.ui.graphics.Path()
        for (i in 0 until 10) {
            val angle = -Math.PI / 2 + i * Math.PI / 5
            val radius = if (i % 2 == 0) r * .53f else r * .24f
            val x = c.x + kotlin.math.cos(angle).toFloat() * radius
            val y = c.y + kotlin.math.sin(angle).toFloat() * radius
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, Brush.verticalGradient(listOf(Color(0xFFFFF4B0), Color(0xFFFFA91E))))
        drawCircle(Color.White.copy(.65f), size.minDimension * .055f, Offset(c.x - r * .34f, c.y - r * .43f))
    }
}

@Composable private fun CoinPill(coins: Int) {
    Row(Modifier.clip(CircleShape).background(Color(0x332B2547)).border(1.dp, Gold.copy(.35f), CircleShape).padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        CoinIcon(Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text("$coins", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}
@Composable private fun MiniStat(icon: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(15.dp)).background(Color.White.copy(.055f))
            .padding(vertical = 10.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (icon) {
                "levels" -> VictoryMedal(Modifier.size(23.dp))
                "wordbook" -> FeatureArtwork("wordbook", Modifier.size(23.dp))
                "bonus" -> FeatureArtwork("golden", Modifier.size(23.dp))
            }
            Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(label, color = TextMuted, fontSize = 8.sp, letterSpacing = .8.sp)
    }
}
@Composable
private fun FeatureArtwork(kind: String, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val outline = androidx.compose.ui.graphics.drawscope.Stroke(
            width = w * .055f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round
        )
        fun point(x: Float, y: Float) = Offset(w * x, h * y)
        when (kind) {
            "collection" -> {
                drawCircle(Color(0xFF245E75), w*.46f, point(.5f,.52f))
                drawCircle(Color(0xFF63E4E8), w*.46f, point(.5f,.48f), style=outline)
                drawCircle(Color(0xFFFFD477), w*.12f, point(.31f,.29f))
                drawCircle(Color(0xFFFFD477), w*.12f, point(.69f,.29f))
                drawOval(Color(0xFFB7A0FF), topLeft=point(.25f,.31f), size=androidx.compose.ui.geometry.Size(w*.5f,h*.53f))
                drawCircle(Color(0xFF211A42), w*.035f, point(.40f,.51f))
                drawCircle(Color(0xFF211A42), w*.035f, point(.60f,.51f))
                drawArc(Color(0xFF211A42), 15f, 150f, false, point(.40f,.55f), androidx.compose.ui.geometry.Size(w*.2f,h*.15f), style=androidx.compose.ui.graphics.drawscope.Stroke(w*.025f))
                drawCircle(Color.White, w*.035f, point(.78f,.18f))
            }
            "shop" -> {
                drawRoundRect(Color(0xFFB45DCE), point(.18f,.34f), androidx.compose.ui.geometry.Size(w*.64f,h*.54f), androidx.compose.ui.geometry.CornerRadius(w*.10f))
                drawRoundRect(Color(0xFFFFB5E5), point(.18f,.34f), androidx.compose.ui.geometry.Size(w*.64f,h*.54f), androidx.compose.ui.geometry.CornerRadius(w*.10f), style=outline)
                drawArc(Color(0xFFFFD477), 180f, 180f, false, point(.34f,.12f), androidx.compose.ui.geometry.Size(w*.32f,h*.42f), style=androidx.compose.ui.graphics.drawscope.Stroke(w*.07f))
                drawLine(Color(0xFFFFE6A1), point(.5f,.38f), point(.5f,.77f), w*.055f)
                drawLine(Color(0xFFFFE6A1), point(.32f,.57f), point(.68f,.57f), w*.055f)
                drawCircle(Color.White, w*.035f, point(.82f,.19f))
                drawLine(Color.White, point(.82f,.10f), point(.82f,.28f), w*.025f)
                drawLine(Color.White, point(.73f,.19f), point(.91f,.19f), w*.025f)
            }
            "achievements" -> {
                val medal = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w*.5f,h*.08f); lineTo(w*.87f,h*.24f); lineTo(w*.81f,h*.61f)
                    quadraticTo(w*.5f,h*.94f,w*.19f,h*.61f); lineTo(w*.13f,h*.24f); close()
                }
                drawPath(medal, Color(0xFFB77A25))
                drawPath(medal, Color(0xFFFFE39A), style=outline)
                drawCircle(Color(0xFFFFD477), w*.22f, point(.5f,.46f))
                drawCircle(Color(0xFFFFF1B8), w*.16f, point(.5f,.46f), style=outline)
                val star = androidx.compose.ui.graphics.Path().apply {
                    for(i in 0 until 10) {
                        val a = -Math.PI/2 + i*Math.PI/5
                        val r = if(i%2==0) w*.14f else w*.065f
                        val x=cx+kotlin.math.cos(a).toFloat()*r; val y=h*.46f+kotlin.math.sin(a).toFloat()*r
                        if(i==0) moveTo(x,y) else lineTo(x,y)
                    }; close()
                }
                drawPath(star, Color(0xFF9A5B16))
            }
            "profile" -> {
                drawCircle(Color(0xFF36518C), w*.46f, point(.5f,.5f))
                drawCircle(Color(0xFF9BC8FF), w*.46f, point(.5f,.5f), style=outline)
                drawCircle(Color(0xFFFFD3B0), w*.17f, point(.5f,.34f))
                drawArc(Color(0xFFB58BFF), 180f, 180f, true, point(.19f,.43f), androidx.compose.ui.geometry.Size(w*.62f,h*.52f))
                drawArc(Color(0xFFE5D7FF), 180f, 180f, false, point(.19f,.43f), androidx.compose.ui.geometry.Size(w*.62f,h*.52f), style=outline)
            }
            "golden" -> {
                drawCircle(Color(0xFF72501B), w*.46f, point(.5f,.5f))
                val star = androidx.compose.ui.graphics.Path().apply {
                    for(i in 0 until 10) {
                        val a=-Math.PI/2+i*Math.PI/5; val r=if(i%2==0) w*.39f else w*.19f
                        val x=cx+kotlin.math.cos(a).toFloat()*r; val y=cy+kotlin.math.sin(a).toFloat()*r
                        if(i==0) moveTo(x,y) else lineTo(x,y)
                    }; close()
                }
                drawPath(star, Brush.verticalGradient(listOf(Color(0xFFFFF3A6),Color(0xFFFFB52E))))
                drawPath(star, Color(0xFFFFE9A0), style=outline)
                drawCircle(Color.White.copy(.8f), w*.035f, point(.28f,.22f))
            }
            "secret" -> {
                // Dimensional ancient portal: stone frame, luminous inner ring and a swirling rift.
                drawCircle(Color(0xFF17132F), w*.49f, point(.5f,.5f))
                drawCircle(Color(0xFF33245E), w*.43f, point(.5f,.5f))
                drawArc(Color(0xFF9276C8), 180f, 180f, false, point(.16f,.12f), androidx.compose.ui.geometry.Size(w*.68f,h*.78f), style=androidx.compose.ui.graphics.drawscope.Stroke(w*.13f))
                drawArc(Color(0xFF4A3A78), 0f, 180f, false, point(.16f,.12f), androidx.compose.ui.geometry.Size(w*.68f,h*.78f), style=androidx.compose.ui.graphics.drawscope.Stroke(w*.13f))
                // Individual stone blocks around the arch.
                for(i in 0..5) {
                    val angle=Math.PI*(1.08+i*.168)
                    val x=cx+kotlin.math.cos(angle).toFloat()*w*.39f
                    val y=cy+kotlin.math.sin(angle).toFloat()*h*.39f
                    drawCircle(if(i%2==0) Color(0xFFB5A0E4) else Color(0xFF7966AE),w*.075f,Offset(x,y))
                    drawCircle(Color(0xFFD8CCF2).copy(.65f),w*.025f,Offset(x-w*.018f,y-w*.025f))
                }
                drawOval(Color(0xFF10152F),point(.29f,.22f),androidx.compose.ui.geometry.Size(w*.42f,h*.59f))
                drawOval(Brush.radialGradient(listOf(Color(0xFFB9FFFF),Color(0xFF5BE5E8),Color(0xFF7257D8),Color(0x00291B62)),center=point(.5f,.49f),radius=w*.37f),point(.31f,.22f),androidx.compose.ui.geometry.Size(w*.38f,h*.58f))
                drawArc(Color(0xFFE5FFFF),210f,250f,false,point(.31f,.22f),androidx.compose.ui.geometry.Size(w*.38f,h*.58f),style=androidx.compose.ui.graphics.drawscope.Stroke(w*.045f))
                drawArc(Color(0xFF9B7CFF),35f,230f,false,point(.34f,.27f),androidx.compose.ui.geometry.Size(w*.31f,h*.48f),style=androidx.compose.ui.graphics.drawscope.Stroke(w*.055f))
                drawArc(Color(0xFF5B3DAB),195f,205f,false,point(.39f,.33f),androidx.compose.ui.geometry.Size(w*.23f,h*.35f),style=androidx.compose.ui.graphics.drawscope.Stroke(w*.045f))
                drawCircle(Color(0xFFFFE6A1),w*.045f,point(.51f,.48f))
                drawCircle(Color.White,w*.025f,point(.46f,.39f))
                drawCircle(Color.White,w*.035f,point(.72f,.16f))
                drawCircle(Color(0xFF72E9F0),w*.025f,point(.18f,.72f))
                drawLine(Color(0xFFFFE6A1),point(.72f,.08f),point(.72f,.24f),w*.018f)
                drawLine(Color(0xFFFFE6A1),point(.64f,.16f),point(.80f,.16f),w*.018f)
            }
            "worlds" -> {
                val map = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w*.12f,h*.23f); lineTo(w*.38f,h*.13f); lineTo(w*.62f,h*.23f); lineTo(w*.88f,h*.13f)
                    lineTo(w*.88f,h*.79f); lineTo(w*.62f,h*.89f); lineTo(w*.38f,h*.79f); lineTo(w*.12f,h*.89f); close()
                }
                drawPath(map, Color(0xFF276C68)); drawPath(map, Color(0xFF8DE4C2), style=outline)
                drawLine(Color(0xFFB7FFF0), point(.38f,.16f), point(.38f,.78f), w*.035f)
                drawLine(Color(0xFFB7FFF0), point(.62f,.24f), point(.62f,.86f), w*.035f)
                drawLine(Color(0xFFFFD477), point(.22f,.65f), point(.48f,.43f), w*.045f)
                drawLine(Color(0xFFFFD477), point(.48f,.43f), point(.74f,.57f), w*.045f)
                drawCircle(Color.White, w*.075f, point(.22f,.65f))
                drawCircle(Color(0xFFFFD477), w*.075f, point(.74f,.57f))
            }
            "wordbook" -> {
                val left = androidx.compose.ui.graphics.Path().apply { moveTo(cx,h*.2f); quadraticTo(w*.25f,h*.08f,w*.12f,h*.22f); lineTo(w*.12f,h*.8f); quadraticTo(w*.32f,h*.67f,cx,h*.82f); close() }
                val right = androidx.compose.ui.graphics.Path().apply { moveTo(cx,h*.2f); quadraticTo(w*.75f,h*.08f,w*.88f,h*.22f); lineTo(w*.88f,h*.8f); quadraticTo(w*.68f,h*.67f,cx,h*.82f); close() }
                drawPath(left, Color(0xFF4D70B8)); drawPath(right, Color(0xFF6D55D9))
                drawPath(left, Color(0xFFB9D7FF), style=outline); drawPath(right, Color(0xFFD8C8FF), style=outline)
                for(i in 0..2) {
                    val y=h*(.38f+i*.13f)
                    drawLine(Color.White.copy(.8f), point(.22f,y), point(.43f,y), w*.025f)
                    drawLine(Color.White.copy(.8f), point(.57f,y), point(.78f,y), w*.025f)
                }
                drawLine(Color(0xFFFFD477), point(.5f,.19f), point(.5f,.82f), w*.035f)
            }
            "events" -> {
                val p = androidx.compose.ui.graphics.Path().apply { moveTo(cx,h*.08f); lineTo(w*.88f,h*.22f); lineTo(w*.82f,h*.66f); quadraticTo(cx,h*.96f,w*.18f,h*.66f); lineTo(w*.12f,h*.22f); close() }
                drawPath(p,Color(0xFF6D55D9)); drawPath(p,Color(0xFFC9B9FF),style=outline)
                drawLine(Color.White,point(.31f,.49f),point(.45f,.63f),w*.08f,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(Color.White,point(.45f,.63f),point(.72f,.34f),w*.08f,cap=androidx.compose.ui.graphics.StrokeCap.Round)
            }
            "calendar" -> {
                drawRoundRect(Color(0xFF2E9F9A),point(.12f,.16f),androidx.compose.ui.geometry.Size(w*.76f,h*.72f),androidx.compose.ui.geometry.CornerRadius(w*.13f))
                drawRoundRect(Color(0xFFB7FFF0),point(.12f,.16f),androidx.compose.ui.geometry.Size(w*.76f,h*.72f),androidx.compose.ui.geometry.CornerRadius(w*.13f),style=outline)
                drawLine(Color(0xFFFFD477),point(.3f,.08f),point(.3f,.28f),w*.08f,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(Color(0xFFFFD477),point(.7f,.08f),point(.7f,.28f),w*.08f,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                for(row in 0..1) for(col in 0..2) drawCircle(Color.White,w*.045f,point(.3f+col*.2f,.49f+row*.2f))
                drawCircle(Color(0xFFFFD477),w*.07f,point(.7f,.69f))
            }
            "chests" -> {
                drawRoundRect(Color(0xFFB97835),point(.12f,.35f),androidx.compose.ui.geometry.Size(w*.76f,h*.5f),androidx.compose.ui.geometry.CornerRadius(w*.1f))
                drawRoundRect(Color(0xFFFFD477),point(.12f,.35f),androidx.compose.ui.geometry.Size(w*.76f,h*.5f),androidx.compose.ui.geometry.CornerRadius(w*.1f),style=outline)
                drawArc(Color(0xFFE7A94F),180f,180f,true,point(.12f,.13f),androidx.compose.ui.geometry.Size(w*.76f,h*.46f))
                drawArc(Color(0xFFFFD477),180f,180f,true,point(.12f,.13f),androidx.compose.ui.geometry.Size(w*.76f,h*.46f),style=outline)
                drawRoundRect(Color(0xFFFFE6A1),point(.43f,.43f),androidx.compose.ui.geometry.Size(w*.14f,h*.23f),androidx.compose.ui.geometry.CornerRadius(w*.04f))
            }
            "roulette" -> {
                val colors=listOf(Color(0xFF41C6C1),Color(0xFF8A65E8),Color(0xFFFFC45B),Color(0xFFE56D9A))
                colors.forEachIndexed { i,col -> drawArc(col,i*90f,90f,true,point(.1f,.1f),androidx.compose.ui.geometry.Size(w*.8f,h*.8f)) }
                drawCircle(Color(0xFF211A42),w*.17f); drawCircle(Color(0xFFFFE6A1),w*.12f)
                val pointer=androidx.compose.ui.graphics.Path().apply { moveTo(cx,h*.02f); lineTo(w*.38f,h*.25f); lineTo(w*.62f,h*.25f); close() }
                drawPath(pointer,Color(0xFFFFD477))
            }
        }
    }
}

@Composable
private fun WinterShopTile(click: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(116.dp).shadow(15.dp, RoundedCornerShape(23.dp))
            .clip(RoundedCornerShape(23.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF174B78),Color(0xFF34245F),Color(0xFF762D59))))
            .border(1.5.dp, Color(0xFFFFD477).copy(.75f), RoundedCornerShape(23.dp))
            .clickable(onClick=click)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w=size.width; val h=size.height
            val flakes=listOf(.08f to .2f,.23f to .72f,.42f to .15f,.7f to .78f,.9f to .22f,.82f to .48f)
            flakes.forEach { (x,y) ->
                val r=w*.012f
                drawCircle(Color.White.copy(.7f),r,Offset(w*x,h*y))
                drawLine(Color.White.copy(.48f),Offset(w*x-r*2,h*y),Offset(w*x+r*2,h*y),r*.35f)
                drawLine(Color.White.copy(.48f),Offset(w*x,h*y-r*2),Offset(w*x,h*y+r*2),r*.35f)
            }
        }
        Row(Modifier.fillMaxSize().padding(horizontal=17.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
            Canvas(Modifier.size(76.dp)) {
                val w=size.width; val h=size.height
                fun tri(top:Float,bottom:Float,half:Float,color:Color) {
                    val p=androidx.compose.ui.graphics.Path().apply { moveTo(w/2,h*top); lineTo(w/2-w*half,h*bottom); lineTo(w/2+w*half,h*bottom); close() }
                    drawPath(p,color)
                }
                drawRoundRect(Color(0xFF8C4B2D),Offset(w*.43f,h*.72f),androidx.compose.ui.geometry.Size(w*.14f,h*.22f),androidx.compose.ui.geometry.CornerRadius(w*.025f))
                tri(.08f,.48f,.28f,Color(0xFF64CFA5))
                tri(.28f,.70f,.42f,Color(0xFF269B79))
                tri(.48f,.88f,.49f,Color(0xFF16765F))
                drawCircle(Color(0xFFFFD477),w*.075f,Offset(w*.5f,h*.08f))
                listOf(.34f to .43f,.63f to .51f,.42f to .67f,.68f to .75f).forEach { (x,y) -> drawCircle(Color(0xFFFFD477),w*.045f,Offset(w*x,h*y)) }
                drawRoundRect(Color(0xFFE75C79),Offset(w*.02f,h*.73f),androidx.compose.ui.geometry.Size(w*.23f,h*.2f),androidx.compose.ui.geometry.CornerRadius(w*.025f))
                drawLine(Color(0xFFFFE6A1),Offset(w*.135f,h*.73f),Offset(w*.135f,h*.93f),w*.025f)
                drawLine(Color(0xFFFFE6A1),Offset(w*.02f,h*.83f),Offset(w*.25f,h*.83f),w*.025f)
            }
            Column(Modifier.weight(1f).padding(start=12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Text("❄  НОВОГОДНЯЯ ЛАВКА  ❄",color=Color(0xFFFFE6A1),fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
                Text("Зимний магазин",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Black)
                Text("Праздничные питомцы и украшения",color=Color.White.copy(.82f),fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            Text("›",color=Color(0xFFFFE6A1),fontSize=32.sp,fontWeight=FontWeight.Light)
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top=8.dp,end=12.dp).clip(CircleShape).background(Color(0xFFFFD477)).padding(horizontal=8.dp,vertical=3.dp)) {
            Text("ЗИМА",color=Color(0xFF49305E),fontSize=8.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
        }
    }
}
@Composable private fun CompactFeatureTile(icon: String, title: String, sub: String, modifier: Modifier, click: () -> Unit) {
    Box(
        modifier.aspectRatio(1f).clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(CardB, CardA)))
            .border(1.dp, Purple.copy(.2f), RoundedCornerShape(22.dp))
            .clickable(onClick = click)
    ) {
        Column(
            Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FeatureArtwork(icon, Modifier.size(38.dp))
            Spacer(Modifier.height(7.dp))
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(sub, color = TextMuted, fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (garlandThemeActive) {
            GarlandDots(
                Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .padding(horizontal = 12.dp).padding(top = 5.dp).height(18.dp)
            )
        }
    }
}
@Composable private fun FeatureTile(icon: String, title: String, sub: String, modifier: Modifier, click: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(CardB, CardA)))
            .border(1.dp, Purple.copy(.18f), RoundedCornerShape(20.dp))
            .clickable(onClick = click)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(icon, fontSize = 25.sp)
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = TextMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (garlandThemeActive) {
            GarlandDots(
                Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .padding(horizontal = 12.dp).padding(top = 5.dp).height(18.dp)
            )
        }
    }
}
@Composable private fun SmallAction(icon: String, label: String, modifier: Modifier, click: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(.06f))
            .clickable(onClick = click)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, color = Lilac, fontSize = 17.sp)
            Text(label, color = TextMuted, fontSize = 9.sp)
        }
        if (garlandThemeActive) {
            GarlandDots(
                Modifier.align(Alignment.TopCenter).width(62.dp)
                    .padding(top = 2.dp).height(13.dp)
            )
        }
    }
}
@Composable private fun CollectionItem(icon: String, title: String, desc: String, owned: Boolean, selected: Boolean, petId: String? = null, frameId: String? = null, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(if (selected) Color(0x443B3471) else CardA).border(1.dp, if (selected) Aqua.copy(.5f) else Color.White.copy(.05f), RoundedCornerShape(17.dp)).clickable(onClick = click).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (petId != null) PetArtwork(petId, size = 58.dp) else if (frameId != null) FrameArtwork(frameId, size = 58.dp, circular = true) else Text(icon, fontSize = 26.sp)
        Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(desc, color = TextMuted, fontSize = 9.sp, maxLines = 2) }
        Text(if (selected) "АКТИВЕН" else if (owned) "ВЫБРАТЬ" else "ЗАКРЫТО", color = if (selected) Aqua else TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable private fun ShopItem(icon: String, title: String, desc: String, price: Int, owned: Boolean, affordable: Boolean, petId: String? = null, frameId: String? = null, buy: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardA).border(1.dp, Color.White.copy(.055f), RoundedCornerShape(17.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (petId != null) PetArtwork(petId, size = 58.dp) else if (frameId != null) FrameArtwork(frameId, size = 58.dp, circular = true) else Text(icon, fontSize = 27.sp)
        Column(Modifier.weight(1f).padding(start = 11.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(desc, color = TextMuted, fontSize = 9.sp, maxLines = 2) }
        if (owned) Text("КУПЛЕНО", color = Aqua, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        else Button(onClick = buy, enabled = affordable, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple, disabledContainerColor = Color(0xFF39354E))) {
            Row(verticalAlignment = Alignment.CenterVertically) { CoinIcon(Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text("$price", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        }
    }
}
@Composable private fun ActionRow(icon: String, title: String, desc: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardA).clickable(onClick = click).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 23.sp); Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(desc, color = TextMuted, fontSize = 10.sp) }; Text("›", color = Purple, fontSize = 24.sp)
    }
}
