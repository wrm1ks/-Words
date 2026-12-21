package com.pryatkiwords.mobile

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

data class FeatureTask(val id: String, val title: String, val target: Int, val progress: Int, val reward: Int, val claimed: Boolean, val weekly: Boolean)

object GameFeatures {
    private fun read(state: GameState) = runCatching { JSONObject(state.featureStateJson.ifBlank { "{}" }) }.getOrDefault(JSONObject())
    private fun write(state: GameState, json: JSONObject) = state.copy(featureStateJson = json.toString())
    private fun tasks(json: JSONObject, key: String): List<FeatureTask> {
        val a = json.optJSONArray(key) ?: JSONArray()
        return (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let {
            FeatureTask(it.optString("id"), it.optString("title"), it.optInt("target", 1).coerceAtLeast(1),
                it.optInt("progress", 0).coerceAtLeast(0), it.optInt("reward", 0).coerceAtLeast(0),
                it.optBoolean("claimed"), key == "weeklyTasks")
        } }
    }
    private fun taskArray(items: List<FeatureTask>) = JSONArray().apply { items.forEach { t ->
        put(JSONObject().put("id",t.id).put("title",t.title).put("target",t.target).put("progress",t.progress).put("reward",t.reward).put("claimed",t.claimed))
    } }
    private fun dayKey() = LocalDate.now().toString()
    private fun weekKey(): String {
        val d = LocalDate.now()
        val wf = WeekFields.of(Locale.getDefault())
        return "${d.get(wf.weekBasedYear())}-W${d.get(wf.weekOfWeekBasedYear())}"
    }
    private fun freshTasks(weekly: Boolean): List<FeatureTask> {
        val defs = if (weekly) listOf(
            Triple("levels","Пройди 7 уровней",7 to 180),
            Triple("bonus_words","Найди 20 бонусных слов",20 to 120),
            Triple("words","Открой 45 слов",45 to 150)
        ) else when (Math.floorMod(LocalDate.now().toEpochDay().toInt(),3)) {
            0 -> listOf(Triple("bonus_words","Найди 3 бонусных слова",3 to 5),Triple("levels","Пройди 1 уровень",1 to 5),Triple("combo","Собери 3 слова подряд",3 to 5))
            1 -> listOf(Triple("words","Найди 8 слов",8 to 8),Triple("no_hints","Пройди уровень без подсказок",1 to 8),Triple("bonus_words","Найди 5 бонусных слов",5 to 8))
            else -> listOf(Triple("levels","Пройди 2 уровня",2 to 8),Triple("combo","Собери 5 слов подряд",5 to 8),Triple("no_hints","Пройди 2 уровня без подсказок",2 to 10))
        }
        return defs.mapIndexed { i, item -> FeatureTask(item.first+"|"+i,item.second,item.third.first,0,item.third.second,false,weekly) }
    }
    fun ensure(state: GameState): GameState {
        val j = read(state)
        var changed = false
        if (j.optString("dailyKey") != dayKey()) {
            j.put("dailyKey",dayKey()); j.put("dailyTasks",taskArray(freshTasks(false))); j.put("dailyBonusClaimed",false); changed = true
        }
        if (j.optString("weeklyKey") != weekKey()) {
            j.put("weeklyKey",weekKey()); j.put("weeklyTasks",taskArray(freshTasks(true))); j.put("weeklyBonusClaimed",false); changed = true
        }
        if (!j.has("ownedTitles")) { j.put("ownedTitles",JSONArray(listOf("starter"))); changed = true }
        if (!j.has("selectedTitle")) { j.put("selectedTitle","starter"); changed = true }
        if (j.optString("selectedTitle") == "novice") { j.put("selectedTitle","starter"); changed = true }
        if (!j.has("winterSnowOwned")) { j.put("winterSnowOwned",false); j.put("winterSnowEnabled",false); changed = true }
        if (!j.has("rouletteSpins")) { j.put("rouletteSpins",0); changed = true }
        return if (changed) write(state,j) else state
    }
    fun getTasks(state: GameState, weekly: Boolean): List<FeatureTask> {
        val s = ensure(state); val j = read(s)
        return tasks(j, if (weekly) "weeklyTasks" else "dailyTasks")
    }
    fun progress(state: GameState, kind: String, amount: Int = 1): GameState {
        var s = ensure(state); val j = read(s)
        for (weekly in listOf(false,true)) {
            val key = if (weekly) "weeklyTasks" else "dailyTasks"
            val list = tasks(j,key).map { t ->
                if (t.id.substringBefore("|") == kind && !t.claimed) t.copy(progress=(if (kind == "combo") maxOf(t.progress,amount) else t.progress+amount).coerceAtMost(t.target)) else t
            }
            j.put(key,taskArray(list))
            val paid = list.filter { !it.claimed && it.progress >= it.target }
            if (paid.isNotEmpty()) {
                val claimed = list.map { if (!it.claimed && it.progress >= it.target) it.copy(claimed=true) else it }
                j.put(key,taskArray(claimed))
                val reward = paid.sumOf { it.reward }
                s = s.copy(coins=s.coins+reward,totalCoinsEarned=s.totalCoinsEarned+reward)
            }
            if (list.isNotEmpty() && list.all { it.progress >= it.target || it.claimed } && !j.optBoolean(if (weekly) "weeklyBonusClaimed" else "dailyBonusClaimed")) {
                val bonus = if (weekly) 100 else 10
                s = s.copy(coins=s.coins+bonus,totalCoinsEarned=s.totalCoinsEarned+bonus)
                j.put(if (weekly) "weeklyBonusClaimed" else "dailyBonusClaimed",true)
            }
        }
        return write(s,j)
    }
    private fun dailyRewardInfo(state: GameState): Pair<Boolean,Int> {
        if (state.lastDailyClaim <= 0L) return true to 1
        val last = java.time.Instant.ofEpochMilli(state.lastDailyClaim).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val today = LocalDate.now()
        val days = java.time.temporal.ChronoUnit.DAYS.between(last,today).toInt()
        return when { days <= 0 -> false to ((state.dailyStreak % 7)+1); days == 1 -> true to ((state.dailyStreak % 7)+1); else -> true to 1 }
    }
    fun claimDaily(state: GameState): Pair<GameState,String> {
        val info = dailyRewardInfo(state)
        if (!info.first) return state to "Ежедневная награда уже получена"
        val lastDate = if (state.lastDailyClaim > 0L) java.time.Instant.ofEpochMilli(state.lastDailyClaim).atZone(java.time.ZoneId.systemDefault()).toLocalDate() else null
        val streak = if (lastDate != null && java.time.temporal.ChronoUnit.DAYS.between(lastDate,LocalDate.now()) == 1L) state.dailyStreak+1 else 1
        val rewardDay = ((streak-1)%30)+1
        val rewards = listOf(8 to 0,11 to 0,0 to 1,17 to 0,20 to 0,23 to 0,50 to 3,29 to 0,32 to 0,0 to 2,38 to 0,41 to 0,44 to 0,100 to 4,50 to 0,53 to 0,0 to 1,59 to 0,62 to 0,65 to 0,150 to 5,71 to 0,74 to 0,0 to 2,80 to 0,83 to 0,86 to 0,89 to 0,92 to 0,300 to 8)
        val (coins,hints) = rewards[(rewardDay-1).coerceIn(0,29)]
        val next = state.copy(coins=state.coins+coins,totalCoinsEarned=state.totalCoinsEarned+coins,hints=state.hints+hints,
            lastDailyClaim=System.currentTimeMillis(),dailyStreak=streak,totalDailyClaims=state.totalDailyClaims+1)
        return next to "Получено: +$coins монет и +$hints подсказки"
    }
    fun spinDetailed(state: GameState, multiplier: Int = 1): RouletteOutcome {
        val spins = multiplier.coerceIn(1, 10)
        val cost = spins * 10
        if (state.coins < cost) return RouletteOutcome(state, spins, 0, 0, cost, "Для вращения нужно $cost монет")
        val j = read(state)
        var hints = 0
        var reveals = 0
        repeat(spins) {
            val amount = Random.nextInt(1,4)
            if (Random.nextBoolean()) reveals += amount else hints += amount
        }
        val next = state.copy(coins = state.coins - cost, hints = state.hints + hints, revealHints = state.revealHints + reveals)
        j.put("rouletteSpins", j.optInt("rouletteSpins") + spins)
        j.put("rouletteActions", j.optInt("rouletteActions") + 1)
        val parts = mutableListOf<String>()
        if (hints > 0) parts += "+$hints подсказки"
        if (reveals > 0) parts += "+$reveals полных открытия"
        val message = "Рулетка ×$spins: " + parts.joinToString(" · ")
        return RouletteOutcome(write(next,j), spins, hints, reveals, cost, message)
    }
    fun spin(state: GameState, multiplier: Int = 1): Pair<GameState,String> {
        val result = spinDetailed(state, multiplier)
        return result.state to result.message
    }
    fun buyWinterSnow(state: GameState): Pair<GameState,String> {
        val j=read(state)
        if (j.optBoolean("winterSnowOwned")) return state to "Эффект уже куплен"
        if (state.coins<500) return state to "Не хватает 500 монет"
        j.put("winterSnowOwned",true).put("winterSnowEnabled",true)
        return write(state.copy(coins=state.coins-500),j) to "Снегопад куплен и включён!"
    }
    fun toggleSnow(state: GameState): GameState {
        val j=read(state); if (!j.optBoolean("winterSnowOwned")) return state
        j.put("winterSnowEnabled",!j.optBoolean("winterSnowEnabled"))
        return write(state,j)
    }
    fun snowEnabled(state: GameState)=read(state).optBoolean("winterSnowEnabled")
    fun snowOwned(state: GameState)=read(state).optBoolean("winterSnowOwned")
    fun rouletteCount(state: GameState)=read(state).optInt("rouletteSpins")
    fun titles(state: GameState): List<Pair<String,String>> {
        val j=read(state)
        val owned=j.optJSONArray("ownedEventItems") ?: JSONArray()
        val legacy=(0 until owned.length()).map { owned.optString(it) }.toSet()
        val selected=selectedTitle(state)
        val all=listOf(
            "starter" to "🌱 Новичок",
            "collector" to "📚 Коллекционер",
            "master" to "👑 Мастер слов",
            "streak7" to "🔥 Постоянный",
            "bonus100" to "⭐ Звёздный охотник",
            "gold10" to "🥇 Золотой искатель",
            "spin25" to "🎰 Фортуна",
            "title_birthday" to "🎈 Именинник",
            "title_star" to "🎁 Подарочная легенда"
        )
        return all.filter { (id,_) -> when(id) {
            "starter" -> state.totalWords>=1
            "collector" -> state.bookFoundWords.size>=50
            "master" -> state.totalLevels>=25
            "streak7" -> state.streak>=7
            "bonus100" -> state.totalBonus>=100
            "gold10" -> state.totalGoldenFound>=10
            "spin25" -> rouletteCount(state)>=25
            "title_birthday","title_star" -> id in legacy
            else -> false
        } || id==selected }
    }
    fun selectedTitle(state: GameState)=read(state).optString("selectedTitle","")
    fun selectTitle(state: GameState,id:String):GameState {
        if (id.isNotBlank() && titles(state).none { it.first==id }) return state
        val j=read(state); j.put("selectedTitle",id); return write(state,j)
    }
    fun legacyEventItems(state:GameState):List<String> {
        val a=read(state).optJSONArray("ownedEventItems") ?: JSONArray()
        return (0 until a.length()).map { a.optString(it) }
    }
    fun selectedEventItems(state:GameState):Set<String> {
        val a=read(state).optJSONArray("selectedEventItems") ?: JSONArray()
        return (0 until a.length()).map { a.optString(it) }.toSet()
    }
    fun toggleEventItem(state:GameState,id:String):GameState {
        if (id !in legacyEventItems(state)) return state
        val j=read(state); val set=selectedEventItems(state).toMutableSet()
        if (!set.add(id)) set.remove(id)
        j.put("selectedEventItems",JSONArray(set)); return write(state,j)
    }
    fun achievementIds(state: GameState): Set<String> {
        val spins = read(state).optInt("rouletteActions",rouletteCount(state))
        return buildSet {
            if (state.totalCoinsEarned >= 50) add("coins_50")
            if (state.totalCoinsEarned >= 200) add("coins_200")
            if (state.totalCoinsEarned >= 500) add("coins_500")
            if (state.totalCoinsEarned >= 2000) add("coins_2000")
            if (state.streak >= 3) add("streak_3")
            if (state.streak >= 7) add("streak_7")
            if (state.streak >= 14) add("streak_14")
            if (spins >= 10) add("spin_10")
            if (spins >= 50) add("spin_50")
            if (spins >= 100) add("spin_100")
            if (state.maxCombo >= 10) add("combo_10")
            if (state.totalGoldenFound >= 5) add("golden_5")
            if (state.totalGoldenFound >= 20) add("golden_20")
            if (state.totalLevels >= 50) add("levels_50")
            if (state.totalLevels >= 75) add("level_75")
            if (state.totalLevels >= 100) add("level_100")
            if (state.totalBonus >= 100) add("bonus_100")
            if (state.totalBonus >= 250) add("bonus_250")
            if (state.totalWords >= 1000) add("words_1000")
            if (state.totalWords >= 2000) add("words_2000")
            if (state.totalRevealsUsed >= 10) add("reveal_10")
            if (state.totalRevealsUsed >= 50) add("reveal_50")
            if (state.totalDailyClaims >= 7) add("daily_7")
        }
    }

