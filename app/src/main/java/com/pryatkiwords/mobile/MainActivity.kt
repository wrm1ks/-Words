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
import androidx.compose.ui.draw.drawBehind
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

private enum class Screen { HOME, PLAY, COLLECTION, SHOP, PROFILE, ACHIEVEMENTS }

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
    fun update(next: GameState) { game = next; GameStorage.save(context, next) }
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
                        Screen.HOME -> HomeScreen(catalog, game, { screen = Screen.PLAY }, { screen = Screen.COLLECTION }, { screen = Screen.SHOP }, { screen = Screen.PROFILE }, { screen = Screen.ACHIEVEMENTS })
                        Screen.PLAY -> PlayScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.COLLECTION -> CollectionScreen(catalog, game, ::update, { screen = Screen.HOME })
                        Screen.SHOP -> ShopScreen(catalog, game, ::update, { toast = it }, { screen = Screen.HOME })
                        Screen.PROFILE -> ProfileScreen(catalog, game, { screen = Screen.ACHIEVEMENTS }, { exportLauncher.launch("pryatki-words-save.json") }, { importLauncher.launch(arrayOf("application/json", "text/plain")) }, { screen = Screen.HOME })
                        Screen.ACHIEVEMENTS -> AchievementsScreen(catalog, game, { screen = Screen.PROFILE })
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
private fun HomeScreen(catalog: GameCatalog, game: GameState, onPlay: () -> Unit, onCollection: () -> Unit, onShop: () -> Unit, onProfile: () -> Unit, onAchievements: () -> Unit) {
    val level = catalog.levels.getOrNull(game.levelIndex)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 24.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ПРЯТКИ", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("W O R D S   •   M O B I L E", color = Aqua, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🪙  ${game.coins}", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("МОНЕТЫ", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(listOf(Color(0xFF6549B8), Color(0xFF332B72), Color(0xFF14516A)))).border(1.dp, Lilac.copy(.35f), RoundedCornerShape(30.dp)).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ТВОЯ ВСЕЛЕННАЯ СЛОВ", color = Lilac, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Уровень ${game.levelIndex + 1}", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black)
                            Text("Ранг: ${rankName(game.playerLevel)}", color = Color.White.copy(.78f), fontSize = 12.sp)
                        }
                        Box(Modifier.size(86.dp).shadow(18.dp, CircleShape).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFFFFE6A1), Color(0xFFB88CFF), Color(0xFF5142A0)))).border(2.dp, Color.White.copy(.5f), CircleShape), contentAlignment = Alignment.Center) {
                            Text(catalog.pets.firstOrNull { it.id == game.selectedPet }?.emoji ?: "🦊", fontSize = 43.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ОПЫТ ИГРОКА", color = Lilac, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${game.levelXp} / 100 XP", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    ProgressBar(game.levelXp / 100f, Aqua)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStat("🏆", "${game.totalLevels}", "УРОВНЕЙ", Modifier.weight(1f))
                        MiniStat("🔤", "${game.totalWords}", "СЛОВ", Modifier.weight(1f))
                        MiniStat("💎", "${game.totalBonus}", "БОНУСОВ", Modifier.weight(1f))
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
                FeatureTile("🐾", "Коллекция", "Питомцы и рамки", Modifier.weight(1f), onCollection)
                FeatureTile("✨", "Магазин", "Редкие предметы", Modifier.weight(1f), onShop)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("🏆", "Достижения", "${game.achievements.size} открыто", Modifier.weight(1f), onAchievements)
                FeatureTile("👤", "Профиль", "Твоя статистика", Modifier.weight(1f), onProfile)
            }
        }
        item { Text("В каталоге ${@Composable
private fun PlayScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    val level = catalog.levels.getOrNull(game.levelIndex) ?: return
    val crossword = remember(game.levelIndex, level.words) { CrosswordBuilder.build(level.words) }
    var selected by remember(game.levelIndex) { mutableStateOf(emptyList<Int>()) }
    var shuffled by remember(game.levelIndex) { mutableStateOf(level.letters.indices.toList().shuffled()) }
    val selectedWord = selected.joinToString("") { level.letters[it] }
    val progress = if (level.words.isEmpty()) 0f else game.found.size.toFloat() / level.words.size
    val density = androidx.compose.ui.platform.LocalDensity.current
    val wheelRadius = if (level.letters.size <= 4) 84.dp else if (level.letters.size <= 5) 92.dp else 100.dp
    val letterRadiusPx = with(density) { 38.dp.toPx() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Lilac, fontSize = 32.sp, modifier = Modifier.clickable(onClick = onBack))
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("ГЛАВА ${game.levelIndex + 1}", color = Aqua, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Собери слова", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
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
                val cellSize = 29.dp
                val boardWidth = cellSize * crossword.cols
                val boardHeight = cellSize * crossword.rows
                Column(Modifier.width(boardWidth).height(boardHeight), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(crossword.rows) { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(crossword.cols) { col ->
                                val key = (row + crossword.minRow) to (col + crossword.minCol)
                                val letter = crossword.cells[key]
                                val revealed = letter != null && crossword.placements.any { p ->
                                    p.word in game.found && (0 until p.word.length).any { i ->
                                        (if (p.vertical) p.row + i else p.row) == key.first &&
                                            (if (p.vertical) p.col else p.col + i) == key.second
                                    }
                                }
                                Box(Modifier.size(cellSize).clip(RoundedCornerShape(6.dp)).background(if (letter == null) Color.Transparent else if (revealed) Color(0xFF278F98) else Color(0xFF211E3D)).border(if (letter == null) 0.dp else 1.dp, if (revealed) Aqua.copy(.65f) else Color.White.copy(.07f), RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                                    if (revealed && letter != null) Text(letter, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
            if (game.levelCompleted) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF287C79), Color(0xFF5142A0)))).clickable {
                    onUpdate(GameEngine.nextLevel(catalog, game)); selected = emptyList(); shuffled = level.letters.indices.toList().shuffled()
                }.padding(14.dp), contentAlignment = Alignment.Center) {
                    Text("УРОВЕНЬ ПРОЙДЕН • СЛЕДУЮЩИЙ  →", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
        GlassCard {
            Text(selectedWord.ifBlank { "ПРОВЕДИ ПО БУКВАМ" }, color = if (selected.isEmpty()) TextMuted else Gold, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    if (selected.size > 1) {
                        val radius = with(density) { wheelRadius.toPx() }
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val points = selected.map { index ->
                            val wheelPosition = shuffled.indexOf(index).coerceAtLeast(0)
                            val angle = -Math.PI / 2.0 + wheelPosition * (2.0 * Math.PI / shuffled.size)
                            Offset(center.x + radius * kotlin.math.cos(angle).toFloat(), center.y + radius * kotlin.math.sin(angle).toFloat())
                        }
                        points.zipWithNext().forEach { (a, b) -> drawLine(Color(0xFFFFD477), a, b, strokeWidth = with(density) { 7.dp.toPx() }) }
                    }
                }
                Box(Modifier.size(280.dp).pointerInput(game.levelIndex, game.levelCompleted, level.letters) {
                    detectDragGestures(
                        onDragStart = { point ->
                            if (!game.levelCompleted) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val radius = with(density) { wheelRadius.toPx() }
                                val hitPosition = shuffled.indices.firstOrNull { position ->
                                    val angle = -Math.PI / 2.0 + position * (2.0 * Math.PI / shuffled.size)
                                    val x = center.x + radius * kotlin.math.cos(angle).toFloat()
                                    val y = center.y + radius * kotlin.math.sin(angle).toFloat()
                                    (point - Offset(x, y)).getDistance() <= letterRadiusPx
                                }
                                selected = hitPosition?.let { listOf(shuffled[it]) } ?: emptyList()
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (!game.levelCompleted) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val radius = with(density) { wheelRadius.toPx() }
                                val hitPosition = shuffled.indices.firstOrNull { position ->
                                    val angle = -Math.PI / 2.0 + position * (2.0 * Math.PI / shuffled.size)
                                    val x = center.x + radius * kotlin.math.cos(angle).toFloat()
                                    val y = center.y + radius * kotlin.math.sin(angle).toFloat()
                                    (change.position - Offset(x, y)).getDistance() <= letterRadiusPx
                                }
                                val hit = hitPosition?.let { shuffled[it] }
                                if (hit != null) selected = when {
                                    selected.size >= 2 && hit == selected[selected.lastIndex - 1] -> selected.dropLast(1)
                                    hit !in selected -> selected + hit
                                    else -> selected
                                }
                            }
                        },
                        onDragEnd = {
                            if (selected.size >= 2 && !game.levelCompleted) {
                                val submittedWord = selected.joinToString("") { level.letters[it] }
                                val result = GameEngine.submit(catalog, game, submittedWord)
                                onUpdate(result.state); notify(result.message)
                            }
                            selected = emptyList()
                        },
                        onDragCancel = { selected = emptyList() }
                    )
                }) {
                    val centerOffset = 140.dp
                    shuffled.forEachIndexed { position, index ->
                        val letter = level.letters[index]
                        val angle = -Math.PI / 2.0 + position * (2.0 * Math.PI / shuffled.size)
                        val x = wheelRadius * kotlin.math.cos(angle).toFloat()
                        val y = wheelRadius * kotlin.math.sin(angle).toFloat()
                        val active = index in selected
                        Box(Modifier.align(Alignment.Center).offset(x = x, y = y).size(52.dp).shadow(if (active) 2.dp else 9.dp, CircleShape).clip(CircleShape)
                            .background(if (active) Brush.linearGradient(listOf(Color(0xFFFFE58B), Color(0xFFE88D26))) else Brush.linearGradient(listOf(Color(0xFF8C6AF0), Color(0xFF426DAE))))
                            .border(1.dp, if (active) Gold else Color.White.copy(.25f), CircleShape), contentAlignment = Alignment.Center) {
                            Text(letter, color = if (active) Color(0xFF302044) else Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Box(Modifier.align(Alignment.Center).size(82.dp).clip(CircleShape).background(Color(0xFF17152D).copy(.92f)).border(1.dp, Purple.copy(.35f), CircleShape), contentAlignment = Alignment.Center) {
                        Text(if (selected.isEmpty()) "WORDS" else selectedWord, color = if (selected.isEmpty()) TextMuted else Gold, fontSize = if (selectedWord.length > 6) 10.sp else 13.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallAction("↶", "Сброс", Modifier.weight(1f)) { selected = emptyList() }
                SmallAction("⇄", "Микс", Modifier.weight(1f)) { shuffled = shuffled.shuffled() }
                SmallAction("💡", "Подсказка", Modifier.weight(1.2f)) {
                    val result = GameEngine.useHint(catalog, game)
                    onUpdate(result.state); notify(result.message)
                }
            }
            Text("Подсказок: ${game.hints}  •  Проводи пальцем по буквам", color = TextMuted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}
ight.Black, letterSpacing = 1.sp)
            }
            Text("Подсказок: ${game.hints}  •  Бонусные слова дают монеты", color = TextMuted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun CollectionScreen(catalog: GameCatalog, game: GameState, onUpdate: (GameState) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageHeader("ТВОЯ КОЛЛЕКЦИЯ", "Питомцы и рамки", onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            item { Eyebrow("ПИТОМЦЫ • ${game.ownedPets.size} / ${catalog.pets.size}") }
            items(catalog.pets) { pet ->
                CollectionItem(pet.emoji, pet.name, pet.desc, pet.id in game.ownedPets, pet.id == game.selectedPet) {
                    if (pet.id in game.ownedPets) onUpdate(game.copy(selectedPet = if (game.selectedPet == pet.id) "" else pet.id))
                }
            }
            item { Spacer(Modifier.height(8.dp)); Eyebrow("РАМКИ • ${game.ownedFrames.size} / ${catalog.frames.size}") }
            items(catalog.frames) { frame ->
                CollectionItem(frame.emoji, frame.name, "Косметическое оформление профиля", frame.id in game.ownedFrames, frame.id == game.selectedFrame) {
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
                ShopItem(pet.emoji, pet.name, pet.desc, 1500, owned, game.coins >= 1500) {
                    if (!owned && game.coins >= 1500) { onUpdate(game.copy(coins = game.coins - 1500, ownedPets = game.ownedPets + pet.id)); notify("${pet.name} теперь твой!") }
                    else if (!owned) notify("Не хватает монет")
                }
            }
            item { Spacer(Modifier.height(8.dp)); Eyebrow("РАМКИ И ЭФФЕКТЫ") }
            items(catalog.frames) { frame ->
                val owned = frame.id in game.ownedFrames
                val price = frame.price.coerceAtLeast(1000)
                ShopItem(frame.emoji, frame.name, if (frame.shopOnly) "Редкая рамка с эффектом" else "Косметическая рамка", price, owned, game.coins >= price) {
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
                Box(Modifier.size(76.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Purple, CardB))).border(2.dp, Lilac, CircleShape), contentAlignment = Alignment.Center) {
                    Text(catalog.pets.firstOrNull { it.id == game.selectedPet }?.emoji ?: "🦊", fontSize = 37.sp)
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
@Composable private fun CollectionItem(icon: String, title: String, desc: String, owned: Boolean, selected: Boolean, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(if (selected) Color(0x443B3471) else CardA).border(1.dp, if (selected) Aqua.copy(.5f) else Color.White.copy(.05f), RoundedCornerShape(17.dp)).clickable(onClick = click).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 26.sp)
        Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(desc, color = TextMuted, fontSize = 9.sp, maxLines = 2) }
        Text(if (selected) "АКТИВЕН" else if (owned) "ВЫБРАТЬ" else "ЗАКРЫТО", color = if (selected) Aqua else TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable private fun ShopItem(icon: String, title: String, desc: String, price: Int, owned: Boolean, affordable: Boolean, buy: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardA).border(1.dp, Color.White.copy(.055f), RoundedCornerShape(17.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 27.sp)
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
