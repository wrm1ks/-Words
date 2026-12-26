package com.pryatkiwords.mobile

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class WordLevel(val letters: List<String>, val words: List<String>, val bonus: List<String>)
data class Pet(val id: String, val emoji: String, val name: String, val desc: String)
data class Frame(val id: String, val name: String, val emoji: String, val color: String, val price: Int, val shopOnly: Boolean)
data class Achievement(val id: String, val icon: String, val title: String, val desc: String, val reward: Int)
data class PendingChest(val id: String, val kind: String, val earnedAt: Long = System.currentTimeMillis())

data class GameCatalog(
    val levels: List<WordLevel>,
    val pets: List<Pet>,
    val frames: List<Frame>,
    val achievements: List<Achievement>
) {
    companion object {
        fun load(context: Context): GameCatalog {
            val root = JSONObject(context.assets.open("catalog.json").bufferedReader().use { it.readText() })
            val levels = root.getJSONArray("levels").objects().map { o ->
                WordLevel(o.getJSONArray("letters").strings(), o.getJSONArray("words").strings(), o.optJSONArray("bonus")?.strings().orEmpty())
            }
            val pets = root.getJSONArray("pets").objects().map { Pet(it.getString("id"), it.getString("emoji"), it.getString("name"), it.getString("desc")) }
            val frames = root.getJSONArray("frames").objects().map {
                Frame(it.getString("id"), it.getString("name"), it.getString("emoji"), it.getString("color"), it.optInt("price", 1000), it.optBoolean("shopOnly", false))
            }
            val achievements = root.getJSONArray("achievements").objects().map {
                Achievement(it.getString("id"), it.optString("icon", "🏆"), it.optString("title"), it.optString("desc"), it.optInt("reward"))
            }
            return GameCatalog(levels, pets, frames, achievements)
        }
        private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
        private fun JSONArray.strings() = (0 until length()).map { getString(it) }
    }
}

data class GameState(
    val levelIndex: Int = 0,
    val coins: Int = 0,
    val hints: Int = 3,
    val xp: Int = 0,
    val found: Set<String> = emptySet(),
    val foundBonus: Set<String> = emptySet(),
    val totalWords: Int = 0,
    val totalBonus: Int = 0,
    val totalLevels: Int = 0,
    val totalCoinsEarned: Int = 0,
    val ownedPets: Set<String> = emptySet(),
    val petXp: Map<String, Int> = emptyMap(),
    val ownedFrames: Set<String> = emptySet(),
    val selectedPet: String = "",
    val selectedFrame: String = "",
    val achievements: Set<String> = emptySet(),
    val playerName: String = "Игрок",
    val levelCompleted: Boolean = false,
    val pendingChests: List<PendingChest> = emptyList(),
    val combo: Int = 0, val maxCombo: Int = 0,
    val uniqueBonusWords: Set<String> = emptySet(), val uniqueGoldenWords: Set<String> = emptySet(),
    val totalGoldenFound: Int = 0, val hintsUsedThisLevel: Boolean = false,
    val hintedCells: Set<String> = emptySet(), val revealHints: Int = 0, val totalRevealsUsed: Int = 0,
    val levelRewarded: Boolean = false, val goldenWord: String = "", val goldenFound: Boolean = false,
    val isGoldenLevel: Boolean = false, val goldenLevelIndex: Int = -1, val goldenLevelDate: String = "",
    val isSecretLevel: Boolean = false, val secretMilestone: Int = 0, val secretCompleted: Set<Int> = emptySet(),
    val activeLetters: List<String> = emptyList(), val activeWords: List<String> = emptyList(), val activeBonus: List<String> = emptyList(),
    val streak: Int = 0, val lastPlayedDate: String = "", val streakFreezes: Int = 1,
    val lastDailyClaim: Long = 0L, val dailyStreak: Int = 0, val totalDailyClaims: Int = 0,
    val completedLevelIds: Set<String> = emptySet(), val bookFoundWords: Set<String> = emptySet(),
    val worldQuestsClaimed: Set<String> = emptySet(), val petsCollectionRewardClaimed: Boolean = false, val framesCollectionRewardClaimed: Boolean = false,
    val savedMainJson: String = "", val featureStateJson: String = "", val soundEnabled: Boolean = true, val vibrationEnabled: Boolean = true, val tutorialSeen: Boolean = false,
    val uiThemeId: String = "default"
) {
    // XP cost grows by 25 for every new level. Existing lifetime XP is preserved.
    private fun levelProgress(): Triple<Int, Int, Int> {
        var remaining = xp.coerceAtLeast(0)
        var level = 1
        var required = 100
        while (remaining >= required && level < 100_000) {
            remaining -= required
            level += 1
            required += 25
        }
        return Triple(level, remaining, required)
    }
    val playerLevel: Int get() = levelProgress().first
    val levelXp: Int get() = levelProgress().second
    val levelXpRequired: Int get() = levelProgress().third
}

