package com.pryatkiwords.mobile

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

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
        put("savedMainJson",s.savedMainJson); put("featureStateJson",s.featureStateJson); put("soundEnabled",s.soundEnabled); put("vibrationEnabled",s.vibrationEnabled); put("tutorialSeen",s.tutorialSeen)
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
            soundEnabled=o.optBoolean("soundEnabled",true), vibrationEnabled=o.optBoolean("vibrationEnabled",true), tutorialSeen=o.optBoolean("tutorialSeen",false)
        )
    }
}
