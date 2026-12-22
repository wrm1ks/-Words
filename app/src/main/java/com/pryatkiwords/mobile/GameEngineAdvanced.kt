package com.pryatkiwords.mobile

object GameEngineAdvanced {
    fun currentLevel(catalog: GameCatalog, state: GameState): WordLevel? =
        if (state.activeLetters.isNotEmpty() && state.activeWords.isNotEmpty()) {
            WordLevel(state.activeLetters, state.activeWords, state.activeBonus)
        } else {
            catalog.levels.getOrNull(state.levelIndex.coerceIn(0, (catalog.levels.size - 1).coerceAtLeast(0)))
        }

    fun currentGoldenWord(catalog: GameCatalog, state: GameState): String {
        val level = currentLevel(catalog, state) ?: return ""
        if (state.goldenWord in level.bonus) return state.goldenWord
        if (level.bonus.isEmpty()) return ""
        val sourceIndex = if (state.isGoldenLevel) state.goldenLevelIndex else {
            if (state.isSecretLevel || isSecretCompletionPending(state)) {
                state.savedMainJson.takeIf { it.isNotBlank() }?.let {
                    runCatching { GameStorage.restoreSnapshot(it).levelIndex }.getOrNull() ?: state.levelIndex
                } ?: state.levelIndex
            } else state.levelIndex
        }
        return level.bonus[(sourceIndex.coerceAtLeast(0) * 7 + 3) % level.bonus.size]
    }

    fun comboMultiplier(combo: Int): Double =
        when {
            combo >= 5 -> 2.0
            combo >= 3 -> 1.5
            else -> 1.0
        }

    fun streakBonus(state: GameState): Int =
        kotlin.math.round(9 * minOf(.5, state.streak.coerceAtLeast(0) * .05)).toInt()

    fun updateStreak(state: GameState, today: String): GameState {
        if (state.lastPlayedDate == today) return state
        val old = runCatching { java.time.LocalDate.parse(state.lastPlayedDate) }.getOrNull()
        val now = runCatching { java.time.LocalDate.parse(today) }.getOrNull() ?: return state
        val days = if (old != null) java.time.temporal.ChronoUnit.DAYS.between(old, now).toInt() else Int.MAX_VALUE
        var streak = state.streak
        var freezes = state.streakFreezes.coerceIn(0, 2)
        when {
            old == null -> streak = 1
            days == 1 -> {
                streak++
                if (streak % 7 == 0 && freezes < 2) freezes++
            }
            days == 2 && freezes > 0 -> {
                streak++
                freezes--
            }
            days > 1 || days < 0 -> streak = 1
        }
        return state.copy(streak = streak, streakFreezes = freezes, lastPlayedDate = today)
    }

    fun availableSecretMilestone(state: GameState): Int {
        val maxMilestone = (state.totalLevels.coerceAtLeast(0) / 5) * 5
        if (maxMilestone < 5) return 0
        for (milestone in 5..maxMilestone step 5) {
            if (milestone !in state.secretCompleted) return milestone
        }
        return 0
    }

