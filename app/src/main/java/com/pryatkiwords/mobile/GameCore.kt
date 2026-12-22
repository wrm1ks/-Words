package com.pryatkiwords.mobile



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
                val petBonus = when (state.selectedPet) {
                    "fox", "owl", "robot", "hamster" -> 1
                    "axolotl", "panda", "kitsune", "starwhale", "cloudcat" -> 2
                    "phoenix" -> 3
                    else -> 0
                }
                val petXpBonus = if (state.selectedPet in setOf("dragon", "unicorn", "crystaldeer")) 2 else 0
                val golden = word == GameEngineAdvanced.currentGoldenWord(catalog, state)
                val base = if (golden) 15 else 3
                val coins = kotlin.math.round(base * GameEngineAdvanced.comboMultiplier(state.combo) * (if (state.isGoldenLevel) 3.0 else 1.0)).toInt() + petBonus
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
            else -> TurnResult(state, "error", "Такого слова нет в задании")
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