data class TurnResult(val state: GameState, val kind: String, val message: String, val reward: Int = 0)

object GameEngine {
    fun petLevel(state: GameState, petId: String): Int =
        ((state.petXp[petId] ?: 0) / 100 + 1).coerceIn(1, 10)

    fun petXpProgress(state: GameState, petId: String): Int =
        if (petLevel(state, petId) >= 10) 100 else (state.petXp[petId] ?: 0).coerceAtLeast(0) % 100

    private fun addPetXp(state: GameState, amount: Int): Map<String, Int> {
        if (state.selectedPet.isBlank() || state.selectedPet !in state.ownedPets) return state.petXp
        return state.petXp + (state.selectedPet to ((state.petXp[state.selectedPet] ?: 0) + amount).coerceAtMost(900))
    }

    fun submit(catalog: GameCatalog, state: GameState, raw: String): TurnResult {
        val word = raw.trim().uppercase(java.util.Locale("ru"))
        if (state.levelCompleted) return TurnResult(state, "info", "Уровень уже пройден")
        if (word.length < 2) return TurnResult(state, "error", "Слишком короткое слово")
        if (word in state.found || word in state.foundBonus) return TurnResult(state, "error", "Это слово уже найдено")
        val level = GameEngineAdvanced.currentLevel(catalog, state) ?: return TurnResult(state, "error", "Все уровни пройдены!")
        if (!canBuild(word, level.letters)) return TurnResult(state, "error", "В слове нет нужных букв")
        return when {
            word in level.words -> {
                val found = state.found + word
                val completed = found.size >= level.words.size
                val next = state.copy(
                    found = found, totalWords = state.totalWords + 1, xp = state.xp + 10,
                    petXp = addPetXp(state, 10), levelCompleted = completed,
                    combo = state.combo + 1, maxCombo = maxOf(state.maxCombo, state.combo + 1),
                    bookFoundWords = state.bookFoundWords + word,
                    achievements = state.achievements + unlocked(state.totalWords + 1, state.totalLevels, state.totalBonus)
                )
                val rewarded = applyAchievementRewards(catalog, state, next)
                if (completed) {
                    GameEngineAdvanced.completeLevel(catalog, rewarded, java.time.LocalDate.now().toString())
                } else {
                    TurnResult(rewarded, "correct", "Отлично! +10 XP")
                }
            }
            word in level.bonus -> {
                // Keep the browser version's fixed bonus table; pet level does not scale coin bonuses.
                val petBonus = state.ownedPets.fold(0) { total, petId ->
                    total + when (petId) {
                        "fox", "owl", "robot", "hamster" -> 1
                        "axolotl", "panda", "kitsune", "starwhale", "cloudcat", "snowfox" -> 2
                        "phoenix" -> 3
                        else -> 0
                    }
                }
                val petXpBonus = state.ownedPets.fold(0) { total, petId ->
                    total + if (petId in setOf("dragon", "unicorn", "crystaldeer")) 2 else 0
                }
                val titleBonus = if (GameFeatures.selectedTitle(state) == "snowmaiden") 2 else 0
                val golden = word == GameEngineAdvanced.currentGoldenWord(catalog, state)
                val base = if (golden) 15 else 3
                val coins = kotlin.math.round(base * GameEngineAdvanced.comboMultiplier(state.combo) * (if (state.isGoldenLevel) 3.0 else 1.0)).toInt() + petBonus + titleBonus
                val next = state.copy(
                    foundBonus = state.foundBonus + word, coins = state.coins + coins,
                    xp = state.xp + (if (golden) 20 else 5) + petXpBonus, petXp = addPetXp(state, 5),
                    totalBonus = state.totalBonus + if (word !in state.uniqueBonusWords) 1 else 0,
                    totalCoinsEarned = state.totalCoinsEarned + coins,
                    uniqueBonusWords = state.uniqueBonusWords + word,
                    uniqueGoldenWords = if (golden) state.uniqueGoldenWords + word else state.uniqueGoldenWords,
                    totalGoldenFound = state.totalGoldenFound + if (golden && word !in state.uniqueGoldenWords) 1 else 0,
                    goldenFound = state.goldenFound || golden, bookFoundWords = state.bookFoundWords + word,
                    combo = state.combo + 1, maxCombo = maxOf(state.maxCombo, state.combo + 1),
                    achievements = state.achievements + unlocked(state.totalWords, state.totalLevels, state.totalBonus + 1)
                )
                val rewarded = applyAchievementRewards(catalog, state, next)
                TurnResult(rewarded, if (golden) "golden" else "bonus", if (golden) "Золотое слово! +$coins монет" else "Бонусное слово! +$coins монет", coins)
            }
            else -> {
                val available = (level.words + level.bonus).distinct()
                val longer = available.any { candidate -> candidate != word && candidate.startsWith(word) && candidate !in state.found && candidate !in state.foundBonus }
                val shorter = available.any { candidate -> candidate != word && word.startsWith(candidate) && candidate !in state.found && candidate !in state.foundBonus }
                when {
                    longer -> TurnResult(state, "almost", "Хм, попробуй длиннее")
                    shorter -> TurnResult(state, "almost", "Уже почти!")
                    else -> TurnResult(state, "error", "Такого слова нет в задании")
                }
            }
        }
    }