    fun importBrowserFields(state: GameState, raw: String): GameState {
        val source=runCatching { JSONObject(raw) }.getOrNull() ?: return ensure(state)
        val j=read(ensure(state))
        val owned=source.optJSONArray("ownedTitles") ?: source.optJSONArray("titles")
        if (owned!=null) j.put("ownedTitles",owned)
        val selected=source.optString("selectedTitle",source.optString("activeTitle",""))
        if (selected.isNotBlank()) j.put("selectedTitle",if (selected=="novice") "starter" else selected)
        j.put("winterSnowOwned",source.optBoolean("winterSnowOwned",j.optBoolean("winterSnowOwned")))
        j.put("winterSnowEnabled",source.optBoolean("winterSnowEnabled",j.optBoolean("winterSnowEnabled")))
        // Preserve browser-only settings and in-progress hint timer even before their native UI is ported.
        val browserSettings = j.optJSONObject("browserSettings") ?: JSONObject()
        listOf("girlyMode","optimizationMode","crosswordSkin","hintTimerEnd","hintTimerLeft",
            "totalRouletteSpins","totalSpinsCount","totalRevealsUsed","maxCombo","eventCurrency").forEach { key ->
            if (source.has(key)) browserSettings.put(key, source.opt(key))
        }
        source.optJSONObject("activeLevel")?.opt("currentTheme")?.let { browserSettings.put("activeLevelTheme", it) }
        j.put("browserSettings", browserSettings)
        source.optJSONArray("ownedEventItems")?.let { j.put("ownedEventItems",it) }
        source.optJSONArray("selectedEventItems")?.let { j.put("selectedEventItems",it) }
        j.put("petsCollectionRewardClaimed",source.optBoolean("petsCollectionRewardClaimed",false))
        j.put("framesCollectionRewardClaimed",source.optBoolean("framesCollectionRewardClaimed",false))
        source.optJSONArray("worldQuestsClaimed")?.let { j.put("worldQuestsClaimed",it) }
        j.put("rouletteSpins",source.optInt("totalRouletteSpins",j.optInt("rouletteSpins")))
        j.put("rouletteActions",source.optInt("totalSpinsCount",j.optInt("rouletteActions")) )
        source.optString("crosswordSkin","").takeIf { it.isNotBlank() }?.let { j.put("crosswordSkin",it) }
        j.put("eventCurrency",source.optInt("eventCurrency",j.optInt("eventCurrency")))
        val mission=source.optJSONObject("dailyMissions")
        if (mission!=null) {
            j.put("browserDailyMissions",mission)
            val oldList=mission.optJSONArray("list")
            if (oldList!=null) {
                val converted=JSONArray()
                for (i in 0 until oldList.length()) {
                    val item=oldList.optJSONObject(i) ?: continue
                    converted.put(JSONObject().put("id",item.optString("type")+"|"+i)
                        .put("title",item.optString("title")).put("target",item.optInt("target",1))
                        .put("progress",item.optInt("progress",0)).put("reward",item.optInt("rewardCoins",0))
                        .put("claimed",item.optBoolean("claimed")))
                }
                j.put("dailyTasks",converted)
                j.put("dailyKey",mission.optString("date",dayKey()))
                j.put("dailyBonusClaimed",mission.optBoolean("bonusClaimed",false))
            }
        }
        return write(state,j)
    }
}

