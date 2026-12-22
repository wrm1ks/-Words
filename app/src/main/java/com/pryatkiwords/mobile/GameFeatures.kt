package com.pryatkiwords.mobile

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.random.Random

data class RewardDisplay(val amount: String, val label: String, val type: String)
data class RouletteOutcome(val state: GameState, val spins: Int, val hints: Int, val reveals: Int, val coinsSpent: Int, val message: String)

@Composable
fun RewardPopup(title: String, subtitle: String, rewards: List<RewardDisplay>, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF29245A), Color(0xFF17162F), Color(0xFF102638)))).border(1.dp, Color(0xFF8F7BFF).copy(.7f), RoundedCornerShape(28.dp)).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text("НАГРАДА ПОЛУЧЕНА", color = Color(0xFF78E6E7), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(subtitle, color = Color(0xFFAAA6C9), fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            rewards.forEach { reward ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color.White.copy(.07f)).border(1.dp, Color.White.copy(.07f), RoundedCornerShape(15.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    when (reward.type) {
                        "coin" -> CoinIcon(Modifier.size(34.dp))
                        "hint" -> HintIcon(Modifier.size(34.dp))
                        "frame" -> Text("◇", color = Color(0xFFC9B9FF), fontSize = 30.sp, fontWeight = FontWeight.Black)
                        "pet" -> Text("✦", color = Color(0xFFFFD477), fontSize = 30.sp, fontWeight = FontWeight.Black)
                        "reveal" -> Text("✧", color = Color(0xFF8DDCF6), fontSize = 30.sp, fontWeight = FontWeight.Black)
                        "empty" -> Text("❄", color = Color(0xFFBDEBFF), fontSize = 30.sp)
                        else -> Text("✦", color = Color(0xFFFFD477), fontSize = 30.sp)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(reward.amount, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text(reward.label, color = Color(0xFFAAA6C9), fontSize = 10.sp)
                    }
                }
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF805BE0)), shape = RoundedCornerShape(15.dp)) {
                Text("ЗАКРЫТЬ", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }
    }
}


