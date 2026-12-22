package com.pryatkiwords.mobile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate
import java.util.Locale

/** Android Views launcher. The remaining Compose-only screens stay available through LegacyComposeActivity during migration. */
class MainActivity : Activity() {
    private lateinit var catalog: GameCatalog
    private var game: GameState = GameState()

    private lateinit var statusText: TextView
    private lateinit var homePanel: LinearLayout
    private lateinit var playPanel: LinearLayout
    private lateinit var levelLabel: TextView
    private lateinit var lettersLabel: TextView
    private lateinit var foundLabel: TextView
    private lateinit var wordInput: EditText
    private lateinit var submitButton: Button
    private lateinit var hintButton: Button
    private lateinit var nextLevelButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 7, 20)
        window.navigationBarColor = android.graphics.Color.rgb(8, 7, 20)
        setContentView(R.layout.activity_main_views)

        catalog = GameCatalog.load(this)
        game = GameStorage.load(this)
        game = GameFeatures.ensure(GameEngineAdvanced.updateStreak(game, LocalDate.now().toString()))
        persist(game)

        statusText = findViewById(R.id.statusText)
        homePanel = findViewById(R.id.homePanel)
        playPanel = findViewById(R.id.playPanel)
        levelLabel = findViewById(R.id.levelLabel)
        lettersLabel = findViewById(R.id.lettersLabel)
        foundLabel = findViewById(R.id.foundLabel)
        wordInput = findViewById(R.id.wordInput)
        submitButton = findViewById(R.id.submitButton)
        hintButton = findViewById(R.id.hintButton)
        nextLevelButton = findViewById(R.id.nextLevelButton)

        findViewById<Button>(R.id.playButton).setOnClickListener {
            if (game.isGoldenLevel || game.isSecretLevel || game.savedMainJson.isNotBlank()) {
                update(GameEngineAdvanced.cancelSpecialAndReturn(game))
            }
            showPlay()
        }
        findViewById<Button>(R.id.profileButton).setOnClickListener {
            Toast.makeText(this, "Профиль и расширенные разделы пока переносятся", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.legacyButton).setOnClickListener {
            startActivity(Intent(this, LegacyComposeActivity::class.java))
        }
        findViewById<Button>(R.id.homeButton).setOnClickListener { showHome() }
        submitButton.setOnClickListener { submitWord() }
        hintButton.setOnClickListener {
            val result = GameEngine.useHint(catalog, game)
            if (result.state != game) update(result.state)
            toast(result.message)
        }
        nextLevelButton.setOnClickListener {
            if (game.levelCompleted) {
                update(GameEngine.nextLevel(catalog, game))
                renderPlay()
            }
        }
        renderHome()
    }

    private fun update(next: GameState) {
        var enriched = next
        val wordsDelta = (next.totalWords - game.totalWords).coerceAtLeast(0)
        val levelsDelta = (next.totalLevels - game.totalLevels).coerceAtLeast(0)
        val bonusDelta = (next.totalBonus - game.totalBonus).coerceAtLeast(0)
        val comboDelta = (next.maxCombo - game.maxCombo).coerceAtLeast(0)
        if (wordsDelta > 0) enriched = GameFeatures.progress(enriched, "words", wordsDelta)
        if (levelsDelta > 0) enriched = GameFeatures.progress(enriched, "levels", levelsDelta)
        if (bonusDelta > 0) enriched = GameFeatures.progress(enriched, "bonus_words", bonusDelta)
        if (comboDelta > 0) enriched = GameFeatures.progress(enriched, "combo", next.maxCombo)
        if (levelsDelta > 0 && !next.hintsUsedThisLevel) enriched = GameFeatures.progress(enriched, "no_hints", levelsDelta)
        enriched = GameFeatures.ensure(enriched)
        enriched = GameEngine.applyAchievementRewards(catalog, game, enriched)
        val (withCollectionRewards, _) = GameWorlds.applyCollectionRewards(catalog, enriched)
        game = withCollectionRewards
        persist(game)
    }

    private fun persist(state: GameState) = GameStorage.save(this, state)

    private fun submitWord() {
        val raw = wordInput.text.toString()
        val result = GameEngine.submit(catalog, game, raw)
        if (result.state != game) update(result.state)
        wordInput.text?.clear()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(wordInput.windowToken, 0)
        toast(result.message)
        renderPlay()
    }

    private fun showHome() {
        homePanel.visibility = View.VISIBLE
        playPanel.visibility = View.GONE
        renderHome()
    }

    private fun showPlay() {
        homePanel.visibility = View.GONE
        playPanel.visibility = View.VISIBLE
        renderPlay()
    }

    private fun renderHome() {
        statusText.text = "Уровень игрока: ${game.playerLevel}   •   Монеты: ${game.coins}   •   Серия: ${game.streak} дн."
    }

    private fun renderPlay() {
        val level = GameEngineAdvanced.currentLevel(catalog, game)
        if (level == null) {
            levelLabel.text = "Все уровни пройдены!"
            lettersLabel.text = "★"
            foundLabel.text = "Поздравляем! Каталог уровней завершён."
            submitButton.isEnabled = false
            hintButton.isEnabled = false
            nextLevelButton.visibility = View.GONE
            return
        }
        val mode = when {
            game.isGoldenLevel -> "ЗОЛОТОЙ УРОВЕНЬ"
            game.isSecretLevel -> "СЕКРЕТНОЕ ИСПЫТАНИЕ"
            else -> "УРОВЕНЬ ${game.levelIndex + 1}"
        }
        levelLabel.text = "$mode   •   ${game.coins} ◈"
        lettersLabel.text = level.letters.joinToString("   ")
        val regular = level.words.map { word -> if (word in game.found) "✓ $word" else "• " + "＿".repeat(word.length) }
        val bonus = game.foundBonus.map { "✦ $it" }
        foundLabel.text = (regular + bonus).joinToString("\n").ifBlank { "Слова появятся здесь" }
        submitButton.isEnabled = !game.levelCompleted
        hintButton.isEnabled = !game.levelCompleted
        nextLevelButton.visibility = if (game.levelCompleted) View.VISIBLE else View.GONE
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}