    fun startGoldenLevel(
        catalog: GameCatalog,
        state: GameState,
        today: String,
        randomIndex: Int? = null
    ): TurnResult {
        if (catalog.levels.isEmpty()) return TurnResult(state, "error", "В каталоге пока нет уровней")
        if (state.goldenLevelDate == today) return TurnResult(state, "error", "Золотой уровень уже пройден сегодня")
        if (state.savedMainJson.isNotBlank() || state.isGoldenLevel || state.isSecretLevel) {
            return TurnResult(state, "error", "Сначала заверши текущее особое испытание")
        }

        val snapshot = state.copy(goldenWord = currentGoldenWord(catalog, state))
        // Early-game golden challenges stay beginner-friendly: short letter sets and a small word list.
        val easyCandidates = catalog.levels.indices.filter { candidate ->
            val level = playableLevel(catalog.levels[candidate])
            candidate < 15 && level.letters.size <= 6 && level.words.size <= 6 &&
                level.words.all { it.length <= 6 }
        }
        val candidates = easyCandidates.ifEmpty { catalog.levels.indices.toList() }
        var index = candidates[(randomIndex ?: kotlin.random.Random.nextInt(candidates.size))
            .mod(candidates.size)]
        if (index == state.levelIndex && candidates.size > 1) {
            index = candidates.firstOrNull { it != state.levelIndex } ?: index
        }

        val playable = playableLevel(catalog.levels[index])
        if (playable.words.isEmpty()) return TurnResult(state, "error", "Не удалось подготовить золотой уровень")
        val goldenWord = specialGoldenWord(playable, index)
        val next = state.copy(
            savedMainJson = GameStorage.snapshot(snapshot),
            isGoldenLevel = true,
            goldenLevelIndex = index,
            isSecretLevel = false,
            secretMilestone = 0,
            activeLetters = playable.letters,
            activeWords = playable.words,
            activeBonus = playable.bonus,
            found = emptySet(),
            foundBonus = emptySet(),
            hintedCells = emptySet(),
            levelCompleted = false,
            levelRewarded = false,
            hintsUsedThisLevel = false,
            goldenWord = goldenWord,
            goldenFound = false,
            combo = 0
        )
        return TurnResult(next, "started", "🏆 Золотой уровень открыт! Награда за прохождение ×3")
    }

    fun startSecretLevel(catalog: GameCatalog, state: GameState): TurnResult {
        if (catalog.levels.isEmpty()) return TurnResult(state, "error", "В каталоге пока нет уровней")
        if (state.savedMainJson.isNotBlank() || state.isGoldenLevel || state.isSecretLevel) {
            return TurnResult(state, "error", "Сначала заверши текущее особое испытание")
        }
        val milestone = availableSecretMilestone(state)
        if (milestone == 0) return TurnResult(state, "error", "Портал откроется после каждых пяти обычных уровней")
        val index = ((milestone * 13 + 7) % catalog.levels.size)
        val playable = playableLevel(catalog.levels[index])
        if (playable.words.isEmpty()) return TurnResult(state, "error", "Не удалось подготовить секретное испытание")

        val snapshot = state.copy(goldenWord = currentGoldenWord(catalog, state))
        val next = state.copy(
            savedMainJson = GameStorage.snapshot(snapshot),
            isGoldenLevel = false,
            goldenLevelIndex = -1,
            isSecretLevel = true,
            secretMilestone = milestone,
            activeLetters = playable.letters,
            activeWords = playable.words,
            activeBonus = playable.bonus,
            found = emptySet(),
            foundBonus = emptySet(),
            hintedCells = emptySet(),
            levelCompleted = false,
            levelRewarded = false,
            hintsUsedThisLevel = false,
            goldenWord = specialGoldenWord(playable, index),
            goldenFound = false,
            combo = 0
        )
        return TurnResult(next, "started", "🌀 Секретное испытание открыто!")
    }

    fun isSecretCompletionPending(state: GameState): Boolean =
        !state.isSecretLevel &&
            state.secretMilestone > 0 &&
            state.secretMilestone in state.secretCompleted &&
            state.savedMainJson.isNotBlank() &&
            state.levelCompleted

