package com.pryatkiwords.mobile

object GameEngineAdvanced {
    fun currentLevel(c: GameCatalog, s: GameState): WordLevel? =
        if (s.activeLetters.isNotEmpty() && s.activeWords.isNotEmpty())
            WordLevel(s.activeLetters, s.activeWords, s.activeBonus)
        else c.levels.getOrNull(s.levelIndex.coerceIn(0, (c.levels.size - 1).coerceAtLeast(0)))

    fun comboMultiplier(combo: Int): Double =
        when { combo >= 5 -> 2.0; combo >= 3 -> 1.5; else -> 1.0 }

    fun streakBonus(s: GameState): Int =
        kotlin.math.round(9 * minOf(.5, s.streak.coerceAtLeast(0) * .05)).toInt()

    fun updateStreak(s: GameState, today: String): GameState {
        if (s.lastPlayedDate == today) return s
        val old = runCatching { java.time.LocalDate.parse(s.lastPlayedDate) }.getOrNull()
        val now = runCatching { java.time.LocalDate.parse(today) }.getOrNull() ?: return s
        val days = if (old != null) java.time.temporal.ChronoUnit.DAYS.between(old, now).toInt() else Int.MAX_VALUE
        var streak = s.streak
        var freezes = s.streakFreezes.coerceIn(0, 2)
        when {
            old == null -> streak = 1
            days == 1 -> { streak++; if (streak % 7 == 0 && freezes < 2) freezes++ }
            days == 2 && freezes > 0 -> { streak++; freezes-- }
            days > 1 -> streak = 1
            days < 0 -> streak = 1
        }
        return s.copy(streak = streak, streakFreezes = freezes, lastPlayedDate = today)
    }

    /** Opens the next missing letter in a crossword cell and charges exactly once. */
    fun revealLetter(s: GameState, layout: CrosswordLayoutData): TurnResult {
        if (s.hints <= 0 && s.coins < 5) return TurnResult(s, "error", "Нужна подсказка или 5 монет")
        val candidates = layout.cells.keys
            .filter { key -> key.first.toString() + "," + key.second !in s.hintedCells }
            .filter { key ->
                val coveredByFound = layout.placements.any { p ->
                    p.word in s.found && (0 until p.word.length).any { i ->
                        val r = p.row + if (p.vertical) i else 0
                        val c = p.col + if (p.vertical) 0 else i
                        r == key.first && c == key.second
                    }
                }
                !coveredByFound
            }
        val cell = candidates.firstOrNull() ?: return TurnResult(s, "info", "Все доступные буквы открыты")
        val key = "${cell.first},${cell.second}"
        val next = s.copy(
            hints = if (s.hints > 0) s.hints - 1 else s.hints,
            coins = if (s.hints > 0) s.coins else s.coins - 5,
            hintedCells = s.hintedCells + key,
            hintsUsedThisLevel = true,
            combo = 0
        )
        return TurnResult(next, "letter_hint", "Открыта буква: ${layout.cells[cell]}")
    }

    fun reveal(c: GameCatalog, s: GameState): TurnResult {
        val level = currentLevel(c, s) ?: return TurnResult(s, "error", "Нет уровня")
        val word = level.words.firstOrNull { it !in s.found } ?: return TurnResult(s, "info", "Все слова открыты")
        if (s.revealHints <= 0) return TurnResult(s, "error", "Нет полных подсказок")
        val found = s.found + word
        val completed = found.size >= level.words.size
        val next = s.copy(
            found = found, revealHints = s.revealHints - 1,
            totalRevealsUsed = s.totalRevealsUsed + 1,
            totalWords = s.totalWords + 1, xp = s.xp + 5,
            levelCompleted = completed, hintsUsedThisLevel = true,
            combo = 0, bookFoundWords = s.bookFoundWords + word
        )
        return TurnResult(next, if (completed) "complete" else "reveal", "Открыто слово: $word")
    }
}