@Composable
private fun FeaturePageHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("‹", color = Color(0xFFFFA8C8), fontSize = 32.sp, modifier = Modifier.clickable(onClick = onBack))
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(subtitle, color = Color(0xFFAAA6C9), fontSize = 10.sp)
        }
    }
}
@Composable
fun WordBookScreen(catalog: GameCatalog, game: GameState, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }; var filter by remember { mutableStateOf("all") }; var category by remember { mutableStateOf("Все категории") }
    val allWords = remember(catalog) { catalog.levels.flatMap { it.words + it.bonus }.distinct().sorted() }
    val categories = remember(allWords) { allWords.map { wordBookInfo(it).second }.distinct().sorted() }
    val foundCount = allWords.count { it in game.bookFoundWords }
    val visible = allWords.filter { w -> (query.isBlank() || w.contains(query.trim(), true)) && (filter == "all" || (filter == "found" && w in game.bookFoundWords) || (filter == "hidden" && w !in game.bookFoundWords)) && (category == "Все категории" || wordBookInfo(w).second == category) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        FeaturePageHeader("КНИГА СЛОВ", "Твоя коллекция открытий", onBack)
        Text("$foundCount из ${allWords.size} слов · ${if (allWords.isEmpty()) 0 else foundCount * 100 / allWords.size}% коллекции", color = Color(0xFFFFD477), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { if (allWords.isEmpty()) 0f else foundCount.toFloat() / allWords.size }, modifier = Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 10.dp), color = Color(0xFFFFA8C8), trackColor = Color.White.copy(.1f))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Найти слово") })
        Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("Все") })
            FilterChip(selected = filter == "found", onClick = { filter = "found" }, label = { Text("Найденные") })
            FilterChip(selected = filter == "hidden", onClick = { filter = "hidden" }, label = { Text("Скрытые") })
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            FilterChip(selected = category == "Все категории", onClick = { category = "Все категории" }, label = { Text("Все категории") })
            categories.forEach { cat -> FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) }) }
        }
        if (visible.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Ничего не найдено", color = Color(0xFFAAA6C9)) }
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(visible, key = { it }) { word ->
                val isFound = word in game.bookFoundWords; val info = wordBookInfo(word)
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(if (isFound) Color(0xFF34213B) else Color(0xFF19172B)).border(1.dp, if (isFound) Color(0xFFFF8FB8).copy(.45f) else Color.White.copy(.07f), RoundedCornerShape(15.dp)).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Text(if (isFound) word else "•••••", color = if (isFound) Color.White else Color(0xFF85819B), fontSize = 17.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f)); Text(wordBookRarity(word), color = wordBookRarityColor(word), fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    Text(if (isFound) "✨ Открыто в коллекции" else "🔒 Ещё не найдено", color = Color(0xFFAAA6C9), fontSize = 10.sp)
                    Text("📚 ${info.second}", color = Color(0xFFFFA8C8), fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    if (isFound) Text(info.first, color = Color.White.copy(.78f), fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
        }
    }
}
private fun wordBookInfo(word: String): Pair<String, String> {
    val known = mapOf("КОМПАС" to ("Прибор для определения сторон света." to "Путешествия"), "КАЛЕНДАРЬ" to ("Система для счёта дней, недель и месяцев." to "Время"), "БИБЛИОТЕКА" to ("Место, где хранят и выдают книги." to "Культура"), "ПЛАНЕТА" to ("Крупное небесное тело, вращающееся вокруг звезды." to "Космос"), "КОМЕТА" to ("Небесное тело, движущееся вокруг Солнца." to "Космос"), "МАТЕРИК" to ("Крупный массив суши." to "География"), "ПРИРОДА" to ("Всё живое и неживое вокруг нас." to "Природа"), "ЗВЕРЁК" to ("Небольшое животное." to "Животные"), "РАСТЕНИЕ" to ("Живой организм, обычно растущий в земле." to "Природа"), "ВОДОПАД" to ("Поток воды, падающий с уступа реки." to "Природа"), "МУЗЕЙ" to ("Место, где хранят исторические и культурные предметы." to "Культура"), "ТЕАТР" to ("Место, где актёры показывают спектакли." to "Культура"), "СКАЗКА" to ("Вымышленная история." to "Литература"), "ФОНАРИК" to ("Небольшой переносной источник света." to "Предметы"), "КОРАБЛИК" to ("Небольшое судно." to "Транспорт"), "МАЯЧОК" to ("Небольшой маяк или сигнальный огонёк." to "Предметы"), "СНЕЖИНКА" to ("Кристалл льда в облаках." to "Погода"), "ПОДАРОК" to ("Вещь, которую дарят." to "Предметы"), "ПУТЕШЕСТВИЕ" to ("Поездка или путь в новые места." to "Путешествия"), "ЗВЕЗДОЧЁТ" to ("Тот, кто наблюдает за звёздами." to "Космос"), "ЛАБИРИНТ" to ("Сложная сеть ходов." to "Загадки"), "ПРИКЛЮЧЕНИЕ" to ("Необычное и интересное событие." to "Путешествия"), "СОКРОВИЩЕ" to ("Очень ценная вещь или клад." to "Сокровища"), "ВОЛШЕБСТВО" to ("Сказочное действие." to "Фантазия"), "ИССЛЕДОВАТЕЛЬ" to ("Человек, который изучает новое." to "Наука"), "КОТ" to ("Домашнее животное семейства кошачьих." to "Животные"), "СОБАКА" to ("Домашнее животное, известное преданностью." to "Животные"), "ЛИСА" to ("Хищное животное с пушистым хвостом." to "Животные"), "СЛОН" to ("Крупное наземное животное с хоботом." to "Животные"), "ЯБЛОКО" to ("Сочный плод яблони." to "Еда"), "СОЛНЦЕ" to ("Звезда, освещающая Землю." to "Космос"), "ЛУНА" to ("Естественный спутник Земли." to "Космос"), "ЗВЕЗДА" to ("Большой раскалённый шар газа в космосе." to "Космос"), "МОРЕ" to ("Часть океана." to "География"), "РЕКА" to ("Естественный поток воды." to "География"), "ГОРА" to ("Высокая форма рельефа." to "География"), "ДОРОГА" to ("Путь для движения людей и транспорта." to "Транспорт"), "ДОМ" to ("Здание для жилья." to "Дом"), "СТОЛ" to ("Предмет мебели с ровной поверхностью." to "Дом"), "КНИГА" to ("Произведение для чтения." to "Культура"), "ЦВЕТОК" to ("Часть растения, часто яркая и ароматная." to "Природа"), "ВЕСНА" to ("Время года между зимой и летом." to "Время"), "ЗИМА" to ("Самое холодное время года." to "Время"), "ЛЕТО" to ("Самое тёплое время года." to "Время"), "ОСЕНЬ" to ("Время года между летом и зимой." to "Время"), "ВОДА" to ("Прозрачная жидкость, необходимая для жизни." to "Природа"), "РАДУГА" to ("Цветная дуга в небе после дождя." to "Погода"), "КАРТА" to ("Изображение местности." to "География"), "ТЕЛЕФОН" to ("Устройство для связи." to "Техника"), "ПИАНИНО" to ("Клавишный музыкальный инструмент." to "Музыка"), "ЧЕМОДАН" to ("Вместительная сумка для поездок." to "Путешествия"), "КОРАБЛЬ" to ("Большое судно для плавания." to "Транспорт"), "ВИНОГРАД" to ("Сочные ягоды, растущие гроздьями." to "Еда"), "ТУМАН" to ("Скопление мелких капель воды у земли." to "Погода"))
    return known[word] ?: ("Слово из коллекции «Прятки Words». Найди его в уровнях и пополни словарик." to when { word.length <= 3 -> "Короткие слова"; word.length <= 5 -> "Слова средней длины"; else -> "Длинные слова" })
}
private fun wordBookHash(word: String): Int = (word.fold(7L) { acc, c -> (acc * 31L + c.code) and 0xFFFFFFFFL } % 100L).toInt()
private fun wordBookRarity(word: String): String { val n = wordBookHash(word); return when { n < 62 -> "⚪ Обычное"; n < 85 -> "🔵 Редкое"; n < 97 -> "🟣 Эпическое"; else -> "🟡 Легендарное" } }
private fun wordBookRarityColor(word: String): Color { val n = wordBookHash(word); return when { n < 62 -> Color(0xFF9CA3AF); n < 85 -> Color(0xFF55B9FF); n < 97 -> Color(0xFFBD76FF); else -> Color(0xFFFFD166) } }
@Composable
fun DailyCalendarScreen(game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    val status = GameFeatures.dailyCalendarStatus(game); val todayClaimed = !status.canClaim
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        FeaturePageHeader("ЕЖЕДНЕВНЫЕ НАГРАДЫ", "Календарь на 30 дней", onBack)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF211B3C)).border(1.dp, Color(0xFFFFA8C8).copy(.35f), RoundedCornerShape(20.dp)).padding(14.dp)) {
            Text("🔥 Серия: ${status.streak} ${when { status.streak % 10 == 1 && status.streak % 100 != 11 -> "день"; status.streak % 10 in 2..4 && status.streak % 100 !in 12..14 -> "дня"; else -> "дней" }}", color = Color(0xFFFFA8C8), fontWeight = FontWeight.Black, fontSize = 16.sp)
            Text(if (todayClaimed) "Награда за сегодня уже получена" else "Заходи каждый день — награда растёт", color = Color(0xFFAAA6C9), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        LazyVerticalGrid(columns = GridCells.Fixed(5), modifier = Modifier.weight(1f).padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(GameFeatures.dailyRewards) { reward ->
                val claimed = status.claimedDay == reward.day; val past = status.claimedDay?.let { reward.day < it } ?: (reward.day < status.nextDay); val current = !todayClaimed && reward.day == status.nextDay; val jackpot = reward.day == 7 || reward.day == 14 || reward.day == 21 || reward.day == 30
                val bg = when { claimed -> Color(0xFF3B2947); current -> Color(0xFF59324F); jackpot -> Color(0xFF342A4D); else -> Color(0xFF19172B) }
                Column(Modifier.aspectRatio(.82f).clip(RoundedCornerShape(13.dp)).background(bg).border(if (current) 2.dp else 1.dp, if (current) Color(0xFFFF8FB8) else Color.White.copy(if (jackpot) .2f else .06f), RoundedCornerShape(13.dp)).padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("ДЕНЬ ${reward.day}", color = if (current || jackpot) Color(0xFFFFA8C8) else Color(0xFFAAA6C9), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(if (claimed) "✓" else reward.icon, color = Color.White, fontSize = 18.sp, modifier = Modifier.padding(vertical = 3.dp))
                    Text(if (reward.coins > 0) "+${reward.coins}" else "+${reward.hints} 💡", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    if (past && !claimed) Text("✓", color = Color(0xFF63E4A5), fontSize = 8.sp)
                }
            }
        }
        Button(onClick = { val (updated, message) = GameFeatures.claimDaily(game); onUpdate(updated); notify(message) }, enabled = status.canClaim, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6FA5), disabledContainerColor = Color(0xFF493044))) { Text(if (todayClaimed) "УЖЕ ПОЛУЧЕНО СЕГОДНЯ" else "ЗАБРАТЬ НАГРАДУ", fontWeight = FontWeight.Black) }
    }
}
@Composable
fun NewYearEventScreen(game:GameState,onUpdate:(GameState)->Unit,notify:(String)->Unit,onBack:()->Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),contentPadding=PaddingValues(top=20.dp,bottom=28.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("НОВОГОДНИЙ ИВЕНТ",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Black)
                    Text("Сундук, леденцы и зимние эффекты",color=Color(0xFFAAA6C9),fontSize=11.sp)
                }
                TextButton(onClick=onBack){Text("Назад")}
            }
        }
        item { NewYearEventPanel(game,onUpdate,notify) }
        item { FeaturePanel("❄️ ЗИМНЯЯ ЛАВКА","Снегопад для экрана игры") {
            Text(if(GameFeatures.snowOwned(game)) "Снегопад куплен. Включить или выключить его можно только в профиле." else "Купи эффект здесь, а включай и выключай его в профиле.",color=Color(0xFFAAA6C9),fontSize=11.sp)
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                if(GameFeatures.snowOwned(game)) Text("КУПЛЕНО",color=Color(0xFFFFD477),fontWeight=FontWeight.Black)
                else Row(verticalAlignment=Alignment.CenterVertically){CoinIcon(Modifier.size(17.dp));Spacer(Modifier.width(4.dp));Text("500",color=Color(0xFFFFD477),fontWeight=FontWeight.Black)}
                if(GameFeatures.snowOwned(game)) Text("КУПЛЕНО • ВКЛЮЧЕНИЕ В ПРОФИЛЕ",color=Color(0xFFFFD477),fontSize=9.sp,fontWeight=FontWeight.Bold)
                else Button(onClick={val (s,msg)=GameFeatures.buyWinterSnow(game);onUpdate(s);notify(msg)},enabled=game.coins>=500){Text("Купить")}
            }
        } }
    }
}