    fun completeLevel(catalog: GameCatalog, state: GameState, today: String): TurnResult {
        val level = currentLevel(catalog, state)
            ?: return TurnResult(state, "error", "Нет активного уровня")
        if (level.words.isEmpty() || !level.words.all { it in state.found }) {
            return TurnResult(state, "info", "Сначала найди все слова")
        }

        if (state.isSecretLevel) {
            val milestone = state.secretMilestone
            if (milestone <= 0) return TurnResult(state, "error", "Не удалось определить этап испытания")
            val alreadyCompleted = milestone in state.secretCompleted
            val chestId = "secret-$milestone"
            val hasChest = state.pendingChests.any { it.id == chestId }
            val next = state.copy(
                isSecretLevel = false,
                secretCompleted = state.secretCompleted + milestone,
                pendingChests = if (!alreadyCompleted && !hasChest) {
                    state.pendingChests + PendingChest(chestId, "secret")
                } else state.pendingChests,
                levelCompleted = true,
                combo = 0
            )
            return TurnResult(GameFeatures.setLastLevelCandyReward(next, 0), "secret_complete", "🌀 Секретное испытание пройдено! Секретный сундук ждёт тебя.")
        }

        if (state.isGoldenLevel) {
            if (state.goldenLevelDate == today && state.levelCompleted) {
                return TurnResult(state.copy(levelCompleted = true), "golden_complete", "Золотой уровень уже засчитан")
            }
            val reward = 9 * 3
            var next = state.copy(
                coins = state.coins + reward,
                totalCoinsEarned = state.totalCoinsEarned + reward,
                goldenLevelDate = today,
                levelCompleted = true,
                combo = 0,
                achievements = if (!state.hintsUsedThisLevel) state.achievements + "no_hints" else state.achievements
            )
            next = GameEngine.applyAchievementRewards(catalog, state, next)
            next = GameFeatures.setLastLevelCandyReward(next, 0)
            return TurnResult(next, "golden_complete", "🏆 Золотой уровень пройден! +$reward монет", reward)
        }

        if (state.levelRewarded) return TurnResult(state.copy(levelCompleted = true), "complete", "Уровень уже засчитан")
        val levelKey = "L${state.levelIndex}"
        val alreadyCompleted = levelKey in state.completedLevelIds
        val nextLevelCount = if (alreadyCompleted) state.totalLevels else state.totalLevels + 1
        // Exact browser checkWin() level-completion bonus table.
        val petLevelBonus = state.ownedPets.fold(0) { total, petId ->
            total + when (petId) {
                "cat", "axolotl", "turtle", "starwhale", "gingerpenguin" -> 2
                "penguin", "dolphin", "fox", "owl", "robot" -> 1
                "littlegriffin" -> 3
                else -> 0
            }
        }
        val titleLevelBonus = if (GameFeatures.selectedTitle(state) == "snowmaiden") 2 else 0
        val reward = 9 + streakBonus(state) + petLevelBonus + titleLevelBonus
        val candyReward = if (!alreadyCompleted) kotlin.random.Random.nextInt(5, 13) else 0
        val chestExists = state.pendingChests.any { it.id == levelKey }
        val chestKind = if (nextLevelCount > 0 && nextLevelCount % 5 == 0) "gold" else "silver"
        val cosmeticMilestone = !alreadyCompleted && nextLevelCount > 0 && nextLevelCount % 5 == 0
        val earnedPet = if (cosmeticMilestone) catalog.pets.firstOrNull { it.id !in state.ownedPets } else null
        val earnedFrame = if (cosmeticMilestone) catalog.frames.firstOrNull { it.id !in state.ownedFrames } else null
        var next = state.copy(
            coins = state.coins + reward,
            xp = state.xp + 25,
            totalCoinsEarned = state.totalCoinsEarned + reward,
            totalLevels = nextLevelCount,
            levelCompleted = true,
            levelRewarded = true,
            combo = 0,
            completedLevelIds = state.completedLevelIds + levelKey,
            ownedPets = if (earnedPet != null) state.ownedPets + earnedPet.id else state.ownedPets,
            ownedFrames = if (earnedFrame != null) state.ownedFrames + earnedFrame.id else state.ownedFrames,
            pendingChests = if (!alreadyCompleted && !chestExists) {
                state.pendingChests + PendingChest(levelKey, chestKind)
            } else state.pendingChests,
            achievements = if (!state.hintsUsedThisLevel) state.achievements + "no_hints" else state.achievements
        )
        next = GameFeatures.setLastLevelCandyReward(next, candyReward)
        if (candyReward > 0) next = GameFeatures.addNewYearCandies(next, candyReward)
        next = GameEngine.applyAchievementRewards(catalog, state, next)
        val cosmeticMessage = buildList {
            earnedPet?.let { add("🐾 питомец «${it.name}»") }
            earnedFrame?.let { add("🖼️ рамка «${it.name}»") }
        }.takeIf { it.isNotEmpty() }?.joinToString(" и ")?.let { " · Награда: $it" }.orEmpty()
        val candyMessage = if (candyReward > 0) " · +$candyReward леденцов" else ""
        return TurnResult(next, "complete", "Уровень пройден! +$reward монет и +25 XP$candyMessage$cosmeticMessage", reward)
    }