@Composable
fun WinterShopScreen(game: GameState, onUpdate:(GameState)->Unit, notify:(String)->Unit, onBack:()->Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal=18.dp),
        contentPadding=PaddingValues(top=20.dp,bottom=28.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)
    ) {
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
            Text(
                if(GameFeatures.snowOwned(game)) "Снегопад уже принадлежит тебе. Его можно включать и выключать."
                else "Добавляет зимний снегопад на экран завершения уровня.",
                color=Color(0xFFAAA6C9),fontSize=11.sp
            )
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                if (GameFeatures.snowOwned(game)) Text("КУПЛЕНО", color = Color(0xFFFFD477), fontWeight = FontWeight.Black) else Row(verticalAlignment = Alignment.CenterVertically) { CoinIcon(Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("500", color = Color(0xFFFFD477), fontWeight = FontWeight.Black) }
                if(GameFeatures.snowOwned(game)) {
                    Switch(checked=GameFeatures.snowEnabled(game),onCheckedChange={onUpdate(GameFeatures.toggleSnow(game))})
                } else {
                    Button(
                        onClick={val (s,msg)=GameFeatures.buyWinterSnow(game);onUpdate(s);notify(msg)},
                        enabled=game.coins>=500
                    ) { Text("Купить") }
                }
            }
        } }
        item {
            Text("Сезонные предметы, купленные ранее, остаются в сохранении. Их включение доступно в разделе «События».",
                color=Color(0xFFAAA6C9),fontSize=10.sp)
        }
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
        item { FeaturePanel("ЕЖЕДНЕВНАЯ НАГРАДА", "Серия: ${game.dailyStreak} дней") {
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
                            WheelPrizeLabel("1–3\nПОДСКАЗКИ", Modifier.align(Alignment.TopCenter).offset(y = 23.dp))
                            WheelPrizeLabel("1–3\nОТКРЫТИЯ", Modifier.align(Alignment.CenterEnd).offset(x = (-7).dp, y = (-58).dp))
                            WheelPrizeLabel("1–3\nПОДСКАЗКИ", Modifier.align(Alignment.BottomEnd).offset(x = (-12).dp, y = (-28).dp))
                            WheelPrizeLabel("1–3\nОТКРЫТИЯ", Modifier.align(Alignment.BottomCenter).offset(y = (-8).dp))
                            WheelPrizeLabel("1–3\nПОДСКАЗКИ", Modifier.align(Alignment.BottomStart).offset(x = 12.dp, y = (-28).dp))
                            WheelPrizeLabel("1–3\nОТКРЫТИЯ", Modifier.align(Alignment.CenterStart).offset(x = 7.dp, y = (-58).dp))
                            WheelPrizeLabel("1–3\nПОДСКАЗКИ", Modifier.align(Alignment.TopStart).offset(x = 14.dp, y = 31.dp))
                            WheelPrizeLabel("1–3\nОТКРЫТИЯ", Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = 31.dp))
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
private fun WheelPrizeLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = Color.White, fontSize = 6.sp, lineHeight = 7.sp, fontWeight = FontWeight.Black, textAlign = androidx.compose.ui.text.style.TextAlign.Center, letterSpacing = .25.sp)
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
    val phase by transition.animateFloat(initialValue=0f,targetValue=1f,animationSpec=infiniteRepeatable(animation=tween(4200),repeatMode=RepeatMode.Restart),label="snowPhase")
    Canvas(modifier) {
        repeat(24) { i ->
            val x = ((i * 43f + kotlin.math.sin(((phase * 6.28318f) + i).toDouble()).toFloat() * 18f) % size.width).coerceIn(2f,size.width-2f)
            val y = ((i * size.height / 24f + phase * size.height) % size.height)
            val radius = 1.5f + (i % 3) * .8f
            drawCircle(Color.White.copy(alpha=.45f + (i%4)*.12f),radius,Offset(x,y))
            drawLine(Color.White.copy(alpha=.35f),Offset(x-radius*2,y),Offset(x+radius*2,y),.8f)
            drawLine(Color.White.copy(alpha=.35f),Offset(x,y-radius*2),Offset(x,y+radius*2),.8f)
        }
    }
}
