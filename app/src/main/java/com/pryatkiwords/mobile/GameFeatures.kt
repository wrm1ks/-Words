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

data class RewardDisplay(val amount: String, val label: String, val type: String, val itemId: String = "")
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
                        "coin" -> CoinIcon(Modifier.size(38.dp))
                        "hint" -> HintIcon(Modifier.size(38.dp))
                        "frame" -> FrameArtwork(reward.itemId.ifBlank { "newyear_classic" }, Modifier.size(46.dp), size = 46.dp)
                        "pet" -> PetArtwork(reward.itemId.ifBlank { "snowfox" }, Modifier.size(46.dp), size = 46.dp)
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

data class FeatureTask(val id: String, val title: String, val target: Int, val progress: Int, val reward: Int, val claimed: Boolean, val weekly: Boolean)
data class DailyReward(val day: Int, val coins: Int, val hints: Int, val icon: String)
data class DailyCalendarStatus(val canClaim: Boolean, val nextDay: Int, val streak: Int, val claimedDay: Int?)

object GameFeatures {
    val dailyRewards = listOf(DailyReward(1,8,0,"◈"), DailyReward(2,11,0,"◈"), DailyReward(3,0,1,"💡"), DailyReward(4,17,0,"◈"), DailyReward(5,20,0,"◈"), DailyReward(6,23,0,"◈"), DailyReward(7,50,3,"🎁"), DailyReward(8,29,0,"◈"), DailyReward(9,32,0,"◈"), DailyReward(10,0,2,"💡"), DailyReward(11,38,0,"◈"), DailyReward(12,41,0,"◈"), DailyReward(13,44,0,"◈"), DailyReward(14,100,4,"🎁"), DailyReward(15,50,0,"◈"), DailyReward(16,53,0,"◈"), DailyReward(17,0,1,"💡"), DailyReward(18,59,0,"◈"), DailyReward(19,62,0,"◈"), DailyReward(20,65,0,"◈"), DailyReward(21,150,5,"🎁"), DailyReward(22,71,0,"◈"), DailyReward(23,74,0,"◈"), DailyReward(24,0,2,"💡"), DailyReward(25,80,0,"◈"), DailyReward(26,83,0,"◈"), DailyReward(27,86,0,"◈"), DailyReward(28,89,0,"◈"), DailyReward(29,92,0,"◈"), DailyReward(30,300,8,"👑"))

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
        if (!j.has("winterSnowMode")) { j.put("winterSnowMode", if (j.optBoolean("winterSnowEnabled")) "always" else "off"); changed = true }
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
        val reward = dailyRewards[(rewardDay-1).coerceIn(0,29)]
        val coins = reward.coins
        val hints = reward.hints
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
    // Event currency is persisted inside featureStateJson to preserve existing save compatibility.
    fun newYearCandies(state: GameState): Int = read(state).optInt("newYearCandies",0).coerceAtLeast(0)
    fun addNewYearCandies(state: GameState,amount:Int):GameState {
        if(amount<=0)return state
        val j=read(state);j.put("newYearCandies",newYearCandies(state)+amount);return write(state,j)
    }
    fun lastLevelCandyReward(state: GameState): Int =
        read(state).optInt("lastLevelCandyReward", 0).coerceAtLeast(0)
    fun setLastLevelCandyReward(state: GameState, amount: Int): GameState {
        val j = read(state)
        j.put("lastLevelCandyReward", amount.coerceAtLeast(0))
        return write(state, j)
    }
    fun openNewYearChest(state:GameState):Pair<GameState,List<RewardDisplay>> {
        val current=newYearCandies(state)
        if(current<30)return state to listOf(RewardDisplay("Нужно 30","Не хватает ${30-current} леденцов","empty"))
        val j=read(state);j.put("newYearCandies",current-30)
        var next=write(state,j)
        val reward=when(Random.nextInt(20)) {
            in 0..7 -> RewardDisplay("Пусто","В сундуке не оказалось награды","empty")
            in 8..10 -> if("snowfox" in state.ownedPets){next=next.copy(coins=next.coins+100,totalCoinsEarned=next.totalCoinsEarned+100);RewardDisplay("+100 монет","Компенсация за повторного питомца","coin")}else{next=next.copy(ownedPets=next.ownedPets+"snowfox");RewardDisplay("НОВЫЙ ПИТОМЕЦ","Снежок — снежный лисёнок","pet","snowfox")}
            in 11..13 -> if("gingerpenguin" in state.ownedPets){next=next.copy(coins=next.coins+100,totalCoinsEarned=next.totalCoinsEarned+100);RewardDisplay("+100 монет","Компенсация за повторного питомца","coin")}else{next=next.copy(ownedPets=next.ownedPets+"gingerpenguin");RewardDisplay("НОВЫЙ ПИТОМЕЦ","Плюш — праздничный пингвин","pet","gingerpenguin")}
            in 14..16 -> if("newyear_classic" in state.ownedFrames){next=next.copy(coins=next.coins+80,totalCoinsEarned=next.totalCoinsEarned+80);RewardDisplay("+80 монет","Компенсация за повторную рамку","coin")}else{next=next.copy(ownedFrames=next.ownedFrames+"newyear_classic");RewardDisplay("НОВАЯ РАМКА","Праздничная — красно-золотая классика","frame","newyear_classic")}
            else -> if("newyear_aurora" in state.ownedFrames){next=next.copy(coins=next.coins+80,totalCoinsEarned=next.totalCoinsEarned+80);RewardDisplay("+80 монет","Компенсация за повторную рамку","coin")}else{next=next.copy(ownedFrames=next.ownedFrames+"newyear_aurora");RewardDisplay("СУПЕРРАМКА","Полярное сияние — анимированные частицы и свечение","frame","newyear_aurora")}
        }
        return next to listOf(reward)
    }