    fun cancelSpecialAndReturn(state: GameState): GameState {
        if (state.savedMainJson.isBlank()) {
            return state.copy(
                isGoldenLevel = false, goldenLevelIndex = -1,
                isSecretLevel = false, secretMilestone = 0,
                activeLetters = emptyList(), activeWords = emptyList(), activeBonus = emptyList()
            )
        }
        val snapshot = runCatching { GameStorage.restoreSnapshot(state.savedMainJson) }.getOrNull()
            ?: return state.copy(
                isGoldenLevel = false, goldenLevelIndex = -1,
                isSecretLevel = false, secretMilestone = 0,
                activeLetters = emptyList(), activeWords = emptyList(), activeBonus = emptyList(),
                savedMainJson = ""
            )
        return state.copy(
            levelIndex = snapshot.levelIndex,
            found = snapshot.found,
            foundBonus = snapshot.foundBonus,
            levelCompleted = snapshot.levelCompleted,
            levelRewarded = snapshot.levelRewarded,
            hintsUsedThisLevel = snapshot.hintsUsedThisLevel,
            hintedCells = snapshot.hintedCells,
            goldenWord = snapshot.goldenWord,
            goldenFound = snapshot.goldenFound,
            isGoldenLevel = false,
            goldenLevelIndex = -1,
            isSecretLevel = false,
            secretMilestone = 0,
            activeLetters = snapshot.activeLetters,
            activeWords = snapshot.activeWords,
            activeBonus = snapshot.activeBonus,
            combo = snapshot.combo,
            savedMainJson = ""
        )
    }

    fun finishSpecialAndReturn(state: GameState): TurnResult {
        val isGoldenFinished = state.isGoldenLevel && state.levelCompleted
        val isSecretFinished = isSecretCompletionPending(state)
        if (!isGoldenFinished && !isSecretFinished) {
            return TurnResult(state, "error", "Сначала заверши особое испытание")
        }
        val snapshot = runCatching { GameStorage.restoreSnapshot(state.savedMainJson) }.getOrNull()
            ?: return TurnResult(state, "error", "Не удалось восстановить сохранённый уровень")

        val restored = state.copy(
            levelIndex = snapshot.levelIndex,
            found = snapshot.found,
            foundBonus = snapshot.foundBonus,
            levelCompleted = snapshot.levelCompleted,
            levelRewarded = snapshot.levelRewarded,
            hintsUsedThisLevel = snapshot.hintsUsedThisLevel,
            hintedCells = snapshot.hintedCells,
            goldenWord = snapshot.goldenWord,
            goldenFound = snapshot.goldenFound,
            isGoldenLevel = snapshot.isGoldenLevel,
            goldenLevelIndex = snapshot.goldenLevelIndex,
            isSecretLevel = snapshot.isSecretLevel,
            secretMilestone = snapshot.secretMilestone,
            activeLetters = snapshot.activeLetters,
            activeWords = snapshot.activeWords,
            activeBonus = snapshot.activeBonus,
            combo = snapshot.combo,
            savedMainJson = ""
        )
        return TurnResult(restored, "returned", "Возвращаемся к твоему основному уровню")
    }

