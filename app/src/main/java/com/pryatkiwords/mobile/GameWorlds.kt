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
        val id = world.id
        val tint = world.tint
        val palettes = when (id) {
            "forest" -> listOf(Color(0xFF071F27), Color(0xFF17634B), Color(0xFF9C9A52))
            "ice" -> listOf(Color(0xFF102B50), Color(0xFF438CB9), Color(0xFFD5F4FF))
            "desert" -> listOf(Color(0xFF572C36), Color(0xFFD17A43), Color(0xFFFFD58A))
            "ocean" -> listOf(Color(0xFF031D45), Color(0xFF087A9A), Color(0xFF28C4BD))
            "cloud" -> listOf(Color(0xFF536DA8), Color(0xFFB4C8E8), Color(0xFFFFD8C7))
            "space" -> listOf(Color(0xFF080D2C), Color(0xFF29245D), Color(0xFF79458B))
            "crystal" -> listOf(Color(0xFF20133E), Color(0xFF633E83), Color(0xFFC77DC6))
            "volcano" -> listOf(Color(0xFF210F22), Color(0xFF7A302A), Color(0xFFE56B36))
            "magic" -> listOf(Color(0xFF17143D), Color(0xFF433C82), Color(0xFF9C72C6))
            "legend" -> listOf(Color(0xFF34405B), Color(0xFF9A8B76), Color(0xFFF0C77C))
            "mystic" -> listOf(Color(0xFF101D32), Color(0xFF315A64), Color(0xFF9A9A73))
            "ancient" -> listOf(Color(0xFF47312C), Color(0xFFAA7047), Color(0xFFE7C28A))
            "dream" -> listOf(Color(0xFF493D85), Color(0xFFB06FAD), Color(0xFFF4B9C7))
            "north" -> listOf(Color(0xFF071C36), Color(0xFF28618A), Color(0xFFB7E8F5))
            "horizon" -> listOf(Color(0xFF1A4260), Color(0xFF4B9B9D), Color(0xFFFFC47E))
            "starlight" -> listOf(Color(0xFF080F31), Color(0xFF253D78), Color(0xFFB16CA9))
            else -> listOf(Color(0xFF14213C), Color(0xFF3D668A), Color(0xFF9BC6D2))
        }
        drawRect(Brush.verticalGradient(palettes))
        fun p(points: List<Offset>, color: Color) {
            val path = Path().apply {
                if (points.isNotEmpty()) {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                    close()
                }
            }
            drawPath(path, color)
        }
        fun mountain(cx: Float, peak: Float, half: Float, base: Float, color: Color) =
            p(listOf(Offset(cx-half,base), Offset(cx,peak), Offset(cx+half,base)), color)
        fun star(x: Float, y: Float, r: Float, color: Color) {
            drawLine(color, Offset(x-r,y), Offset(x+r,y), r*.22f)
            drawLine(color, Offset(x,y-r), Offset(x,y+r), r*.22f)
            drawCircle(color, r*.22f, Offset(x,y))
        }
        fun cloud(x: Float, y: Float, s: Float, color: Color) {
            drawCircle(color, s*.34f, Offset(x-s*.28f,y))
            drawCircle(color, s*.43f, Offset(x,y-s*.12f))
            drawCircle(color, s*.31f, Offset(x+s*.32f,y+s*.03f))
            drawRoundRect(color, Offset(x-s*.53f,y), Size(s*1.05f,s*.34f), androidx.compose.ui.geometry.CornerRadius(s*.15f))
        }
        // Atmospheric haze, distant silhouettes and a low foreground layer.
        drawRect(Brush.verticalGradient(listOf(Color.White.copy(.07f), Color.Transparent, Color.Black.copy(.17f))))
        when (id) {
            "forest" -> {
                drawCircle(Color(0xFFFFD98A).copy(.72f), w*.105f, Offset(w*.76f,h*.24f))
                for (i in 0..6) {
                    val x=w*(.03f+i*.16f); val ht=h*(.43f+(i%3)*.09f)
                    drawRoundRect(Color(0xFF392D2B),Offset(x,ht),Size(w*.035f,h*.55f))
                    mountain(x+w*.018f,ht-h*.27f,w*.17f,h*.88f,if(i%2==0) Color(0xFF0A4037) else Color(0xFF125847))
                    mountain(x+w*.018f,ht-h*.12f,w*.13f,h*.80f,Color(0xFF237451))
                }
                for(i in 0..12) drawCircle(Color(0xFFB7D77A).copy(.7f),w*.012f,Offset(w*((i*.173f+.04f)%1f),h*(.62f+(i%4)*.07f)))
                drawPath(Path().apply { moveTo(0f,h*.86f); quadraticTo(w*.5f,h*.65f,w,h*.84f); lineTo(w,h); lineTo(0f,h); close() },Color(0xFF102D2A))
            }
            "ice" -> {
                drawCircle(Color(0xFFE5FAFF),w*.11f,Offset(w*.77f,h*.22f))
                mountain(w*.30f,h*.08f,w*.36f,h*.87f,Color(0xFFBDEBFA))
                mountain(w*.30f,h*.08f,w*.13f,h*.42f,Color.White)
                mountain(w*.73f,h*.26f,w*.34f,h*.88f,Color(0xFF77BBD8))
                mountain(w*.73f,h*.26f,w*.12f,h*.52f,Color(0xFFE7FAFF))
                p(listOf(Offset(w*.0f,h*.83f),Offset(w*.25f,h*.68f),Offset(w*.53f,h*.82f),Offset(w*.78f,h*.69f),Offset(w,h*.82f),Offset(w,h),Offset(0f,h)),Color(0xFFB6E8F2))
                for(i in 0..7) star(w*(.08f+i*.12f),h*(.18f+(i%3)*.09f),w*.018f,Color.White.copy(.8f))
            }
            "desert" -> {
                drawCircle(Color(0xFFFFD18A),w*.16f,Offset(w*.75f,h*.28f))
                mountain(w*.23f,h*.45f,w*.40f,h*.94f,Color(0xFFB85F43))
                mountain(w*.23f,h*.45f,w*.20f,h*.94f,Color(0xFFFFC477))
                mountain(w*.83f,h*.55f,w*.34f,h*.95f,Color(0xFF8D493C))
                drawPath(Path().apply { moveTo(0f,h*.79f); quadraticTo(w*.35f,h*.60f,w*.60f,h*.79f); quadraticTo(w*.83f,h*.91f,w,h*.73f); lineTo(w,h);lineTo(0f,h);close() },Color(0xFFE6A65C))
                // tiny caravan silhouettes
                for(i in 0..2) {
                    val x=w*(.25f+i*.075f)
                    drawOval(Color(0xFF553B35),Offset(x,h*.73f),Size(w*.075f,h*.045f))
                    drawCircle(Color(0xFF553B35),w*.025f,Offset(x+w*.05f,h*.69f))
                    drawLine(Color(0xFF553B35),Offset(x+w*.02f,h*.76f),Offset(x+w*.01f,h*.82f),w*.012f)
                }
                star(w*.13f,h*.23f,w*.025f,Color(0xFFFFE9B4))
            }
            "ocean" -> {
                drawCircle(Color(0xFF3BD3D0).copy(.18f),w*.36f,Offset(w*.77f,h*.34f))
                // shafts of sunlight through the water
                for(i in 0..3) p(listOf(Offset(w*(.13f+i*.23f),0f),Offset(w*(.20f+i*.23f),0f),Offset(w*(.42f+i*.15f),h*.76f),Offset(w*(.31f+i*.17f),h*.76f)),Color.White.copy(.08f))
                drawPath(Path().apply { moveTo(0f,h*.69f); quadraticTo(w*.25f,h*.58f,w*.5f,h*.69f); quadraticTo(w*.75f,h*.80f,w,h*.64f); lineTo(w,h);lineTo(0f,h);close() },Color(0xFF064C70))
                drawPath(Path().apply { moveTo(0f,h*.82f); quadraticTo(w*.5f,h*.68f,w,h*.81f); lineTo(w,h);lineTo(0f,h);close() },Color(0xFF032D50))
                for(i in 0..5) {
                    val x=w*(.10f+i*.17f); val y=h*(.52f+(i%3)*.09f)
                    drawLine(Color(0xFF49D7CE),Offset(x,y),Offset(x-w*.05f,y-h*.05f),w*.014f)
                    drawLine(Color(0xFF49D7CE),Offset(x,y),Offset(x-w*.05f,y+h*.05f),w*.014f)
                    drawLine(Color(0xFF49D7CE),Offset(x,y),Offset(x+w*.07f,y),w*.014f)
                }
                drawOval(Color(0xFFFFC76B),Offset(w*.62f,h*.40f),Size(w*.19f,h*.10f))
                drawCircle(Color(0xFF102B48),w*.012f,Offset(w*.77f,h*.445f))
                p(listOf(Offset(w*.61f,h*.45f),Offset(w*.53f,h*.38f),Offset(w*.54f,h*.52f)),Color(0xFFFFC76B))
                for(i in 0..8) drawCircle(Color.White.copy(.7f),w*.012f,Offset(w*((i*.117f+.03f)%1f),h*(.3f+(i%4)*.1f)))
            }
            "cloud" -> {
                drawCircle(Color(0xFFFFE2A8),w*.12f,Offset(w*.78f,h*.22f))
                cloud(w*.28f,h*.27f,w*.48f,Color(0xFFEAF1FF))
                cloud(w*.77f,h*.43f,w*.40f,Color(0xFFD5DDF7))
                // floating islands with waterfalls
                for(i in 0..2) {
                    val x=w*(.18f+i*.34f); val y=h*(.64f+(i%2)*.08f)
                    p(listOf(Offset(x-w*.14f,y),Offset(x-w*.08f,y-h*.10f),Offset(x+w*.12f,y-h*.08f),Offset(x+w*.17f,y),Offset(x+w*.08f,y+h*.09f),Offset(x-w*.10f,y+h*.06f)),Color(0xFF4E587C))
                    drawLine(Color(0xFFB7E8F3),Offset(x-w*.02f,y+h*.05f),Offset(x-w*.04f,y+h*.30f),w*.025f)
                    drawLine(Color(0xFF7DD4E5),Offset(x+w*.04f,y+h*.04f),Offset(x+w*.07f,y+h*.22f),w*.014f)
                    drawLine(Color(0xFF47765F),Offset(x-w*.07f,y-h*.02f),Offset(x-w*.03f,y-h*.14f),w*.025f)
                }
            }
            "space" -> {
                drawCircle(Color(0xFFDB83FF),w*.19f,Offset(w*.70f,h*.45f))
                drawCircle(Color(0xFFB9A0E8),w*.16f,Offset(w*.66f,h*.41f))
                drawCircle(Color(0xFF443C78),w*.025f,Offset(w*.62f,h*.36f))
                drawCircle(Color(0xFF443C78),w*.018f,Offset(w*.73f,h*.48f))
                drawOval(Color(0xFFFFD7A3).copy(.8f),Offset(w*.46f,h*.40f),Size(w*.48f,h*.13f),style=Stroke(w*.025f))
                drawCircle(Color(0xFFFFC77A),w*.055f,Offset(w*.20f,h*.23f))
                for(i in 0..18) star(w*((i*.173f+.03f)%1f),h*(.08f+(i%5)*.13f),w*(.012f+(i%3)*.006f),Color.White.copy(.85f))
                // distant tiny spacecraft
                p(listOf(Offset(w*.12f,h*.59f),Offset(w*.23f,h*.55f),Offset(w*.27f,h*.59f),Offset(w*.22f,h*.63f)),Color(0xFFB8D9FF))
                drawLine(Color(0xFFB8D9FF),Offset(w*.08f,h*.59f),Offset(w*.02f,h*.59f),w*.012f)
            }
            "crystal" -> {
                drawCircle(Color(0xFFFFA8EF).copy(.20f),w*.28f,Offset(w*.52f,h*.48f))
                // jagged amethyst cave walls
                for(i in 0..5) {
                    val x=w*(.06f+i*.18f); val ht=h*(.48f+(i%3)*.10f)
                    p(listOf(Offset(x-w*.08f,h),Offset(x-w*.035f,ht),Offset(x,ht-h*.22f),Offset(x+w*.05f,ht),Offset(x+w*.10f,h)),if(i%2==0) Color(0xFF4C2A70) else Color(0xFF70428D))
                    p(listOf(Offset(x-w*.015f,ht-h*.06f),Offset(x,ht-h*.22f),Offset(x+w*.025f,ht-h*.02f)),Color(0xFFE6B7F3).copy(.8f))
                }
                for(i in 0..4) {
                    val x=w*(.16f+i*.17f)
                    p(listOf(Offset(x,h*.32f),Offset(x+w*.055f,h*.58f),Offset(x,h*.82f),Offset(x-w*.055f,h*.58f)),Color(0xFFB76ED0).copy(.85f))
                    drawLine(Color.White.copy(.75f),Offset(x,h*.35f),Offset(x,h*.76f),w*.012f)
                }
                drawPath(Path().apply { moveTo(0f,h*.88f);quadraticTo(w*.5f,h*.75f,w,h*.87f);lineTo(w,h);lineTo(0f,h);close() },Color(0xFF261A43))
            }
            "volcano" -> {
                drawRect(Color(0xFF4B202B).copy(.55f),Offset(0f,h*.40f),Size(w,h*.6f))
                // smoke plume
                cloud(w*.53f,h*.23f,w*.50f,Color(0xFF57404A).copy(.9f))
                cloud(w*.69f,h*.16f,w*.35f,Color(0xFF77606A).copy(.8f))
                mountain(w*.52f,h*.34f,w*.48f,h*.94f,Color(0xFF30232D))
                p(listOf(Offset(w*.43f,h*.36f),Offset(w*.50f,h*.43f),Offset(w*.56f,h*.78f),Offset(w*.62f,h*.91f),Offset(w*.55f,h*.47f),Offset(w*.51f,h*.40f)),Color(0xFFFF7B35))
                drawOval(Color(0xFFFFB34E),Offset(w*.43f,h*.32f),Size(w*.17f,h*.08f))
                for(i in 0..9) drawCircle(Color(0xFFFFB94F).copy(.8f),w*(.012f+(i%2)*.01f),Offset(w*((i*.119f+.08f)%1f),h*(.52f+(i%4)*.09f)))
            }
            "magic" -> {
                drawCircle(Color(0xFFB7A0FF).copy(.25f),w*.34f,Offset(w*.52f,h*.48f))
                // enchanted floating castle
                for(i in 0..3) drawRoundRect(Color(0xFF30265C),Offset(w*(.27f+i*.13f),h*(.45f-(i%2)*.08f)),Size(w*.12f,h*.42f),androidx.compose.ui.geometry.CornerRadius(w*.02f))
                for(i in 0..3) mountain(w*(.33f+i*.13f),h*(.30f-(i%2)*.07f),w*.09f,h*.51f,Color(0xFF6655A2))
                drawRoundRect(Color(0xFFFFD78A),Offset(w*.48f,h*.62f),Size(w*.07f,h*.25f),androidx.compose.ui.geometry.CornerRadius(w*.02f))
                for(i in 0..8) star(w*((i*.137f+.04f)%1f),h*(.12f+(i%4)*.11f),w*.018f,Color(0xFFE9D9FF))
                drawCircle(Color(0xFFFFD78A),w*.06f,Offset(w*.16f,h*.25f))
            }
            "legend" -> {
                drawCircle(Color(0xFFFFD99B),w*.12f,Offset(w*.78f,h*.24f))
                mountain(w*.23f,h*.26f,w*.36f,h*.91f,Color(0xFF56647A))
                mountain(w*.23f,h*.26f,w*.14f,h*.57f,Color(0xFFB7C0C8))
                // stone castle on a ridge
                drawPath(Path().apply { moveTo(0f,h*.79f);quadraticTo(w*.5f,h*.60f,w,h*.78f);lineTo(w,h);lineTo(0f,h);close() },Color(0xFF4B4D58))
                drawRect(Color(0xFF6D6870),Offset(w*.43f,h*.48f),Size(w*.30f,h*.32f))
                for(i in 0..2) drawRect(Color(0xFF8B8180),Offset(w*(.41f+i*.12f),h*.40f),Size(w*.07f,h*.14f))
                for(i in 0..2) drawRoundRect(Color(0xFFFFD28A),Offset(w*(.48f+i*.08f),h*.59f),Size(w*.035f,h*.07f),androidx.compose.ui.geometry.CornerRadius(w*.015f))
                drawLine(Color(0xFFE7D2A7),Offset(w*.72f,h*.42f),Offset(w*.81f,h*.28f),w*.012f)
            }
            "mystic" -> {
                // moonlit marsh and ancient standing stones
                drawCircle(Color(0xFFE8E0B8),w*.12f,Offset(w*.76f,h*.23f))
                drawCircle(Color(0xFF283D4D),w*.11f,Offset(w*.80f,h*.19f))
                for(i in 0..4) {
                    val x=w*(.13f+i*.18f)
                    drawRoundRect(Color(0xFF53666A),Offset(x,h*(.48f+(i%2)*.07f)),Size(w*.07f,h*.38f),androidx.compose.ui.geometry.CornerRadius(w*.025f))
                    drawRoundRect(Color(0xFF8C9A83).copy(.45f),Offset(x+w*.012f,h*(.50f+(i%2)*.07f)),Size(w*.018f,h*.32f),androidx.compose.ui.geometry.CornerRadius(w*.01f))
                }
                drawPath(Path().apply { moveTo(0f,h*.81f);quadraticTo(w*.5f,h*.68f,w,h*.82f);lineTo(w,h);lineTo(0f,h);close() },Color(0xFF142B36))
                for(i in 0..5) drawCircle(Color(0xFFB7D7A2).copy(.6f),w*.012f,Offset(w*((i*.19f+.06f)%1f),h*(.77f+(i%2)*.06f)))
                drawCircle(Color(0xFF8DD5B9).copy(.45f),w*.09f,Offset(w*.51f,h*.71f),style=Stroke(w*.012f))
            }
            "ancient" -> {
                drawCircle(Color(0xFFFFD38A),w*.13f,Offset(w*.78f,h*.25f))
                mountain(w*.25f,h*.40f,w*.42f,h*.92f,Color(0xFF795343))
                // ruined temple with broken columns
                drawRect(Color(0xFFB58A5C),Offset(w*.22f,h*.48f),Size(w*.56f,h*.10f))
                drawRect(Color(0xFFD5AD78),Offset(w*.18f,h*.44f),Size(w*.64f,h*.06f))
                for(i in 0..4) {
                    val x=w*(.25f+i*.12f)
                    drawRect(if(i==2) Color(0xFF8E684D) else Color(0xFFD0A675),Offset(x,h*.55f),Size(w*.055f,h*.32f))
                    for(j in 0..2) drawLine(Color(0xFF8B684F),Offset(x+w*.01f,h*(.59f+j*.08f)),Offset(x+w*.045f,h*(.59f+j*.08f)),w*.009f)
                }
                p(listOf(Offset(w*.18f,h*.44f),Offset(w*.28f,h*.33f),Offset(w*.38f,h*.44f)),Color(0xFFB58A5C))
                drawPath(Path().apply { moveTo(0f,h*.85f);quadraticTo(w*.5f,h*.73f,w,h*.85f);lineTo(w,h);lineTo(0f,h);close() },Color(0xFF654A3C))
            }
            "dream" -> {
                drawCircle(Color(0xFFFFD9EF),w*.13f,Offset(w*.78f,h*.23f))
                cloud(w*.26f,h*.38f,w*.42f,Color(0xFFFFD3E8).copy(.85f))
                cloud(w*.72f,h*.50f,w*.48f,Color(0xFFD5B9F2).copy(.85f))
                // giant luminous flowers
                for(i in 0..2) {
                    val x=w*(.22f+i*.29f); val y=h*(.73f-(i%2)*.08f)
                    for(a in 0..4) {
                        val angle=(a*1.2566f)
                        drawCircle(if(i%2==0) Color(0xFFFFB7D6) else Color(0xFFB8E8E2),w*.055f,Offset(x+kotlin.math.cos(angle)*w*.055f,y+kotlin.math.sin(angle)*h*.08f))
                    }
                    drawCircle(Color(0xFFFFE69A),w*.028f,Offset(x,y))
                    drawLine(Color(0xFF4E9C7D),Offset(x,y+h*.04f),Offset(x-w*.015f,h),w*.012f)
                }
                for(i in 0..7) star(w*((i*.137f+.04f)%1f),h*(.12f+(i%3)*.12f),w*.018f,Color.White)
            }
            "north" -> {
                drawCircle(Color(0xFFFFF0C8),w*.08f,Offset(w*.80f,h*.22f))
                // aurora curtains
                for(i in 0..4) {
                    val x=w*(.05f+i*.22f)
                    val aurora=Path().apply { moveTo(x,h*.02f); quadraticTo(x+w*.10f,h*.23f,x+w*.02f,h*.53f); quadraticTo(x-w*.03f,h*.34f,x-w*.05f,h*.10f); close() }
                    drawPath(aurora,Color(0xFF61E2C0).copy(.28f))
                }
                mountain(w*.28f,h*.33f,w*.43f,h*.91f,Color(0xFF254B6C))
                mountain(w*.28f,h*.33f,w*.16f,h*.62f,Color(0xFFD9F3F8))
                mountain(w*.77f,h*.45f,w*.35f,h*.92f,Color(0xFF183B5C))
                p(listOf(Offset(0f,h*.85f),Offset(w*.30f,h*.76f),Offset(w*.57f,h*.84f),Offset(w,h*.72f),Offset(w,h),Offset(0f,h)),Color(0xFFB5DDE8))
                drawLine(Color.White.copy(.7f),Offset(w*.12f,h*.91f),Offset(w*.38f,h*.85f),w*.012f)
            }
            "horizon" -> {
                drawCircle(Color(0xFFFFD08A),w*.15f,Offset(w*.74f,h*.39f))
                drawPath(Path().apply { moveTo(0f,h*.55f);lineTo(w,h*.55f);lineTo(w,h);lineTo(0f,h);close() },Color(0xFF286C75).copy(.6f))
                mountain(w*.18f,h*.40f,w*.30f,h*.77f,Color(0xFF31586A))
                mountain(w*.88f,h*.35f,w*.28f,h*.74f,Color(0xFF4E6D72))
                // winding river leading to the glowing horizon
                val river=Path().apply { moveTo(w*.42f,h);quadraticTo(w*.62f,h*.78f,w*.49f,h*.67f);quadraticTo(w*.42f,h*.60f,w*.55f,h*.55f);lineTo(w*.68f,h*.55f);quadraticTo(w*.54f,h*.70f,w*.72f,h);close() }
                drawPath(river,Color(0xFF9AD9D4).copy(.8f))
                drawLine(Color(0xFFFFE2AD),Offset(w*.74f,h*.40f),Offset(w*.74f,h*.76f),w*.018f)
                for(i in 0..4) drawLine(Color.White.copy(.25f),Offset(w*(.05f+i*.2f),h*.60f),Offset(w*(.18f+i*.17f),h*.60f),w*.009f)
            }
            "starlight" -> {
                drawCircle(Color(0xFFFFE8B2),w*.11f,Offset(w*.73f,h*.30f))
                drawCircle(Color(0xFF25345E),w*.105f,Offset(w*.77f,h*.27f))
                val points=listOf(Offset(w*.12f,h*.22f),Offset(w*.28f,h*.13f),Offset(w*.43f,h*.28f),Offset(w*.59f,h*.17f),Offset(w*.82f,h*.12f))
                points.forEach { star(it.x,it.y,w*.025f,Color(0xFFFFE7A6)) }
                for(i in 0 until points.lastIndex) drawLine(Color(0xFFFFE7A6).copy(.65f),points[i],points[i+1],w*.008f)
                drawCircle(Color(0xFF8E6BC4),w*.17f,Offset(w*.26f,h*.72f))
                drawCircle(Color(0xFFBCA0E5),w*.13f,Offset(w*.26f,h*.68f))
                drawOval(Color(0xFFFFE5B0).copy(.65f),Offset(w*.08f,h*.65f),Size(w*.39f,h*.12f),style=Stroke(w*.014f))
                for(i in 0..12) drawCircle(Color.White.copy(.8f),w*.009f,Offset(w*((i*.157f+.03f)%1f),h*(.08f+(i%5)*.13f)))
            }
            "echo" -> {
                // blue canyon, layered cliffs and visible sound ripples
                mountain(w*.17f,h*.15f,w*.36f,h*.96f,Color(0xFF36516C))
                mountain(w*.88f,h*.23f,w*.34f,h*.96f,Color(0xFF29435F))
                mountain(w*.17f,h*.37f,w*.20f,h*.96f,Color(0xFF58758A))
                mountain(w*.88f,h*.42f,w*.18f,h*.96f,Color(0xFF496A83))
                for(i in 0..3) drawArc(Color(0xFFB9E6F1).copy(.8f-i*.12f),210f,120f,false,Offset(w*(.34f-i*.04f),h*(.43f-i*.05f)),Size(w*(.35f+i*.08f),h*(.35f+i*.08f)),style=Stroke(w*.012f))
                drawPath(Path().apply { moveTo(w*.36f,h);quadraticTo(w*.51f,h*.69f,w*.64f,h);close() },Color(0xFF182D46))
                drawCircle(Color(0xFFFFE0A1),w*.035f,Offset(w*.51f,h*.63f))
            }
        }
        // Foreground vignette, fine framing and a soft glass highlight.
        drawRect(Brush.verticalGradient(listOf(Color.Transparent,Color.Black.copy(.20f)),startY=h*.58f,endY=h))
        drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(.15f),Color.Transparent)),Offset(0f,0f),Size(w,h*.34f),androidx.compose.ui.geometry.CornerRadius(w*.08f))
        drawRoundRect(Color.White.copy(.38f),Offset(1f,1f),Size(w-2f,h-2f),androidx.compose.ui.geometry.CornerRadius(w*.08f),style=Stroke(1.dp.toPx()))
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
