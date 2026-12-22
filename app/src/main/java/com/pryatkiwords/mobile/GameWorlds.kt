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
                    .border(1.dp, Color(world.tint).copy(alpha = if (open) .48f else .12f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(world.emoji, fontSize = 30.sp)
                    Column(Modifier.weight(1f).padding(start = 11.dp)) {
                        Text(world.name, color = if (open) Color.White else Color.LightGray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(world.description, color = Color(0xFFAAA6C9), fontSize = 10.sp)
                        Text(if (open) "$done / $total уровней" else "🔒 Откроется после ${world.start - 1} уровня", color = Color(world.tint), fontSize = 10.sp)
                    }
                    Text("${(done * 100 / total)}%", color = Color(world.tint), fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                LinearProgressIndicator(progress = { done.toFloat() / total }, modifier = Modifier.fillMaxWidth(), color = Color(world.tint))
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