@Composable
fun WinterShopScreen(game: GameState, onUpdate:(GameState)->Unit, notify:(String)->Unit, onBack:()->Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp), contentPadding=PaddingValues(top=20.dp,bottom=28.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("❄️ ЗИМНИЙ МАГАЗИН",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Black)
                    Text("Отдельный сезонный раздел",color=Color(0xFFAAA6C9),fontSize=11.sp)
                }
                TextButton(onClick=onBack){Text("Назад")}
            }
        }
        item { FeaturePanel("🌨️ СНЕГОПАД","Украшение экрана победы") {
            Text(if(GameFeatures.snowOwned(game)) "Снегопад уже принадлежит тебе. Его можно включать и выключать." else "Купи эффект здесь, а включай и выключай его в профиле.", color=Color(0xFFAAA6C9),fontSize=11.sp)
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                if(GameFeatures.snowOwned(game)) Text("КУПЛЕНО",color=Color(0xFFFFD477),fontWeight=FontWeight.Black)
                else Row(verticalAlignment=Alignment.CenterVertically){CoinIcon(Modifier.size(17.dp));Spacer(Modifier.width(4.dp));Text("500",color=Color(0xFFFFD477),fontWeight=FontWeight.Black)}
                if(GameFeatures.snowOwned(game)) Text("КУПЛЕНО • ВКЛЮЧЕНИЕ В ПРОФИЛЕ",color=Color(0xFFFFD477),fontSize=9.sp,fontWeight=FontWeight.Bold)
                else Button(onClick={val (s,msg)=GameFeatures.buyWinterSnow(game);onUpdate(s);notify(msg)},enabled=game.coins>=500){Text("Купить")}
            }
        } }
        item { Text("Сезонные предметы, купленные ранее, остаются в сохранении. Их включение доступно в разделе «События».",color=Color(0xFFAAA6C9),fontSize=10.sp) }
    }
}

