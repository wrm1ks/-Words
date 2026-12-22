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
    val savedMainJson: String = "", val featureStateJson: String = "", val soundEnabled: Boolean = true, val vibrationEnabled: Boolean = true, val tutorialSeen: Boolean = false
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