    fun advanceAfterCompletion(catalog: GameCatalog, state: GameState): GameState {
        if (!state.levelCompleted) return state
        if (state.isGoldenLevel || isSecretCompletionPending(state)) {
            return finishSpecialAndReturn(state).state
        }
        if (state.isSecretLevel || state.levelIndex >= catalog.levels.lastIndex) return state

        val nextIndex = state.levelIndex + 1
        val nextLevel = catalog.levels.getOrNull(nextIndex) ?: return state
        val nextGoldenWord = specialGoldenWord(playableLevel(nextLevel), nextIndex)
        return state.copy(
            levelIndex = nextIndex,
            found = emptySet(),
            foundBonus = emptySet(),
            levelCompleted = false,
            levelRewarded = false,
            hintsUsedThisLevel = false,
            hintedCells = emptySet(),
            goldenWord = nextGoldenWord,
            goldenFound = false,
            isGoldenLevel = false,
            goldenLevelIndex = -1,
            isSecretLevel = false,
            secretMilestone = 0,
            activeLetters = emptyList(),
            activeWords = emptyList(),
            activeBonus = emptyList(),
            savedMainJson = "",
            combo = 0
        )
    }

    private fun playableLevel(level: WordLevel): WordLevel {
        val layout = CrosswordBuilder.build(level.words)
        val placed = layout.placements.map { it.word }.toSet()
        val words = level.words.filter { it in placed }
        val bonus = level.bonus.filter { it !in words }
        return WordLevel(level.letters, words, bonus)
    }

    private fun specialGoldenWord(level: WordLevel, index: Int): String =
        if (level.bonus.isEmpty()) "" else level.bonus[(index * 7 + 3) % level.bonus.size]

    fun revealLetter(state: GameState, layout: CrosswordLayoutData): TurnResult {
        if (state.hints <= 0 && state.coins < 5) return TurnResult(state, "error", "Нужна подсказка или 5 монет")
        val candidates = layout.cells.keys
            .filter { key -> "${key.first},${key.second}" !in state.hintedCells }
            .filter { key ->
                val coveredByFound = layout.placements.any { placement ->
                    placement.word in state.found && (0 until placement.word.length).any { index ->
                        val row = placement.row + if (placement.vertical) index else 0
                        val col = placement.col + if (placement.vertical) 0 else index
                        row == key.first && col == key.second
                    }
                }
                !coveredByFound
            }
        val cell = candidates.firstOrNull() ?: return TurnResult(state, "info", "Все доступные буквы открыты")
        val key = "${cell.first},${cell.second}"
        val next = state.copy(
            hints = if (state.hints > 0) state.hints - 1 else state.hints,
            coins = if (state.hints > 0) state.coins else state.coins - 5,
            hintedCells = state.hintedCells + key,
            hintsUsedThisLevel = true,
            combo = 0
        )
        return TurnResult(next, "letter_hint", "Открыта буква: ${layout.cells[cell]}")
    }

    fun reveal(catalog: GameCatalog, state: GameState): TurnResult {
        val level = currentLevel(catalog, state) ?: return TurnResult(state, "error", "Нет уровня")
        val word = level.words.firstOrNull { it !in state.found }
            ?: return TurnResult(state, "info", "Все слова уже открыты")
        if (state.revealHints <= 0) return TurnResult(state, "error", "Нет полных подсказок")
        val found = state.found + word
        val completed = found.size >= level.words.size
        val next = state.copy(
            found = found,
            revealHints = state.revealHints - 1,
            totalRevealsUsed = state.totalRevealsUsed + 1,
            totalWords = state.totalWords + 1,
            xp = state.xp + 5,
            levelCompleted = completed,
            hintsUsedThisLevel = true,
            combo = 0,
            bookFoundWords = state.bookFoundWords + word
        )
        val finished = if (completed) completeLevel(catalog, next, java.time.LocalDate.now().toString()) else TurnResult(next, "reveal", "Открыто слово: $word")
        return TurnResult(finished.state, if (completed) finished.kind else "reveal", if (completed) finished.message else "Открыто слово: $word", finished.reward)
    }
}