    fun useHint(catalog: GameCatalog, state: GameState): TurnResult {
        val level = GameEngineAdvanced.currentLevel(catalog, state) ?: return TurnResult(state, "error", "Нет доступных уровней")
        val nextWord = level.words.firstOrNull { it !in state.found } ?: return TurnResult(state, "info", "Все слова уже открыты")
        val next = if (state.hints > 0) state.copy(hints = state.hints - 1) else if (state.coins >= 5) state.copy(coins = state.coins - 5) else return TurnResult(state, "error", "Нужны подсказки или 5 монет")
        return TurnResult(next, "hint", "Попробуй слово: $nextWord")
    }

    fun nextLevel(catalog: GameCatalog, state: GameState): GameState =
        GameEngineAdvanced.advanceAfterCompletion(catalog, state)

    internal fun applyAchievementRewards(catalog: GameCatalog, previous: GameState, candidate: GameState): GameState {
        val earned = candidate.achievements + unlocked(candidate.totalWords, candidate.totalLevels, candidate.totalBonus) + GameFeatures.achievementIds(candidate) + (if (!candidate.hintsUsedThisLevel && candidate.levelCompleted) setOf("no_hints") else emptySet())
        val newlyEarned = earned - previous.achievements
        if (newlyEarned.isEmpty()) return candidate.copy(achievements = earned)
        val reward = catalog.achievements.filter { it.id in newlyEarned }.sumOf { it.reward.coerceAtLeast(0) }
        return candidate.copy(
            achievements = earned,
            coins = candidate.coins + reward,
            totalCoinsEarned = candidate.totalCoinsEarned + reward
        )
    }

    fun openChest(catalog: GameCatalog, state: GameState, chestId: String): TurnResult {
        val chest = state.pendingChests.firstOrNull { it.id == chestId } ?: return TurnResult(state, "error", "Этот сундук уже открыт")
        var next = state.copy(pendingChests = state.pendingChests.filterNot { it.id == chestId })
        val coins: Int
        val hints: Int
        var message: String
        var bonusCoins = 0
        var petBonusCoins = 0
        when (chest.kind) {
            "gold" -> { coins = kotlin.random.Random.nextInt(100, 201); hints = kotlin.random.Random.nextInt(1, 3); message = "Золотой сундук: +$coins монет и +$hints подсказки" }
            "secret" -> {
                coins = kotlin.random.Random.nextInt(350, 601); hints = 0
                val frame = catalog.frames.firstOrNull { !it.shopOnly && it.id !in state.ownedFrames }
                if (frame != null) { next = next.copy(ownedFrames = next.ownedFrames + frame.id); message = "Секретный сундук: +$coins монет и рамка «${frame.name}»" }
                else { bonusCoins = 150; message = "Секретный сундук: +${coins + bonusCoins} монет · все рамки собраны" }
                if (kotlin.random.Random.nextFloat() < .65f) {
                    val pet = catalog.pets.firstOrNull { it.id !in next.ownedPets }
                    if (pet != null) { next = next.copy(ownedPets = next.ownedPets + pet.id); message += " · питомец ${pet.name}" }
                    else { petBonusCoins = 100; message += " · +100 монет за повторную находку" }
                }
            }
            else -> { coins = kotlin.random.Random.nextInt(35, 81); hints = if (kotlin.random.Random.nextFloat() < .35f) 1 else 0; message = "Сундук: +$coins монет" + if (hints > 0) " и +1 подсказка" else "" }
        }
        val total = coins + bonusCoins + petBonusCoins
        next = next.copy(coins = next.coins + total, hints = next.hints + hints, totalCoinsEarned = next.totalCoinsEarned + total)
        return TurnResult(next, "chest", message, total)
    }
    fun canBuild(word: String, letters: List<String>): Boolean {
        val pool = letters.groupingBy { it }.eachCount().toMutableMap()
        for (c in word.map { it.toString() }) {
            val count = pool[c] ?: 0
            if (count <= 0) return false
            pool[c] = count - 1
        }
        return true
    }

