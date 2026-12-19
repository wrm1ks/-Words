package com.pryatkiwords.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AdventureWorld(
    val id: String, val name: String, val emoji: String, val description: String,
    val start: Int, val end: Int, val tint: Color
)

object GameWorlds {
    val all = listOf(
        AdventureWorld("forest","Изумрудный лес","🌲","Тропы и шёпот деревьев",1,15,Color(0xFF62D6A8)),
        AdventureWorld("ice","Ледяные вершины","❄️","Загадки среди кристаллов",16,30,Color(0xFF7CCFFF)),
        AdventureWorld("desert","Золотая пустыня","🏜️","Тайны затерянных городов",31,45,Color(0xFFFFC66E)),
        AdventureWorld("ocean","Подводный мир","🐠","Морские глубины",46,60,Color(0xFF63C9F2)),
        AdventureWorld("cloud","Небесные острова","☁️","Парящие острова",61,75,Color(0xFFC4A5FF)),
        AdventureWorld("space","Космическая одиссея","🚀","Звёзды и неизвестность",76,90,Color(0xFFE6A1FF)),
        AdventureWorld("crystal","Кристальные пещеры","💎","Светящиеся лабиринты",91,105,Color(0xFFFF91DD)),
        AdventureWorld("volcano","Огненные земли","🌋","Вулканические загадки",106,120,Color(0xFFFF9A74)),
        AdventureWorld("magic","Королевство магии","🪄","Чары и древние секреты",121,135,Color(0xFFA99BFF)),
        AdventureWorld("legend","Долина легенд","🏰","Последний путь искателя",136,151,Color(0xFFF6D27B)),
        AdventureWorld("mystic","Таинственные земли","🗿","Забытые загадки и древние тайны",152,166,Color(0xFFC6A4FF)),
        AdventureWorld("ancient","Древние руины","🏛️","Следы исчезнувших цивилизаций",167,181,Color(0xFFE0BD83)),
        AdventureWorld("dream","Мир фантазий","🦋","Необычные открытия и сказочные места",182,196,Color(0xFFF4A8D4)),
        AdventureWorld("north","Северные просторы","🧊","Последние испытания прежнего пути",197,201,Color(0xFF8FDcff)),
        AdventureWorld("horizon","За горизонтом","🧭","Новые открытия и неизведанные земли",202,226,Color(0xFF8BD7FF)),
        AdventureWorld("starlight","Свет звёзд","🌠","Созвездия и новые спутники",227,233,Color(0xFFF5B8FF)),
        AdventureWorld("echo","Долина эха","🔮","Звуки прошлого и тайные тропы",234,241,Color(0xFF9BE8FF))
    )

    fun completedInWorld(state: GameState, world: AdventureWorld): Int =
        (world.start..world.end).count { "L${it - 1}" in state.completedLevelIds }

    fun claimWorld(state: GameState, world: AdventureWorld): Pair<GameState, String> {
        if (world.id in state.worldQuestsClaimed) return state to "Награда за этот мир уже получена"
        if (completedInWorld(state, world) != world.end - world.start + 1) return state to "Сначала пройди все уровни мира"
        val next = state.copy(
            coins = state.coins + 150,
            xp = state.xp + 50,
            totalCoinsEarned = state.totalCoinsEarned + 150,
            worldQuestsClaimed = state.worldQuestsClaimed + world.id
        )
        return next to "🌍 Мир пройден! +150 монет и +50 XP"
    }

    fun applyCollectionRewards(catalog: GameCatalog, state: GameState): Pair<GameState, List<String>> {
        var next = state
        val messages = mutableListOf<String>()
        if (!next.petsCollectionRewardClaimed && catalog.pets.isNotEmpty() && catalog.pets.all { it.id in next.ownedPets }) {
            next = next.copy(coins = next.coins + 1500, totalCoinsEarned = next.totalCoinsEarned + 1500, petsCollectionRewardClaimed = true)
            messages += "🐾 Полная коллекция питомцев: +1500 монет"
        }
        if (!next.framesCollectionRewardClaimed && catalog.frames.isNotEmpty() && catalog.frames.all { it.id in next.ownedFrames }) {
            next = next.copy(coins = next.coins + 1000, totalCoinsEarned = next.totalCoinsEarned + 1000, framesCollectionRewardClaimed = true)
            messages += "🖼️ Полная коллекция рамок: +1000 монет"
        }
        return next to messages
    }
}

@Composable
fun AdventureMapScreen(game: GameState, catalog: GameCatalog, onUpdate: (GameState) -> Unit, notify: (String) -> Unit, onBack: () -> Unit) {
    val completed = game.completedLevelIds.size.coerceAtMost(catalog.levels.size)
    val unlockedWorlds = GameWorlds.all.count { it.start <= completed + 1 }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 18.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("КАРТА МИРОВ", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                    Text("$unlockedWorlds из ${GameWorlds.all.size} миров открыто · $completed из ${catalog.levels.size} уровней пройдено", color = Color(0xFFAAA6C9), fontSize = 10.sp)
                }
                TextButton(onClick = onBack) { Text("Назад") }
            }
            LinearProgressIndicator(
                progress = { completed.toFloat() / catalog.levels.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
        items(GameWorlds.all, key = { it.id }) { world ->
            val total = world.end - world.start + 1
            val done = GameWorlds.completedInWorld(game, world)
            val open = completed + 1 >= world.start
            val claimed = world.id in game.worldQuestsClaimed
            Column(
                Modifier.fillMaxWidth()
                    .background(Color(0xFF1A1836), RoundedCornerShape(20.dp))
                    .border(1.dp, world.tint.copy(alpha = if (open) .48f else .12f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(world.emoji, fontSize = 30.sp)
                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                        Text(world.name, color = if (open) Color.White else Color.LightGray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(world.description, color = Color(0xFFAAA6C9), fontSize = 10.sp)
                        Text(if (open) "$done / $total уровней" else "🔒 Откроется после ${world.start - 1} уровня", color = world.tint, fontSize = 10.sp)
                    }
                    Text("${(done * 100 / total)}%", color = world.tint, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                LinearProgressIndicator(progress = { done.toFloat() / total }, modifier = Modifier.fillMaxWidth(), color = world.tint)
                Text("🎯 Задание мира: пройди все уровни · $done/$total · награда +150 🪙 и +50 XP", color = Color(0xFFAAA6C9), fontSize = 10.sp)
                if (done == total) {
                    Button(
                        onClick = { val (next, message) = GameWorlds.claimWorld(game, world); onUpdate(next); notify(message) },
                        enabled = !claimed,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (claimed) "✓ Награда получена" else "Забрать награду мира") }
                }
            }
        }
        item { Text("Уровни открываются последовательно. Старые достижения и награды сохраняются.", color = Color(0xFFAAA6C9), fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
    }
}