@Composable
fun NewYearEventPanel(game: GameState,onUpdate:(GameState)->Unit,notify:(String)->Unit,onOpen:()->Unit = {}) {
    var rewardDialog by remember { mutableStateOf<List<RewardDisplay>?>(null) }
    var showOddsDialog by remember { mutableStateOf(false) }
    val candies=GameFeatures.newYearCandies(game)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF173C55),Color(0xFF34214F),Color(0xFF572746)))).border(1.dp,Color(0xFFFFD98A).copy(.65f),RoundedCornerShape(22.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick=onOpen)){Text("НОВЫЙ ГОД!",color=Color(0xFFFFE7A8),fontSize=17.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp);Text("Зимний праздничный ивент · открыть",color=Color(0xFFD8E9FF),fontSize=10.sp)}
            Text("❄  ✦  ❄",color=Color(0xFFBDEBFF),fontSize=17.sp)
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.Black.copy(.18f)).padding(horizontal=12.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically) {
            NewYearCandyIcon(Modifier.size(29.dp))
            Column(Modifier.weight(1f).padding(start=9.dp)){Text("ТВОИ ЛЕДЕНЦЫ",color=Color(0xFFFFE7A8),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp);Text("$candies",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Black)}
            Text("+5–12 за уровень",color=Color(0xFFD8E9FF),fontSize=9.sp,fontWeight=FontWeight.Bold)
        }
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            NewYearChestArtwork(Modifier.size(width=68.dp,height=58.dp))
            Column(Modifier.weight(1f)) {
                Text("НОВОГОДНИЙ СУНДУК",color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Black)
                Text("2 питомца • 2 праздничные рамки",color=Color(0xFFD8E9FF),fontSize=9.sp)
                Row(verticalAlignment=Alignment.CenterVertically){NewYearCandyIcon(Modifier.size(15.dp));Spacer(Modifier.width(4.dp));Text("30 леденцов за открытие",color=Color(0xFFFFE7A8),fontSize=10.sp,fontWeight=FontWeight.Bold)}
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            TextButton(onClick={showOddsDialog=true},modifier=Modifier.size(46.dp),shape=CircleShape,colors=ButtonDefaults.textButtonColors(contentColor=Color(0xFFFFE7A8))) { Text("?",fontSize=21.sp,fontWeight=FontWeight.Black) }
            Button(onClick={
                if(candies<30) notify("Нужно ещё ${30-candies} леденцов")
                else { val (updated,rewards)=GameFeatures.openNewYearChest(game);onUpdate(updated);rewardDialog=rewards }
            },enabled=candies>=30,modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFE7A94D),disabledContainerColor=Color(0xFF65566A)),shape=RoundedCornerShape(14.dp)) {
                if(candies>=30) { NewYearCandyIcon(Modifier.size(19.dp)); Spacer(Modifier.width(7.dp)); Text("30",color=Color.White,fontWeight=FontWeight.Black,fontSize=14.sp) }
                else Text("ЕЩЁ ${30-candies} ЛЕДЕНЦОВ",color=Color.White,fontWeight=FontWeight.Black,fontSize=11.sp)
            }
        }
    }
    rewardDialog?.let { rewards ->
        val empty=rewards.firstOrNull()?.type=="empty"
        RewardPopup("НОВОГОДНИЙ СУНДУК",if(empty)"В этот раз внутри ничего не оказалось. Попробуй ещё раз!" else "Праздничная награда добавлена в твою коллекцию.",rewards){rewardDialog=null}
    }
    if(showOddsDialog) {
        Dialog(onDismissRequest={showOddsDialog=false}) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Brush.verticalGradient(listOf(Color(0xFF273C65),Color(0xFF171A38)))).border(1.dp,Color(0xFFFFD98A).copy(.7f),RoundedCornerShape(26.dp)).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("ШАНСЫ НОВОГОДНЕГО СУНДУКА",color=Color(0xFFFFE7A8),fontSize=15.sp,fontWeight=FontWeight.Black)
                Text("Каждое открытие независимо от предыдущих.",color=Color(0xFFD8E9FF),fontSize=11.sp)
                OddsLine("Пустой сундук","40%")
                OddsLine("Снежок — питомец","15%")
                OddsLine("Плюш — питомец","15%")
                OddsLine("Праздничная — рамка","15%")
                OddsLine("Полярное сияние — рамка","15%")
                TextButton(onClick={showOddsDialog=false},modifier=Modifier.align(Alignment.End)){Text("Понятно")}
            }
        }
    }
}
@Composable
private fun OddsLine(label:String, chance:String) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(.06f)).padding(12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
        Text(label,color=Color.White,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
        Text(chance,color=Color(0xFFFFD477),fontSize=12.sp,fontWeight=FontWeight.Black)
    }
}
@Composable
private fun NewYearCandyIcon(modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val w=size.width; val h=size.height; val cx=w*.5f; val cy=h*.38f; val r=size.minDimension*.27f
        drawLine(Color(0xFFFFF0D5),Offset(cx+r*.1f,cy+r*.55f),Offset(cx+r*.38f,h*.96f),size.minDimension*.10f)
        drawCircle(Color(0xFFB82E45),r*1.2f,Offset(cx,cy))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF2E0),Color(0xFFE94C62))),r*.94f,Offset(cx,cy))
        drawCircle(Color(0xFFE94C62),r*.73f,Offset(cx,cy))
        drawArc(Color.White,210f,115f,false,Offset(cx-r*.62f,cy-r*.62f),androidx.compose.ui.geometry.Size(r*1.24f,r*1.24f),style=androidx.compose.ui.graphics.drawscope.Stroke(size.minDimension*.09f))
        drawCircle(Color.White.copy(.8f),size.minDimension*.045f,Offset(cx-r*.34f,cy-r*.38f))
    }
}
@Composable
private fun NewYearChestArtwork(modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val w=size.width;val h=size.height
        drawRoundRect(Color(0xFF7B3B2B),Offset(w*.12f,h*.43f),androidx.compose.ui.geometry.Size(w*.76f,h*.48f),androidx.compose.ui.geometry.CornerRadius(w*.10f))
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFD982),Color(0xFFB96B30))),Offset(w*.12f,h*.31f),androidx.compose.ui.geometry.Size(w*.76f,h*.25f),androidx.compose.ui.geometry.CornerRadius(w*.12f))
        drawRoundRect(Color(0xFFFFD982),Offset(w*.12f,h*.43f),androidx.compose.ui.geometry.Size(w*.76f,h*.48f),androidx.compose.ui.geometry.CornerRadius(w*.10f),style=androidx.compose.ui.graphics.drawscope.Stroke(w*.045f))
        drawRoundRect(Color(0xFFDA3F56),Offset(w*.44f,h*.34f),androidx.compose.ui.geometry.Size(w*.12f,h*.57f),androidx.compose.ui.geometry.CornerRadius(w*.025f))
        drawRoundRect(Color(0xFFDA3F56),Offset(w*.30f,h*.51f),androidx.compose.ui.geometry.Size(w*.40f,h*.10f),androidx.compose.ui.geometry.CornerRadius(w*.03f))
        drawCircle(Color(0xFFFFE7A8),w*.075f,Offset(w*.5f,h*.63f));drawCircle(Color.White,w*.045f,Offset(w*.5f,h*.63f))
        drawCircle(Color.White.copy(.9f),w*.055f,Offset(w*.20f,h*.23f));drawCircle(Color.White.copy(.8f),w*.045f,Offset(w*.78f,h*.18f))
    }
}