    private fun unlocked(words: Int, levels: Int, bonus: Int): Set<String> = buildSet {
        if (words >= 1) add("first_word")
        if (words >= 10) add("words_10")
        if (words >= 50) add("words_50")
        if (words >= 200) add("words_200")
        if (words >= 500) add("words_500")
        if (levels >= 1) add("level_1")
        if (levels >= 5) add("level_5")
        if (levels >= 10) add("level_10")
        if (levels >= 25) add("level_25")
        if (bonus >= 10) add("bonus_10")
        if (bonus >= 50) add("bonus_50")
    }
}

object GameStorage {
    private const val PREFS = "pryatki_words_native"
    private const val KEY = "game_state_v1"

    fun load(context: Context): GameState {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return GameState()
        return runCatching { fromJson(JSONObject(raw)) }.getOrDefault(GameState())
    }

    fun save(context: Context, state: GameState) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, toJson(state).toString()).apply()
    }

    fun export(state: GameState): String = toJson(state).toString(2)

    fun snapshot(state: GameState): String = toJson(state.copy(savedMainJson = "")).toString()

    fun restoreSnapshot(raw: String): GameState = fromJson(JSONObject(raw))

    fun importSave(context: Context, raw: String, catalog: GameCatalog): GameState {
        val json = JSONObject(raw)
        val state = fromJson(json).let { candidate ->
            val idx = candidate.levelIndex.coerceIn(0, catalog.levels.lastIndex)
            val level = catalog.levels[idx]
            val active = json.optJSONObject("activeLevel")
            val activeLetters = active?.optJSONArray("letters")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty()
            val activeWords = active?.optJSONArray("words")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty()
            val activeBonus = active?.optJSONArray("bonus")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty()
            val validWords = activeWords.ifEmpty { level.words }
            val validBonus = activeBonus.ifEmpty { level.bonus }
            val validPetIds = catalog.pets.map { it.id }.toSet()
            val validFrameIds = catalog.frames.map { it.id }.toSet()
            val ownedPets = candidate.ownedPets.intersect(validPetIds)
            val ownedFrames = candidate.ownedFrames.intersect(validFrameIds)
            candidate.copy(
                levelIndex = idx,
                activeLetters = activeLetters.ifEmpty { candidate.activeLetters },
                activeWords = activeWords.ifEmpty { candidate.activeWords },
                activeBonus = activeBonus.ifEmpty { candidate.activeBonus },
                goldenWord = active?.optString("goldenWord",candidate.goldenWord) ?: candidate.goldenWord,
                goldenFound = active?.optBoolean("goldenFound",candidate.goldenFound) ?: candidate.goldenFound,
                found = candidate.found.intersect(validWords.toSet()),
                foundBonus = candidate.foundBonus.intersect(validBonus.toSet()),
                ownedPets = ownedPets,
                petXp = candidate.petXp.filterKeys { key -> key in validPetIds }.mapValues { it.value.coerceIn(0, 900) },
                ownedFrames = ownedFrames,
                selectedPet = candidate.selectedPet.takeIf { it in ownedPets }.orEmpty(),
                selectedFrame = candidate.selectedFrame.takeIf { it in ownedFrames }.orEmpty()
            )
        }
        val normalizedSavedMain = state.savedMainJson.takeIf { it.isNotBlank() }?.let { savedRaw ->
            runCatching {
                val legacy = JSONObject(savedRaw)
                if (legacy.has("letters") || legacy.has("words") || legacy.has("bonus")) {
                    JSONObject(legacy.toString()).apply {
                        put("activeLetters", legacy.optJSONArray("letters") ?: JSONArray())
                        put("activeWords", legacy.optJSONArray("words") ?: JSONArray())
                        put("activeBonus", legacy.optJSONArray("bonus") ?: JSONArray())
                        put("currentThemeJson", legacy.optJSONObject("savedTheme")?.toString() ?: legacy.optString("savedTheme", ""))
                        put("levelCompleted", false)
                    }.toString()
                } else savedRaw
            }.getOrDefault(savedRaw)
        }.orEmpty()
        val stateWithSnapshot = state.copy(savedMainJson = normalizedSavedMain)
        val migrated = GameFeatures.importBrowserFields(stateWithSnapshot, raw)
        save(context, migrated)
        return migrated
    }

    private fun toJson(s: GameState) = JSONObject().apply {
        put("version", 1); put("levelIndex", s.levelIndex); put("coins", s.coins); put("hints", s.hints); put("playerXP", s.xp)
        put("found", JSONArray(s.found.toList())); put("foundBonus", JSONArray(s.foundBonus.toList()))
        put("totalWordsFound", s.totalWords); put("totalBonusWords", s.totalBonus); put("totalLevelsCompleted", s.totalLevels)
        put("totalCoinsEarned", s.totalCoinsEarned); put("ownedPets", JSONArray(s.ownedPets.toList()))
        put("petXp", JSONObject().apply { s.petXp.forEach { (id, value) -> put(id, value.coerceIn(0, 900)) } })
        put("ownedFrames", JSONArray(s.ownedFrames.toList()))
        put("selectedPet", s.selectedPet); put("selectedFrame", s.selectedFrame); put("achievements", JSONArray(s.achievements.toList()))
        put("playerName", s.playerName); put("levelCompleted", s.levelCompleted)
        put("pendingChests", JSONArray().apply { s.pendingChests.forEach { chest -> put(JSONObject().apply { put("id", chest.id); put("kind", chest.kind); put("earnedAt", chest.earnedAt) }) } })
        put("engineVersion",2); put("combo",s.combo); put("maxCombo",s.maxCombo)
        put("uniqueBonusWords",JSONArray(s.uniqueBonusWords)); put("uniqueGoldenWords",JSONArray(s.uniqueGoldenWords))
        put("totalGoldenFound",s.totalGoldenFound); put("hintsUsedThisLevel",s.hintsUsedThisLevel); put("hintedCells",JSONArray(s.hintedCells))
        put("revealHints",s.revealHints); put("totalRevealsUsed",s.totalRevealsUsed); put("levelRewarded",s.levelRewarded)
        put("goldenWord",s.goldenWord); put("goldenFound",s.goldenFound); put("isGoldenLevel",s.isGoldenLevel)
        put("goldenLevelIndex",s.goldenLevelIndex); put("goldenLevelDate",s.goldenLevelDate); put("isSecretLevel",s.isSecretLevel)
        put("secretMilestone",s.secretMilestone); put("secretCompleted",JSONArray(s.secretCompleted))
        put("activeLetters",JSONArray(s.activeLetters)); put("activeWords",JSONArray(s.activeWords)); put("activeBonus",JSONArray(s.activeBonus))
        put("streak",s.streak); put("lastPlayedDate",s.lastPlayedDate); put("streakFreezes",s.streakFreezes)
        put("lastDailyClaim",s.lastDailyClaim); put("dailyStreak",s.dailyStreak); put("totalDailyClaims",s.totalDailyClaims)
        put("completedLevelIds",JSONArray(s.completedLevelIds)); put("bookFoundWords",JSONArray(s.bookFoundWords))
        put("worldQuestsClaimed",JSONArray(s.worldQuestsClaimed)); put("petsCollectionRewardClaimed",s.petsCollectionRewardClaimed); put("framesCollectionRewardClaimed",s.framesCollectionRewardClaimed)
        put("savedMainJson",s.savedMainJson); put("featureStateJson",s.featureStateJson); put("soundEnabled",s.soundEnabled); put("vibrationEnabled",s.vibrationEnabled); put("tutorialSeen",s.tutorialSeen); put("uiThemeId",s.uiThemeId)
    }

    private fun fromJson(o: JSONObject): GameState {
        fun set(key: String) = o.optJSONArray(key)?.let { a -> (0 until a.length()).mapNotNull { a.optString(it).takeIf(String::isNotBlank) }.toSet() } ?: emptySet()
        return GameState(
            levelIndex = o.optInt("levelIndex", 0).coerceAtLeast(0),
            coins = o.optInt("coins", 0).coerceAtLeast(0),
            hints = o.optInt("hints", 3).coerceAtLeast(0),
            xp = o.optInt("playerXP", o.optInt("xp", 0)).coerceAtLeast(0),
            found = set("found"),
            foundBonus = set("foundBonus"),
            totalWords = o.optInt("totalWordsFound", 0).coerceAtLeast(0),
            totalBonus = o.optInt("totalBonusWords", 0).coerceAtLeast(0),
            totalLevels = o.optInt("totalLevelsCompleted", 0).coerceAtLeast(0),
            totalCoinsEarned = o.optInt("totalCoinsEarned", 0).coerceAtLeast(0),
            ownedPets = set("ownedPets"),
            petXp = o.optJSONObject("petXp")?.let { xp ->
                xp.keys().asSequence().associateWith { key -> xp.optInt(key, 0).coerceIn(0, 900) }
            } ?: emptyMap(),
            ownedFrames = set("ownedFrames"),
            selectedPet = o.optString("selectedPet", ""),
            selectedFrame = o.optString("selectedFrame", ""),
            achievements = set("achievements"),
            playerName = o.optString("playerName", "Игрок").ifBlank { "Игрок" },
            levelCompleted = o.optBoolean("levelCompleted", false),
            pendingChests = o.optJSONArray("pendingChests")?.let { a -> (0 until a.length()).mapNotNull { i -> a.optJSONObject(i)?.let { chest -> val id = chest.optString("id"); val kind = chest.optString("kind", "silver"); if (id.isBlank() || kind !in setOf("silver", "gold", "secret")) null else PendingChest(id, kind, chest.optLong("earnedAt", 0L)) } } } ?: emptyList(),
            combo=o.optInt("combo",0).coerceAtLeast(0), maxCombo=o.optInt("maxCombo",0).coerceAtLeast(0),
            uniqueBonusWords=set("uniqueBonusWords"), uniqueGoldenWords=set("uniqueGoldenWords"),
            totalGoldenFound=o.optInt("totalGoldenFound",0).coerceAtLeast(0), hintsUsedThisLevel=o.optBoolean("hintsUsedThisLevel",false),
            hintedCells=set("hintedCells"), revealHints=o.optInt("revealHints",0).coerceAtLeast(0), totalRevealsUsed=o.optInt("totalRevealsUsed",0).coerceAtLeast(0),
            levelRewarded=o.optBoolean("levelRewarded",false), goldenWord=o.optString("goldenWord",""), goldenFound=o.optBoolean("goldenFound",false),
            isGoldenLevel=o.optBoolean("isGoldenLevel",false), goldenLevelIndex=o.optInt("goldenLevelIndex",-1), goldenLevelDate=o.optString("goldenLevelDate",""),
            isSecretLevel=o.optBoolean("isSecretLevel",false), secretMilestone=o.optInt("secretMilestone",0).coerceAtLeast(0),
            secretCompleted=o.optJSONArray("secretCompleted")?.let { a -> (0 until a.length()).map { a.optInt(it) }.toSet() } ?: emptySet(),
            activeLetters=o.optJSONArray("activeLetters")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList(),
            activeWords=o.optJSONArray("activeWords")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList(),
            activeBonus=o.optJSONArray("activeBonus")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList(),
            streak=o.optInt("streak",0).coerceAtLeast(0), lastPlayedDate=o.optString("lastPlayedDate",""), streakFreezes=o.optInt("streakFreezes",1).coerceIn(0,2),
            lastDailyClaim=o.optLong("lastDailyClaim",0L), dailyStreak=o.optInt("dailyStreak",0).coerceAtLeast(0), totalDailyClaims=o.optInt("totalDailyClaims",0).coerceAtLeast(0),
            completedLevelIds=set("completedLevelIds"), bookFoundWords=set("bookFoundWords"), worldQuestsClaimed=set("worldQuestsClaimed"),
            petsCollectionRewardClaimed=o.optBoolean("petsCollectionRewardClaimed",false), framesCollectionRewardClaimed=o.optBoolean("framesCollectionRewardClaimed",false), savedMainJson=if (o.has("savedMainJson")) o.optString("savedMainJson","") else o.optJSONObject("_savedMain")?.toString().orEmpty(), featureStateJson=o.optString("featureStateJson",""),
            soundEnabled=o.optBoolean("soundEnabled",true), vibrationEnabled=o.optBoolean("vibrationEnabled",true), tutorialSeen=o.optBoolean("tutorialSeen",false),
            uiThemeId=o.optString("uiThemeId","default").takeIf { it in setOf("default","colosseum","greatwall","petra","machu","chichen","taj","christ","savanna","night","jungle","desert","space","ocean","autumn","volcano","aurora","rainbow","pyramids","eiffel","liberty","bigben","windmill","lighthouse") } ?: "default"
        )
    }
}


