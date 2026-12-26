package com.pryatkiwords.mobile

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
private fun WorldArtwork(world: AdventureWorld, modifier: Modifier = Modifier) {
    Canvas(modifier.clip(RoundedCornerShape(14.dp))) {
        val w = size.width
        val h = size.height
        val tint = world.tint
        val palettes = when (world.id) {
            "forest" -> listOf(Color(0xFF0B493E), Color(0xFF1B916D))
            "ice", "north" -> listOf(Color(0xFF123B65), Color(0xFF58BCEB))
            "desert", "ancient" -> listOf(Color(0xFF8A492D), Color(0xFFE9B65F))
            "ocean" -> listOf(Color(0xFF063B68), Color(0xFF16A6B5))
            "cloud", "dream" -> listOf(Color(0xFF514C9A), Color(0xFFB9A9F5))
            "space", "starlight" -> listOf(Color(0xFF101333), Color(0xFF533C91))
            "crystal" -> listOf(Color(0xFF44205F), Color(0xFFB15BBE))
            "volcano" -> listOf(Color(0xFF481B2A), Color(0xFFDB6034))
            "magic", "mystic", "echo" -> listOf(Color(0xFF25204F), Color(0xFF7655A8))
            else -> listOf(Color(0xFF263451), Color(0xFF4C91A8))
        }
        drawRect(Brush.verticalGradient(palettes))
        // Distant atmosphere and horizon.
        drawCircle(tint.copy(alpha = .32f), w * .22f, Offset(w * .76f, h * .25f))
        drawCircle(Color.White.copy(alpha = .10f), w * .15f, Offset(w * .76f, h * .25f))
        val hills = Path().apply {
            moveTo(0f, h * .76f)
            quadraticTo(w * .25f, h * .48f, w * .48f, h * .72f)
            quadraticTo(w * .73f, h * .42f, w, h * .69f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(hills, Brush.verticalGradient(listOf(tint.copy(alpha = .85f), tint.copy(alpha = .35f)), startY = h * .48f, endY = h))
        val ground = Path().apply {
            moveTo(0f, h * .88f); quadraticTo(w * .5f, h * .67f, w, h * .86f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(ground, Color(0xFF10172B).copy(alpha = .52f))

        fun triangle(cx: Float, top: Float, half: Float, bottom: Float, color: Color) {
            val p = Path().apply { moveTo(cx, top); lineTo(cx - half, bottom); lineTo(cx + half, bottom); close() }
            drawPath(p, color)
        }
        when (world.id) {
            "forest" -> {
                for (i in 0..4) {
                    val x = w * (.12f + i * .19f)
                    triangle(x, h * (.28f + (i % 2) * .08f), w * .13f, h * .83f, Color(0xFF0B3C35))
                    triangle(x, h * (.38f + (i % 2) * .08f), w * .105f, h * .78f, Color(0xFF1B7658))
                    drawRect(Color(0xFF69452F), Offset(x - w * .018f, h * .75f), Size(w * .036f, h * .18f))
                }
            }
            "ice", "north" -> {
                triangle(w * .32f, h * .12f, w * .34f, h * .82f, Color(0xFFBCEBFF))
                triangle(w * .32f, h * .12f, w * .12f, h * .39f, Color.White)
                triangle(w * .72f, h * .30f, w * .29f, h * .86f, Color(0xFF77C7EA))
                triangle(w * .72f, h * .30f, w * .10f, h * .51f, Color.White.copy(.9f))
                if (world.id == "north") drawArc(tint, 205f, 130f, false, Offset(w * .1f, h * .08f), Size(w * .8f, h * .7f), style = Stroke(w * .045f))
            }
            "desert", "ancient" -> {
                triangle(w * .30f, h * .34f, w * .28f, h * .89f, Color(0xFFE7B45E))
                triangle(w * .30f, h * .34f, w * .11f, h * .89f, Color(0xFFFFD98A))
                triangle(w * .72f, h * .47f, w * .20f, h * .90f, Color(0xFFB96D3C))
                if (world.id == "ancient") {
                    for (i in 0..2) drawRoundRect(Color(0xFFFFD28A), Offset(w * (.12f + i * .29f), h * .56f), Size(w * .08f, h * .30f), androidx.compose.ui.geometry.CornerRadius(w * .015f))
                }
            }
            "ocean" -> {
                for (i in 0..8) {
                    val x = w * ((i * .137f + .08f) % .95f)
                    val y = h * (.25f + (i % 4) * .15f)
                    drawCircle(Color.White.copy(.45f), w * (.018f + (i % 3) * .009f), Offset(x, y), style = Stroke(w * .012f))
                }
                drawOval(Color(0xFFFFC76A), Offset(w * .54f, h * .53f), Size(w * .25f, h * .12f))
                drawCircle(Color(0xFF153A60), w * .014f, Offset(w * .72f, h * .58f))
                triangle(w * .53f, h * .59f, w * .09f, h * .69f, Color(0xFFFFC76A))
            }
            "cloud", "dream" -> {
                for (i in 0..2) {
                    val x = w * (.20f + i * .31f)
                    drawOval(Color(0xFF302B69), Offset(x - w * .12f, h * (.58f + (i % 2) * .1f)), Size(w * .27f, h * .12f))
                    drawRoundRect(tint.copy(.8f), Offset(x - w * .08f, h * (.53f + (i % 2) * .1f)), Size(w * .16f, h * .13f), androidx.compose.ui.geometry.CornerRadius(w * .04f))
                    drawLine(Color.White.copy(.55f), Offset(x, h * .66f), Offset(x, h * .83f), w * .012f)
                }
                if (world.id == "dream") for (i in 0..3) drawCircle(Color.White.copy(.8f), w * .018f, Offset(w * (.2f + i * .2f), h * (.2f + (i % 2) * .12f)))
            }
            "space", "starlight" -> {
                drawCircle(Color(0xFFDA8BFF), w * .15f, Offset(w * .70f, h * .48f))
                drawCircle(Color(0xFFFFD6A0), w * .12f, Offset(w * .66f, h * .44f))
                drawOval(Color.White.copy(.65f), Offset(w * .49f, h * .43f), Size(w * .43f, h * .09f), style = Stroke(w * .018f))
                for (i in 0..9) drawCircle(Color.White.copy(.9f), w * .012f, Offset(w * ((i * .113f + .04f) % .95f), h * (.12f + (i % 4) * .16f)))
                if (world.id == "starlight") {
                    val pts = listOf(Offset(w*.12f,h*.25f), Offset(w*.28f,h*.14f), Offset(w*.43f,h*.28f), Offset(w*.59f,h*.17f))
                    for (i in 0 until pts.lastIndex) drawLine(Color(0xFFFFE7A6), pts[i], pts[i+1], w*.012f)
                }
            }
            "crystal" -> {
                for (i in 0..4) {
                    val x = w * (.12f + i * .19f)
                    val p = Path().apply { moveTo(x, h*.18f); lineTo(x+w*.075f,h*.55f); lineTo(x,h*.88f); lineTo(x-w*.075f,h*.55f); close() }
                    drawPath(p, Brush.verticalGradient(listOf(Color.White, tint, Color(0xFF4D347F))))
                    drawLine(Color.White.copy(.7f), Offset(x,h*.2f), Offset(x,h*.85f), w*.012f)
                }
            }
            "volcano" -> {
                triangle(w*.50f,h*.20f,w*.43f,h*.88f,Color(0xFF34253D))
                drawOval(Color(0xFFFFB347),Offset(w*.40f,h*.19f),Size(w*.20f,h*.09f))
                val lava=Path().apply { moveTo(w*.48f,h*.25f); quadraticTo(w*.44f,h*.48f,w*.55f,h*.67f); lineTo(w*.61f,h*.77f); lineTo(w*.57f,h*.43f); close() }
                drawPath(lava,Color(0xFFFF8B3D))
                for(i in 0..4) drawCircle(Color(0xFFFFC15B).copy(.8f),w*.018f,Offset(w*(.18f+i*.15f),h*(.34f+(i%2)*.13f)))
            }
            "magic", "legend", "mystic", "horizon", "echo" -> {
                val towerX = if (world.id == "horizon") w*.72f else w*.5f
                drawRoundRect(Color(0xFF292445),Offset(towerX-w*.13f,h*.48f),Size(w*.26f,h*.43f),androidx.compose.ui.geometry.CornerRadius(w*.025f))
                triangle(towerX,h*.25f,w*.19f,h*.51f,Color(0xFF473B70))
                drawRoundRect(tint,Offset(towerX-w*.035f,h*.63f),Size(w*.07f,h*.28f),androidx.compose.ui.geometry.CornerRadius(w*.03f))
                if (world.id == "mystic" || world.id == "echo") {
                    for(i in 1..3) drawCircle(tint.copy(alpha=.55f-i*.1f),w*(.12f+i*.055f),Offset(w*.5f,h*.63f),style=Stroke(w*.012f))
                }
                if (world.id == "horizon") drawCircle(Color(0xFFFFD68A),w*.12f,Offset(w*.2f,h*.25f))
                if (world.id == "magic") for(i in 0..4) drawCircle(Color.White.copy(.8f),w*.018f,Offset(w*(.15f+i*.17f),h*(.18f+(i%2)*.12f)))
            }
            else -> {
                for (i in 0..5) drawCircle(Color.White.copy(.7f), w * .012f, Offset(w * (.1f + i * .15f), h * (.2f + (i % 3) * .13f)))
            }
        }
        // A subtle glossy highlight makes each thumbnail feel like a finished game card.
        drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(.16f), Color.Transparent)), Offset(0f, 0f), Size(w, h * .48f), androidx.compose.ui.geometry.CornerRadius(w * .08f))
        drawRoundRect(Color.White.copy(.32f), Offset(1f, 1f), Size(w - 2f, h - 2f), androidx.compose.ui.geometry.CornerRadius(w * .08f), style = Stroke(1.dp.toPx()))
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
                    WorldArtwork(world, Modifier.size(width = 94.dp, height = 76.dp))
                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                        Text(world.name, color = if (open) Color.White else Color.LightGray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(world.description, color = Color(0xFFAAA6C9), fontSize = 10.sp)
                        Text(if (open) "$done / $total уровней" else "🔒 Откроется после ${world.start - 1} уровня", color = world.tint, fontSize = 10.sp)
                    }
                    Text("${(done * 100 / total)}%", color = world.tint, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                LinearProgressIndicator(progress = { done.toFloat() / total }, modifier = Modifier.fillMaxWidth(), color = world.tint)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎯 Задание мира: пройди все уровни · $done/$total · награда +150", color = Color(0xFFAAA6C9), fontSize = 10.sp)
                    CoinIcon(Modifier.size(14.dp))
                    Text(" и +50 XP", color = Color(0xFFAAA6C9), fontSize = 10.sp)
                }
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