@Composable
fun FeatureHubScreen(game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    var weekly by remember { mutableStateOf(false) }
    val tasks = GameFeatures.getTasks(game, weekly)
    val todayClaimed = game.lastDailyClaim > 0 && java.time.Instant.ofEpochMilli(game.lastDailyClaim).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 20.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("СОБЫТИЯ И НАГРАДЫ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text("Задания и ежедневные награды", color = Color(0xFFAAA6C9), fontSize = 11.sp)
                }
                TextButton(onClick = onBack) { Text("Назад") }
            }
        }
        item { FeaturePanel("ЕЖЕДНЕВНАЯ НАГРАДА", "Ежедневный бонус за вход в игру") {
            Button(onClick = { val (s, msg) = GameFeatures.claimDaily(game); onUpdate(s); notify(msg) }, enabled = !todayClaimed) { Text(if (todayClaimed) "Получено сегодня" else "Забрать награду") }
        } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !weekly, onClick = { weekly = false }, label = { Text("Ежедневные") })
                FilterChip(selected = weekly, onClick = { weekly = true }, label = { Text("Еженедельные") })
            }
        }
        items(tasks, key = { (if (it.weekly) "w_" else "d_") + it.id }) { task ->
            FeaturePanel(if (task.weekly) "НЕДЕЛЯ" else "СЕГОДНЯ", task.title) {
                LinearProgressIndicator(progress = { task.progress.toFloat() / task.target }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${task.progress.coerceAtMost(task.target)} / ${task.target}", color = Color(0xFFAAA6C9), fontSize = 11.sp)
                    Text("+${task.reward} монет", color = Color(0xFFFFD477), fontWeight = FontWeight.Bold)
                }
                if (task.claimed || task.progress >= task.target) Text("Выполнено", color = Color(0xFF63E4E8), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun RouletteScreen(game: GameState, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    var multiplier by remember { mutableIntStateOf(1) }
    var spins by remember { mutableIntStateOf(0) }
    var rewardDialog by remember { mutableStateOf<List<RewardDisplay>?>(null) }
    var isSpinning by remember { mutableStateOf(false) }
    val rotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = spins * 720f, animationSpec = androidx.compose.animation.core.tween(1500, easing = androidx.compose.animation.core.FastOutSlowInEasing), label = "roulette_spin"
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color(0xFFC9B9FF), fontSize = 32.sp, modifier = Modifier.clickable(onClick = onBack).padding(end = 10.dp))
            Column(Modifier.weight(1f)) {
                Text("РУЛЕТКА УДАЧИ", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("Колесо наград • каждый прокрут — сюрприз", color = Color(0xFFAAA6C9), fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoinIcon(Modifier.size(19.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${game.coins}", color = Color(0xFFFFD477), fontSize = 17.sp, fontWeight = FontWeight.Black)
                }
                Text("МОНЕТЫ", color = Color(0xFFAAA6C9), fontSize = 8.sp, letterSpacing = 1.sp)
            }
        }
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF34245F), Color(0xFF171632), Color(0xFF0D2738)))).border(1.dp, Color(0xFF9A7BFF).copy(.45f), RoundedCornerShape(28.dp)).padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ТВОЯ УДАЧА УЖЕ РЯДОМ", color = Color(0xFFC5B4FF), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Box(contentAlignment = Alignment.TopCenter) {
                    Box(Modifier.size(236.dp)) {
                        Canvas(Modifier.fillMaxSize()) {
                            val pad = 9.dp.toPx()
                            val diameter = size.minDimension - pad * 2
                            val topLeft = Offset(pad, pad)
                            val colors = listOf(Color(0xFF31C6C8), Color(0xFF8A65E8), Color(0xFFF3B94F), Color(0xFFE56D9A), Color(0xFF438DD8), Color(0xFF63C69A), Color(0xFFB27BEA), Color(0xFFE58C45))
                            rotate(rotation, center) {
                                drawCircle(Color(0xFFFFD77A), diameter / 2f + 6.dp.toPx(), center, style = androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx()))
                                colors.forEachIndexed { index, color ->
                                    drawArc(color, index * 45f, 45f, true, topLeft, androidx.compose.ui.geometry.Size(diameter, diameter))
                                    drawArc(Color.White.copy(.24f), index * 45f, 45f, true, topLeft, androidx.compose.ui.geometry.Size(diameter, diameter), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                                }
                                drawCircle(Color(0xFF17132F), diameter * .18f, center)
                                drawCircle(Color(0xFFFFE6A1), diameter * .145f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()))
                                drawCircle(Color(0xFFFFC44D), diameter * .105f, center)
                                drawCircle(Color.White.copy(.8f), diameter * .025f, Offset(center.x - diameter * .04f, center.y - diameter * .04f))
                            }
                        }
                        Box(Modifier.fillMaxSize().graphicsLayer(rotationZ = rotation)) {
                            WheelPrizeLabel(true, Modifier.align(Alignment.TopCenter).offset(y = 23.dp))
                            WheelPrizeLabel(false, Modifier.align(Alignment.CenterEnd).offset(x = (-7).dp, y = (-58).dp))
                            WheelPrizeLabel(true, Modifier.align(Alignment.BottomEnd).offset(x = (-12).dp, y = (-28).dp))
                            WheelPrizeLabel(false, Modifier.align(Alignment.BottomCenter).offset(y = (-8).dp))
                            WheelPrizeLabel(true, Modifier.align(Alignment.BottomStart).offset(x = 12.dp, y = (-28).dp))
                            WheelPrizeLabel(false, Modifier.align(Alignment.CenterStart).offset(x = 7.dp, y = (-58).dp))
                            WheelPrizeLabel(true, Modifier.align(Alignment.TopStart).offset(x = 14.dp, y = 31.dp))
                            WheelPrizeLabel(false, Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = 31.dp))
                        }
                    }
                    Canvas(Modifier.size(width = 34.dp, height = 38.dp)) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(size.width * .08f, size.height * .08f)
                            quadraticTo(size.width / 2f, -size.height * .18f, size.width * .92f, size.height * .08f)
                            close()
                        }
                        drawPath(path, Brush.verticalGradient(listOf(Color(0xFFFFF0B0), Color(0xFFFF9E32))))
                        drawPath(path, Color.White.copy(.8f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                    }
                }
                Text("ПРОКРУТОК: ${GameFeatures.rouletteCount(game)}", color = Color(0xFFAAA6C9), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
        FeaturePanel("НАГРАДЫ", "Подсказки и открытия слов") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).background(Color(0xFF29244D)).padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    HintIcon(Modifier.size(32.dp))
                    Column(Modifier.padding(start = 8.dp)) {
                        Text("${game.hints}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HintIcon(Modifier.size(14.dp))
                            Text("Подсказки", color = Color(0xFFAAA6C9), fontSize = 9.sp)
                        }
                    }
                }
                Column(Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).background(Color(0xFF29244D)).padding(11.dp)) {
                    Text("✦  ${game.revealHints}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("Полные открытия", color = Color(0xFFAAA6C9), fontSize = 9.sp)
                }
            }
            Text("Одна прокрутка стоит 10 монет. Выбери количество и нажми кнопку.", color = Color(0xFFAAA6C9), fontSize = 10.sp)
        }
        FeaturePanel("СКОЛЬКО КРУТИМ?", "Цена: ${multiplier * 10} монет") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf(1, 2, 3, 5, 10).forEach { count ->
                    FilterChip(selected = multiplier == count, onClick = { multiplier = count }, label = { Text("×$count") })
                }
            }
            Button(onClick = {
                val outcome = GameFeatures.spinDetailed(game, multiplier)
                if (outcome.hints + outcome.reveals > 0) {
                    onUpdate(outcome.state)
                    spins += multiplier
                    isSpinning = true
                    rewardDialog = buildList {
                        if (outcome.hints > 0) add(RewardDisplay("+${outcome.hints}", "подсказки", "hint"))
                        if (outcome.reveals > 0) add(RewardDisplay("+${outcome.reveals}", "полные открытия слов", "reveal"))
                    }
                } else notify(outcome.message)
            }, enabled = game.coins >= multiplier * 10 && !isSpinning, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8756D8))) {
                Text("КРУТИТЬ ×$multiplier  •  ${multiplier * 10} МОНЕТ", fontWeight = FontWeight.Black)
            }
        }
    }
    rewardDialog?.let { rewards ->
        RewardPopup("РУЛЕТКА", "Выпало за ${multiplier} прокруток", rewards) {
            rewardDialog = null
            isSpinning = false
        }
    }
}

