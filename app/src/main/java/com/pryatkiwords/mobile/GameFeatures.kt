package com.pryatkiwords.mobile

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.random.Random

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
            Triple("bonus","Найди 20 бонусных слов",20 to 120),
            Triple("words","Открой 45 слов",45 to 150)
        ) else listOf(
            Triple("levels","Пройди 2 уровня",2 to 45),
            Triple("bonus","Найди 5 бонусных слов",5 to 30),
            Triple("words","Открой 12 слов",12 to 35)
        )
        return defs.map { (id,title,pair) -> FeatureTask(id,title,pair.first,0,pair.second,false,weekly) }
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
        if (!j.has("ownedTitles")) { j.put("ownedTitles",JSONArray(listOf("novice"))); changed = true }
        if (!j.has("selectedTitle")) { j.put("selectedTitle","novice"); changed = true }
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
                if (t.id == kind && !t.claimed) t.copy(progress=(t.progress+amount).coerceAtMost(t.target)) else t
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
                val bonus = if (weekly) 100 else 25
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
        val (coins,hints) = when (info.second) {
            1 -> 40 to 1; 2 -> 55 to 1; 3 -> 70 to 2; 4 -> 85 to 2; 5 -> 100 to 2
            6 -> 130 to 3; else -> 180 to 3
        }
        val next = state.copy(coins=state.coins+coins,totalCoinsEarned=state.totalCoinsEarned+coins,hints=state.hints+hints,
            lastDailyClaim=System.currentTimeMillis(),dailyStreak=if (info.second == 1 && state.dailyStreak > 0) 1 else info.second,totalDailyClaims=state.totalDailyClaims+1)
        return next to "Получено: +$coins монет и +$hints подсказки"
    }
    fun spin(state: GameState): Pair<GameState,String> {
        val cost = 50
        if (state.coins < cost) return state to "Для вращения нужно 50 монет"
        val j = read(state)
        val roll = Random.nextInt(100)
        val next = when {
            roll < 45 -> state.copy(coins=state.coins-cost+Random.nextInt(20,61))
            roll < 75 -> state.copy(coins=state.coins-cost,hints=state.hints+Random.nextInt(1,3))
            roll < 92 -> state.copy(coins=state.coins-cost,revealHints=state.revealHints+1)
            else -> {
                val petId = listOf("fox","cat","owl","panda","penguin","turtle").firstOrNull { it !in state.ownedPets }
                if (petId != null) state.copy(coins=state.coins-cost,ownedPets=state.ownedPets+petId)
                else state.copy(coins=state.coins-cost+120)
            }
        }
        j.put("rouletteSpins",j.optInt("rouletteSpins")+1)
        val message = when { roll < 45 -> "Монеты выпали на рулетке!"; roll < 75 -> "Подсказки получены!"; roll < 92 -> "Получена открывающая подсказка!"; else -> if (next.ownedPets.size>state.ownedPets.size) "Новый питомец в коллекции!" else "Дубликат обменян на 120 монет" }
        return write(next,j) to message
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
        val j=read(state); val owned=j.optJSONArray("ownedTitles") ?: JSONArray(listOf("novice"))
        val ids=(0 until owned.length()).map { owned.optString(it) }.toSet()
        val all=listOf("novice" to "Новичок","wordsmith" to "Словесный мастер","explorer" to "Исследователь","collector" to "Коллекционер","winter" to "Повелитель зимы")
        return all.filter { it.first in ids || when(it.first) { "wordsmith" -> state.totalWords>=100; "explorer" -> state.totalLevels>=25; "collector" -> state.ownedPets.size>=8; "winter" -> snowOwned(state); else -> true } }
    }
    fun selectedTitle(state: GameState)=read(state).optString("selectedTitle","novice")
    fun selectTitle(state: GameState,id:String):GameState {
        if (titles(state).none { it.first==id }) return state
        val j=read(state); j.put("selectedTitle",id); val a=j.optJSONArray("ownedTitles") ?: JSONArray()
        if ((0 until a.length()).none { a.optString(it)==id }) a.put(id)
        j.put("ownedTitles",a); return write(state,j)
    }
    fun importBrowserFields(state: GameState, raw: String): GameState {
        val source=runCatching { JSONObject(raw) }.getOrNull() ?: return ensure(state)
        val j=read(ensure(state))
        val owned=source.optJSONArray("ownedTitles") ?: source.optJSONArray("titles")
        if (owned!=null) j.put("ownedTitles",owned)
        val selected=source.optString("selectedTitle",source.optString("activeTitle",""))
        if (selected.isNotBlank()) j.put("selectedTitle",selected)
        j.put("winterSnowOwned",source.optBoolean("winterSnowOwned",j.optBoolean("winterSnowOwned")))
        j.put("winterSnowEnabled",source.optBoolean("winterSnowEnabled",j.optBoolean("winterSnowEnabled")))
        j.put("rouletteSpins",source.optInt("totalSpinsCount",source.optInt("totalRouletteSpins",j.optInt("rouletteSpins"))))
        val mission=source.optJSONObject("dailyMissions")
        if (mission!=null) j.put("browserDailyMissions",mission)
        return write(state,j)
    }
}

