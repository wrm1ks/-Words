package com.pryatkiwords.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class Screen { HOME, PLAY, COLLECTION, SHOP, PROFILE }

private val Night = Color(0xFF090817)
private val Panel = Color(0xFF17152B)
private val PanelLight = Color(0xFF211D3D)
private val Violet = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF64DDF5)
private val Gold = Color(0xFFFFD477)
private val Muted = Color(0xFFAAA5C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 8, 23)
        window.navigationBarColor = android.graphics.Color.rgb(9, 8, 23)
        setContent { WordsMobileApp() }
    }
}

@Composable
private fun WordsMobileApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    BackHandler(enabled = screen != Screen.HOME) {
        screen = if (screen == Screen.PLAY) Screen.HOME else Screen.HOME
    }

    MaterialTheme {
        Surface(color = Night) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF171333), Night, Color(0xFF0D1729))))
            ) {
                Column(Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = screen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen"
                    ) { target ->
                        when (target) {
                            Screen.HOME -> HomeScreen(
                                onPlay = { screen = Screen.PLAY },
                                onCollection = { screen = Screen.COLLECTION },
                                onShop = { screen = Screen.SHOP },
                                onProfile = { screen = Screen.PROFILE }
                            )
                            Screen.PLAY -> PlayScreen(onBack = { screen = Screen.HOME })
                            Screen.COLLECTION -> CollectionScreen(onBack = { screen = Screen.HOME })
                            Screen.SHOP -> ShopScreen(onBack = { screen = Screen.HOME })
                            Screen.PROFILE -> ProfileScreen(onBack = { screen = Screen.HOME })
                        }
                    }
                    if (screen != Screen.PLAY) {
                        BottomBar(screen, onSelect = { screen = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onPlay: () -> Unit,
    onCollection: () -> Unit,
    onShop: () -> Unit,
    onProfile: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ПРЯТКИ", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("WORDS  •  MOBILE", color = Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🪙  2 450", color = Gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("ТВОИ МОНЕТЫ", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF44327D), Color(0xFF25204B), Color(0xFF15364C))))
                    .border(1.dp, Color(0x667F70D8), RoundedCornerShape(26.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ТВОЙ ПРОГРЕСС", color = Color(0xFFC9BFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Уровень 42", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Искатель слов", color = Color(0xFFD8D2F5), fontSize = 13.sp)
                        }
                        Box(
                            Modifier.size(82.dp).clip(CircleShape)
                                .background(Brush.radialGradient(listOf(Color(0xFFBCA8FF), Color(0xFF684CC0), Color(0xFF30265D))))
                                .border(2.dp, Color(0x99D7CBFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text("🦊", fontSize = 42.sp) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Опыт до следующего уровня", color = Color(0xFFC8C2E8), fontSize = 11.sp)
                        Text("740 / 1 000 XP", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(Color(0x55302B55))) {
                        Box(Modifier.fillMaxWidth(.74f).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(Violet, Cyan))))
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ПРОДОЛЖИ ПРИКЛЮЧЕНИЕ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF8764F5), Color(0xFF5B48B8))))
                        .clickable(onClick = onPlay).padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ИГРАТЬ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Text("Вернуться к словам", color = Color(0xFFE5DFFF), fontSize = 12.sp)
                        }
                        Text("➜", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light)
                    }
                }
            }
        }
        item {
            Text("ТВОЙ МИР", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureCard("🐾", "Коллекция", "Питомцы и рамки", Modifier.weight(1f), onCollection)
                FeatureCard("✨", "Магазин", "Новые эффекты", Modifier.weight(1f), onShop)
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Panel).border(1.dp, Color(0x443F88A8), RoundedCornerShape(20.dp))
                    .clickable(onClick = onProfile).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏆", fontSize = 27.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Личный профиль", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Достижения, рекорды и статистика", color = Muted, fontSize = 11.sp)
                    }
                    Text("›", color = Violet, fontSize = 28.sp)
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(Panel)
            .border(1.dp, Color(0x553D3769), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji, fontSize = 27.sp)
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(subtitle, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PlayScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("‹  НАЗАД", color = Violet, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onBack))
        Text("ИГРОВОЙ ЭКРАН", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
        Text("Нативная версия", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp))
                .background(Panel).border(1.dp, Color(0x554F477D), RoundedCornerShape(24.dp)).padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🧩", fontSize = 54.sp)
                Text("Перенос игрового движка", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Сейчас создаётся нативный интерфейс. Следующим этапом перенесём уровни, слова, подсказки, бонусы и сохранения из браузерной версии.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun CollectionScreen(onBack: () -> Unit) {
    SimpleSection("КОЛЛЕКЦИЯ", "Питомцы, рамки и эффекты будут перенесены из текущей игры без потери их идентификаторов.", "🐉", onBack)
}

@Composable
private fun ShopScreen(onBack: () -> Unit) {
    SimpleSection("МАГАЗИН", "Нативные карточки предметов, предпросмотр анимаций и покупки за игровые монеты.", "✨", onBack)
}

@Composable
private fun ProfileScreen(onBack: () -> Unit) {
    SimpleSection("ПРОФИЛЬ", "Достижения, личные рекорды, статистика, уровень и серия ежедневной игры.", "🏆", onBack)
}

@Composable
private fun SimpleSection(title: String, description: String, emoji: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("‹  НАЗАД", color = Violet, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onBack))
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp))
                .background(Panel).border(1.dp, Color(0x554F477D), RoundedCornerShape(24.dp)).padding(22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(emoji, fontSize = 54.sp)
                Text("Раздел готовится", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun BottomBar(current: Screen, onSelect: (Screen) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xEE100E20)).padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem("⌂", "Главная", current == Screen.HOME) { onSelect(Screen.HOME) }
        NavItem("🐾", "Коллекция", current == Screen.COLLECTION) { onSelect(Screen.COLLECTION) }
        NavItem("✦", "Магазин", current == Screen.SHOP) { onSelect(Screen.SHOP) }
        NavItem("♙", "Профиль", current == Screen.PROFILE) { onSelect(Screen.PROFILE) }
    }
}

@Composable
private fun NavItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, color = if (selected) Violet else Muted, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = if (selected) Color.White else Muted, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}