@Composable
private fun WheelPrizeLabel(isHint: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        if (isHint) {
            HintIcon(Modifier.size(17.dp))
            Text("1–3", color = Color.White, fontSize = 8.sp, lineHeight = 9.sp, fontWeight = FontWeight.Black)
            Text("ПОДСКАЗКИ", color = Color.White, fontSize = 5.sp, lineHeight = 6.sp, fontWeight = FontWeight.Black, letterSpacing = .1.sp)
        } else {
            Text("✦", color = Color(0xFFFFE6A1), fontSize = 15.sp, lineHeight = 15.sp, fontWeight = FontWeight.Black)
            Text("1–3", color = Color.White, fontSize = 8.sp, lineHeight = 9.sp, fontWeight = FontWeight.Black)
            Text("ОТКРЫТИЯ", color = Color.White, fontSize = 5.sp, lineHeight = 6.sp, fontWeight = FontWeight.Black, letterSpacing = .1.sp)
        }
    }
}

@Composable
fun HintIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h * .39f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF7B5), Color(0xFFFFC34D), Color(0xFFFF8B35)), center = c, radius = w * .48f), w * .27f, c)
        drawCircle(Color.White.copy(.65f), w * .075f, Offset(c.x - w * .09f, c.y - h * .10f))
        val bulb = androidx.compose.ui.graphics.Path().apply {
            moveTo(c.x - w * .19f, c.y + h * .03f)
            quadraticTo(c.x - w * .17f, c.y + h * .25f, c.x - w * .08f, c.y + h * .31f)
            lineTo(c.x - w * .07f, c.y + h * .40f)
            lineTo(c.x + w * .07f, c.y + h * .40f)
            lineTo(c.x + w * .08f, c.y + h * .31f)
            quadraticTo(c.x + w * .17f, c.y + h * .25f, c.x + w * .19f, c.y + h * .03f)
            close()
        }
        drawPath(bulb, Brush.verticalGradient(listOf(Color(0xFFFFF8C7), Color(0xFFFFC45B))))
        drawRoundRect(Color(0xFF8E4B26), Offset(c.x - w * .085f, c.y + h * .34f), androidx.compose.ui.geometry.Size(w * .17f, h * .10f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawRoundRect(Color(0xFFFFD978), Offset(c.x - w * .075f, c.y + h * .44f), androidx.compose.ui.geometry.Size(w * .15f, h * .065f), androidx.compose.ui.geometry.CornerRadius(w * .025f))
        for (i in 0..7) {
            val angle = i * Math.PI / 4.0
            val inner = w * .34f
            val outer = w * .44f
            drawLine(Color(0xFFFFE99A), Offset(c.x + kotlin.math.cos(angle).toFloat() * inner, c.y + kotlin.math.sin(angle).toFloat() * inner), Offset(c.x + kotlin.math.cos(angle).toFloat() * outer, c.y + kotlin.math.sin(angle).toFloat() * outer), w * .035f)
        }
    }
}

