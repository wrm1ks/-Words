package com.pryatkiwords.mobile

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.random.Random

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
    fun openNewYearChest(state:GameState):Pair<GameState,List<RewardDisplay>> {
        val current=newYearCandies(state)
        if(current<30)return state to listOf(RewardDisplay("Нужно 30","Не хватает ${30-current} леденцов","empty"))
        val j=read(state);j.put("newYearCandies",current-30)
        var next=write(state,j)
        val reward=when(Random.nextInt(20)) {
            in 0..7 -> RewardDisplay("Пусто","В сундуке не оказалось награды","empty")
            in 8..10 -> if("snowfox" in state.ownedPets){next=next.copy(coins=next.coins+100,totalCoinsEarned=next.totalCoinsEarned+100);RewardDisplay("+100 монет","Компенсация за повторного питомца","coin")}else{next=next.copy(ownedPets=next.ownedPets+"snowfox");RewardDisplay("НОВЫЙ ПИТОМЕЦ","Снежок — снежный лисёнок","pet")}
            in 11..13 -> if("gingerpenguin" in state.ownedPets){next=next.copy(coins=next.coins+100,totalCoinsEarned=next.totalCoinsEarned+100);RewardDisplay("+100 монет","Компенсация за повторного питомца","coin")}else{next=next.copy(ownedPets=next.ownedPets+"gingerpenguin");RewardDisplay("НОВЫЙ ПИТОМЕЦ","Плюш — праздничный пингвин","pet")}
            in 14..16 -> if("newyear_classic" in state.ownedFrames){next=next.copy(coins=next.coins+80,totalCoinsEarned=next.totalCoinsEarned+80);RewardDisplay("+80 монет","Компенсация за повторную рамку","coin")}else{next=next.copy(ownedFrames=next.ownedFrames+"newyear_classic");RewardDisplay("НОВАЯ РАМКА","Праздничная — красно-золотая классика","frame")}
            else -> if("newyear_aurora" in state.ownedFrames){next=next.copy(coins=next.coins+80,totalCoinsEarned=next.totalCoinsEarned+80);RewardDisplay("+80 монет","Компенсация за повторную рамку","coin")}else{next=next.copy(ownedFrames=next.ownedFrames+"newyear_aurora");RewardDisplay("СУПЕРРАМКА","Полярное сияние — анимированные частицы и свечение","frame")}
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
    fun toggleSnow(state: GameState): GameState {
        val j=read(state); if (!j.optBoolean("winterSnowOwned")) return state
        j.put("winterSnowEnabled",!j.optBoolean("winterSnowEnabled"))
        return write(state,j)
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
    fun snowEnabled(state: GameState)=read(state).optBoolean("winterSnowEnabled")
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
            "title_star" to "🎁 Подарочная легенда"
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
        val ids = listOf("starter","collector","master","streak7","bonus100","gold10","spin25","title_birthday","title_star")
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