    fun buyWinterSnow(state: GameState): Pair<GameState,String> {
        val j=read(state)
        if (j.optBoolean("winterSnowOwned")) return state to "Эффект уже куплен"
        if (state.coins<500) return state to "Не хватает 500 монет"
        j.put("winterSnowOwned",true).put("winterSnowEnabled",false)
        return write(state.copy(coins=state.coins-500),j) to "Снегопад куплен и включён!"
    }
    fun toggleSnow(state: GameState): GameState =
        setSnowMode(state, if (snowMode(state) == "off") "always" else "off")
    fun snowMode(state: GameState): String {
        if (!snowOwned(state)) return "off"
        val j = read(state)
        return when (j.optString("winterSnowMode", if (j.optBoolean("winterSnowEnabled")) "always" else "off")) {
            "victory", "gameplay", "always" -> j.optString("winterSnowMode")
            else -> "off"
        }
    }
    fun setSnowMode(state: GameState, mode: String): GameState {
        if (!snowOwned(state)) return state
        val safeMode = mode.takeIf { it in setOf("off", "victory", "gameplay", "always") } ?: "off"
        val j = read(state)
        j.put("winterSnowMode", safeMode)
        j.put("winterSnowEnabled", safeMode != "off")
        return write(state, j)
    }
    fun girlyEnabled(state: GameState): Boolean = read(state).optJSONObject("browserSettings")?.optBoolean("girlyMode", false) ?: false
    fun setGirlyEnabled(state: GameState, enabled: Boolean): GameState {
        val j = read(state); val settings = j.optJSONObject("browserSettings") ?: JSONObject()
        settings.put("girlyMode", enabled); j.put("browserSettings", settings); return write(state, j)
    }
    fun dailyCalendarStatus(state: GameState): DailyCalendarStatus {
        if (state.lastDailyClaim <= 0L) return DailyCalendarStatus(true, 1, 1, null)
        val last = java.time.Instant.ofEpochMilli(state.lastDailyClaim).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val days = java.time.temporal.ChronoUnit.DAYS.between(last, LocalDate.now()).toInt()
        return when {
            days <= 0 -> { val next = (state.dailyStreak % 30) + 1; DailyCalendarStatus(false, next, state.dailyStreak, if (next == 1) 30 else next - 1) }
            days == 1 -> DailyCalendarStatus(true, (state.dailyStreak % 30) + 1, state.dailyStreak + 1, null)
            else -> DailyCalendarStatus(true, 1, 1, null)
        }
    }
    fun snowEnabled(state: GameState)=snowMode(state) != "off"
    fun snowOwned(state: GameState)=read(state).optBoolean("winterSnowOwned")
    fun rouletteCount(state: GameState)=read(state).optInt("rouletteSpins")
    fun titles(state: GameState): List<Pair<String,String>> {
        val j=read(state)
        val owned=j.optJSONArray("ownedEventItems") ?: JSONArray()
        val legacy=(0 until owned.length()).map { owned.optString(it) }.toSet()
        val ownedTitlesArray=j.optJSONArray("ownedTitles") ?: JSONArray()
        val granted=(0 until ownedTitlesArray.length()).map { ownedTitlesArray.optString(it) }.toSet()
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
            "title_star" to "🎁 Подарочная легенда",
            "snowmaiden" to "❄️ Снегурочка"
        )
        return all.filter { (id,_) -> id in granted || when(id) {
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
    fun grantAllTitles(state: GameState): GameState {
        val ids = listOf("starter","collector","master","streak7","bonus100","gold10","spin25","title_birthday","title_star","snowmaiden")
        val j = read(state)
        j.put("ownedTitles", JSONArray(ids))
        val legacy = (j.optJSONArray("ownedEventItems")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList()).toMutableSet()
        legacy.add("title_birthday")
        legacy.add("title_star")
        j.put("ownedEventItems", JSONArray(legacy))
        if (j.optString("selectedTitle").isBlank()) j.put("selectedTitle","starter")
        return write(state,j)
    }
    fun selectedTitle(state: GameState)=read(state).optString("selectedTitle","")
    fun ownsSnowMaidenTitle(state: GameState): Boolean {
        val a = read(state).optJSONArray("ownedTitles") ?: JSONArray()
        return (0 until a.length()).any { a.optString(it) == "snowmaiden" }
    }
    fun buySnowMaidenTitle(state: GameState): GameState {
        if (ownsSnowMaidenTitle(state)) return state
        val j = read(state)
        val candies = j.optInt("newYearCandies", 0).coerceAtLeast(0)
        if (candies < 150) return state
        j.put("newYearCandies", candies - 150)
        val owned = j.optJSONArray("ownedTitles") ?: JSONArray()
        val ids = (0 until owned.length()).map { owned.optString(it) }.toMutableSet()
        ids.add("snowmaiden")
        j.put("ownedTitles", JSONArray(ids))
        return write(state, j)
    }
    fun buyGarlandTheme(state: GameState): Pair<GameState, String> {
        val j = read(state)
        if (j.optBoolean("garlandThemeOwned")) return state to "Гирлянды уже куплены"
        val candies = newYearCandies(state)
        if (candies < 30) return state to "Не хватает ${30 - candies} леденцов"
        j.put("newYearCandies", candies - 30)
        j.put("garlandThemeOwned", true)
        j.put("garlandThemeEnabled", true)
        return write(state, j) to "Новогодние гирлянды куплены и включены!"
    }
    fun garlandThemeOwned(state: GameState): Boolean = read(state).optBoolean("garlandThemeOwned")
    fun garlandThemeEnabled(state: GameState): Boolean =
        garlandThemeOwned(state) && read(state).optBoolean("garlandThemeEnabled", true)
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
                    Column(
                        modifier = Modifier.padding(vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        if (reward.coins > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                CoinIcon(Modifier.size(13.dp))
                                Text("+${reward.coins}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        if (reward.hints > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                HintIcon(Modifier.size(13.dp))
                                Text("+${reward.hints}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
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
        item { FeaturePanel("❄️ ЗИМНЯЯ ЛАВКА","Сезонные предметы за леденцы") {
            val ownsTitle = GameFeatures.ownsSnowMaidenTitle(game)
            val ownsGarland = GameFeatures.garlandThemeOwned(game)
            FeaturePanel("❄️ ТИТУЛ «СНЕГУРОЧКА»", "Уникальное зимнее звание") {
                Text("Титул с собственным значком и бонусами. После покупки его можно выбрать в профиле.", color=Color(0xFFAAA6C9), fontSize=11.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween) {
                    if (ownsTitle) Text("КУПЛЕНО", color=Color(0xFFFFD477), fontWeight=FontWeight.Black)
                    else Row(verticalAlignment=Alignment.CenterVertically) { NewYearCandyIcon(Modifier.size(19.dp)); Spacer(Modifier.width(5.dp)); Text("150", color=Color(0xFFFFD477), fontWeight=FontWeight.Black) }
                    if (!ownsTitle) Button(onClick={ val purchased=GameFeatures.buySnowMaidenTitle(game); onUpdate(purchased); notify(if(GameFeatures.ownsSnowMaidenTitle(purchased)) "Титул «Снегурочка» куплен!" else "Нужно ещё ${(150-GameFeatures.newYearCandies(game)).coerceAtLeast(0)} леденцов") }, enabled=GameFeatures.newYearCandies(game)>=150) { Text("Купить") }
                }
            }
            FeaturePanel("🎄 НОВОГОДНИЕ ГИРЛЯНДЫ", "Украшение кнопок и меню") {
                Text("Цветные огоньки на кнопках, плитках и навигации. После покупки оформление включается автоматически.", color=Color(0xFFAAA6C9), fontSize=11.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween) {
                    if (ownsGarland) Text("КУПЛЕНО", color=Color(0xFFFFD477), fontWeight=FontWeight.Black)
                    else Row(verticalAlignment=Alignment.CenterVertically) { NewYearCandyIcon(Modifier.size(19.dp)); Spacer(Modifier.width(5.dp)); Text("30", color=Color(0xFFFFD477), fontWeight=FontWeight.Black) }
                    if (!ownsGarland) Button(onClick={ val (s,msg)=GameFeatures.buyGarlandTheme(game); onUpdate(s); notify(msg) }, enabled=GameFeatures.newYearCandies(game)>=30) { Text("Купить") }
                }
            }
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
fun NewYearCandyIcon(modifier:Modifier=Modifier) {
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