@Composable
private fun FeaturePanel(title:String,subtitle:String,content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF24204A),Color(0xFF17162F))),RoundedCornerShape(20.dp)).border(1.dp,Color.White.copy(.08f),RoundedCornerShape(20.dp)).padding(15.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Text(title,color=Color(0xFFFFD477),fontWeight=FontWeight.Black,fontSize=12.sp)
        Text(subtitle,color=Color.White,fontWeight=FontWeight.Bold,fontSize=14.sp)
        content()
    }
}

@Composable
fun SnowfallOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "winterSnow")
    val phase by transition.animateFloat(initialValue=0f,targetValue=1f,animationSpec=infiniteRepeatable(animation=tween(18000, easing=LinearEasing),repeatMode=RepeatMode.Restart),label="snowPhase")
    Canvas(modifier) {
        val width = size.width.coerceAtLeast(1f)
        val height = size.height.coerceAtLeast(1f)
        // Each flake completes an integer number of slow screen traversals per loop,
        // so it re-enters from above without a visible animation reset.
        repeat(72) { i ->
            val cycles = 1 + (i % 3)
            val sway = kotlin.math.sin((phase * 6.28318f * cycles + i * .81f).toDouble()).toFloat()
            val x = ((i * 137f + width * .5f + sway * width * (.008f + (i % 4) * .0025f)) % width)
            val y = ((i * height / 72f + phase * height * cycles) % height)
            val radius = 1.0f + (i % 5) * .62f
            val alpha = .38f + (i % 4) * .12f
            val center = Offset(x, y)
            drawCircle(Color(0xFFBDEBFF).copy(alpha=alpha*.18f), radius*2.6f, center)
            drawCircle(Color.White.copy(alpha=alpha), radius*.62f, center)
            val arm = radius * 2.0f
            val stroke = (radius*.34f).coerceAtLeast(.45f)
            // Six-armed crystalline snowflake, gently drifting side to side.
            for (armIndex in 0 until 3) {
                val angle = Math.PI * armIndex / 3.0
                val dx = kotlin.math.cos(angle).toFloat() * arm
                val dy = kotlin.math.sin(angle).toFloat() * arm
                drawLine(Color.White.copy(alpha=alpha*.82f), Offset(x-dx,y-dy), Offset(x+dx,y+dy), stroke)
            }
        }
    }
}