data class CrosswordPlacement(val word: String, val row: Int, val col: Int, val vertical: Boolean)
data class CrosswordLayoutData(
    val cells: Map<Pair<Int, Int>, String>,
    val placements: List<CrosswordPlacement>,
    val minRow: Int,
    val minCol: Int,
    val rows: Int,
    val cols: Int
)

/** Port of the browser game's crossword placement algorithm. */
object CrosswordBuilder {
    fun build(words: List<String>): CrosswordLayoutData {
        val cells = linkedMapOf<Pair<Int, Int>, String>()
        val placements = mutableListOf<CrosswordPlacement>()
        fun fits(word: String, row: Int, col: Int, vertical: Boolean): Int {
            val dr = if (vertical) 1 else 0
            val dc = if (vertical) 0 else 1
            if (cells.containsKey((row - dr) to (col - dc))) return -1
            if (cells.containsKey((row + dr * word.length) to (col + dc * word.length))) return -1
            var crossings = 0
            for (i in word.indices) {
                val r = row + dr * i
                val c = col + dc * i
                val existing = cells[r to c]
                if (existing != null) {
                    if (existing != word[i].toString()) return -1
                    crossings++
                } else if (if (vertical) (cells.containsKey(r to c - 1) || cells.containsKey(r to c + 1))
                    else (cells.containsKey((r - 1) to c) || cells.containsKey((r + 1) to c))) return -1
            }
            return crossings
        }
        fun place(word: String, row: Int, col: Int, vertical: Boolean) {
            val dr = if (vertical) 1 else 0
            val dc = if (vertical) 0 else 1
            word.forEachIndexed { i, ch -> cells[(row + dr * i) to (col + dc * i)] = ch.toString() }
            placements += CrosswordPlacement(word, row, col, vertical)
        }
        val sorted = words.distinct().sortedByDescending { it.length }
        if (sorted.isEmpty()) return CrosswordLayoutData(emptyMap(), emptyList(), 0, 0, 1, 1)
        place(sorted.first(), 0, 0, false)
        for (word in sorted.drop(1)) {
            var best: Triple<Int, Int, Boolean>? = null
            loop@ for (p in placements) {
                val pDr = if (p.vertical) 1 else 0
                val pDc = if (p.vertical) 0 else 1
                val vertical = !p.vertical
                val nDr = if (vertical) 1 else 0
                val nDc = if (vertical) 0 else 1
                for (i in p.word.indices) {
                    val r = p.row + pDr * i
                    val c = p.col + pDc * i
                    for (j in word.indices) {
                        if (word[j] != p.word[i]) continue
                        val sr = r - nDr * j
                        val sc = c - nDc * j
                        if (fits(word, sr, sc, vertical) > 0) {
                            best = Triple(sr, sc, vertical)
                            break@loop
                        }
                    }
                }
            }
            if (best == null) {
                val candidates = mutableListOf<Triple<Int, Int, Boolean>>()
                for (r in -16..16) for (c in -16..16) for (vertical in listOf(false, true)) {
                    if (fits(word, r, c, vertical) >= 0) candidates += Triple(r, c, vertical)
                }
                best = candidates.minByOrNull { it.first * it.first + it.second * it.second }
            }
            best?.let { place(word, it.first, it.second, it.third) }
        }
        val minR = cells.keys.minOfOrNull { it.first } ?: 0
        val maxR = cells.keys.maxOfOrNull { it.first } ?: 0
        val minC = cells.keys.minOfOrNull { it.second } ?: 0
        val maxC = cells.keys.maxOfOrNull { it.second } ?: 0
        return CrosswordLayoutData(cells, placements, minR, minC, maxR - minR + 1, maxC - minC + 1)
    }
}