@Composable
fun FeatureHubScreen(game: GameState, onUpdate:(GameState)->Unit, notify:(String)->Unit, onBack:()->Unit) {
    var weekly by remember { mutableStateOf(false) }
    var selectedTitle by remember(game.featureStateJson) { mutableStateOf(GameFeatures.selectedTitle(game)) }
    val tasks=GameFeatures.getTasks(game,weekly)
    val todayClaimed=game.lastDailyClaim>0 && java.time.Instant.ofEpochMilli(game.lastDailyClaim).atZone(java.time.ZoneId.systemDefault()).toLocalDate()==LocalDate.now()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),contentPadding=PaddingValues(top=20.dp,bottom=28.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("СОБЫТИЯ И НАГРАДЫ",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Black); Text("Задания, рулетка, титулы и зимний магазин",color=Color(0xFFAAA6C9),fontSize=11.sp) }; TextButton(onClick=onBack){Text("Назад")} } }
        item { FeaturePanel("🎁 ЕЖЕДНЕВНАЯ НАГРАДА","Серия: ${game.dailyStreak} дней") {
            Button(onClick={ val (s,msg)=GameFeatures.claimDaily(game); onUpdate(s); notify(msg) },enabled=!todayClaimed){Text(if(todayClaimed) "Получено сегодня" else "Забрать награду")}
        } }
        item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            FilterChip(selected=!weekly,onClick={weekly=false},label={Text("Ежедневные")})
            FilterChip(selected=weekly,onClick={weekly=true},label={Text("Еженедельные")})
        } }
        items(tasks,key={ (if(it.weekly)"w_" else "d_")+it.id }) { task ->
            FeaturePanel(if(task.weekly)"📅 НЕДЕЛЯ" else "⚡ СЕГОДНЯ",task.title) {
                LinearProgressIndicator(progress={task.progress.toFloat()/task.target},modifier=Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Text("${task.progress.coerceAtMost(task.target)} / ${task.target}",color=Color(0xFFAAA6C9),fontSize=11.sp)
                    Text("+${task.reward} 🪙",color=Color(0xFFFFD477),fontWeight=FontWeight.Bold)
                }
                if(task.claimed || task.progress>=task.target) Text("✓ Выполнено",color=Color(0xFF63E4E8),fontSize=11.sp)
            }
        }
        item { FeaturePanel("🎰 РУЛЕТКА","Вращений: ${GameFeatures.rouletteCount(game)} · Стоимость: 50 монет") {
            Text("Награда: монеты, подсказки, открывающие подсказки или питомец.",color=Color(0xFFAAA6C9),fontSize=11.sp)
            Button(onClick={val (s,msg)=GameFeatures.spin(game);onUpdate(s);notify(msg)},enabled=game.coins>=50){Text("Крутить за 50 🪙")}
        } }
        item { FeaturePanel("❄️ ЗИМНИЙ МАГАЗИН","Особый сезонный эффект") {
            Text(if(GameFeatures.snowOwned(game)) "Снегопад куплен" else "Снегопад на экране победы — 500 монет",color=Color(0xFFAAA6C9),fontSize=11.sp)
            Row(verticalAlignment=Alignment.CenterVertically) {
                Button(onClick={val (s,msg)=GameFeatures.buyWinterSnow(game);onUpdate(s);notify(msg)},enabled=!GameFeatures.snowOwned(game)&&game.coins>=500){Text("Купить · 500 🪙")}
                if(GameFeatures.snowOwned(game)) TextButton(onClick={onUpdate(GameFeatures.toggleSnow(game))}){Text(if(GameFeatures.snowEnabled(game))"Выключить" else "Включить")}
            }
        } }
        item { FeaturePanel("🏅 ТИТУЛЫ","Выбери отображаемое звание") {
            GameFeatures.titles(game).forEach { (id,name) ->
                Row(Modifier.fillMaxWidth().clickable { selectedTitle=id; onUpdate(GameFeatures.selectTitle(game,id)) }.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(name,color=Color.White,modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold)
                    RadioButton(selected=selectedTitle==id,onClick={selectedTitle=id;onUpdate(GameFeatures.selectTitle(game,id))})
                }
            }
        } }
        item { FeaturePanel("🌌 СЕЗОННЫЕ СОБЫТИЯ","Зимний сезон") {
            Text("Зимний эффект и сезонная витрина доступны в этом обновлении. Сезонные награды сохраняются в профиле.",color=Color(0xFFAAA6C9),fontSize=11.sp)
        } }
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
