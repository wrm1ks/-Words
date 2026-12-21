package com.pryatkiwords.mobile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** Complete native vector pet illustrations on a 100x100 design grid. */
@Composable
fun PetArtwork(petId: String, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    Canvas(modifier.size(size)) {
        val scale = min(this.size.width, this.size.height) / 100f
        drawContext.transform.scale(scale, scale, Offset.Zero)
        val p = colors(petId); val body=p[0]; val light=p[1]; val dark=p[2]; val glow=p[3]
        drawOval(Color(0x332D1D68), Offset(17f,85f), Size(66f,8f))
        drawCircle(glow.copy(alpha=.18f), 44f, Offset(50f,49f))
        when (petId) {
            "cloudcat" -> {
                listOf(Offset(27f,51f),Offset(37f,38f),Offset(51f,34f),Offset(66f,40f),Offset(76f,53f),Offset(31f,65f),Offset(68f,66f)).forEach { drawCircle(light,14f,it) }
                drawOval(body,Offset(22f,42f),Size(56f,38f))
                drawPath(Path().apply { moveTo(29f,43f); quadraticTo(18f,13f,42f,28f); lineTo(45f,46f); close() },body)
                drawPath(Path().apply { moveTo(57f,45f); quadraticTo(61f,13f,79f,29f); lineTo(69f,48f); close() },body)
                drawOval(light,Offset(24f,68f),Size(22f,13f)); drawOval(light,Offset(55f,68f),Size(22f,13f))
                drawPath(Path().apply { moveTo(70f,70f); quadraticTo(94f,75f,82f,85f) },light,style=Stroke(7f))
                drawCircle(dark,5f,Offset(42f,53f)); drawCircle(dark,5f,Offset(59f,53f))
                drawCircle(glow,2f,Offset(43f,52f)); drawCircle(glow,2f,Offset(60f,52f))
                drawCircle(Color(0xFFFF9DBF),3f,Offset(50f,61f))
                drawCircle(Color.White,2f,Offset(39f,48f)); drawCircle(Color.White,2f,Offset(56f,48f))
                drawCircle(light,5f,Offset(12f,25f)); drawCircle(light,4f,Offset(88f,22f))
            }
            "starwhale","dolphin" -> {
                drawOval(body,Offset(17f,30f),Size(66f,48f))
                drawOval(light,Offset(27f,55f),Size(47f,20f))
                if (petId == "dolphin") {
                    drawPath(Path().apply { moveTo(32f,64f); quadraticTo(14f,86f,8f,73f); quadraticTo(22f,63f,38f,57f); close() },body)
                    drawPath(Path().apply { moveTo(66f,52f); quadraticTo(91f,45f,89f,66f); quadraticTo(76f,63f,66f,59f); close() },light)
                    drawPath(Path().apply { moveTo(42f,37f); quadraticTo(35f,19f,53f,25f); lineTo(55f,40f); close() },body)
                    drawCircle(dark,3f,Offset(68f,45f))
                } else {
                    drawPath(Path().apply { moveTo(39f,68f); quadraticTo(19f,91f,15f,78f); quadraticTo(23f,67f,42f,60f); close() },body)
                    drawPath(Path().apply { moveTo(61f,68f); quadraticTo(81f,91f,85f,78f); quadraticTo(77f,67f,58f,60f); close() },body)
                    repeat(7) { drawCircle(Color(0xFFFFE58A),2.5f,Offset(28f+it*7f,38f+(it%3)*7f)) }
                    drawCircle(glow,5f,Offset(49f,19f)); drawCircle(glow,3f,Offset(61f,24f))
                    drawCircle(dark,3f,Offset(67f,46f))
                }
                drawCircle(Color.White,1.5f,Offset(69f,44f))
            }
            "phoenix" -> {
                drawPath(Path().apply { moveTo(44f,52f); quadraticTo(7f,8f,5f,35f); quadraticTo(16f,62f,44f,66f); close() },body)
                drawPath(Path().apply { moveTo(56f,52f); quadraticTo(93f,8f,95f,35f); quadraticTo(84f,62f,56f,66f); close() },body)
                repeat(4){drawLine(glow,Offset(13f+it*7f,28f+it*7f),Offset(43f,60f),3f);drawLine(glow,Offset(87f-it*7f,28f+it*7f),Offset(57f,60f),3f)}
                drawOval(body,Offset(39f,39f),Size(22f,37f)); drawCircle(light,10f,Offset(50f,39f))
                drawPath(Path().apply { moveTo(45f,31f); quadraticTo(32f,8f,49f,20f); quadraticTo(57f,3f,58f,29f); close() },glow)
                drawPath(Path().apply { moveTo(44f,69f); quadraticTo(20f,91f,41f,90f); quadraticTo(50f,78f,61f,90f); quadraticTo(77f,91f,57f,68f); close() },glow)
                drawCircle(dark,2.5f,Offset(56f,40f))
            }
            "crystaldeer" -> {
                drawOval(body,Offset(22f,48f),Size(54f,29f)); drawLine(body,Offset(64f,62f),Offset(69f,39f),11f)
                drawCircle(light,11f,Offset(71f,35f))
                listOf(34f,46f,62f,72f).forEach{drawLine(dark,Offset(it,69f),Offset(it-2f,89f),4f)}
                drawLine(glow,Offset(67f,28f),Offset(60f,9f),3f);drawLine(glow,Offset(60f,18f),Offset(50f,12f),2.5f);drawLine(glow,Offset(60f,18f),Offset(67f,7f),2.5f)
                drawLine(glow,Offset(76f,28f),Offset(83f,9f),3f);drawLine(glow,Offset(83f,18f),Offset(92f,12f),2.5f);drawLine(glow,Offset(83f,18f),Offset(77f,7f),2.5f)
                drawCircle(dark,2f,Offset(75f,34f));repeat(4){drawCircle(glow,2f,Offset(32f+it*11f,54f+(it%2)*7f))}
            }
            "dragon","kitsune","littlegriffin","fox" -> {
                if (petId == "fox") {
                    // Рыжик: redesigned as a fluffy young red fox with a large brush tail.
                    drawPath(Path().apply {
                        moveTo(29f,64f); quadraticTo(2f,67f,5f,88f)
                        quadraticTo(10f,98f,27f,88f); quadraticTo(40f,81f,42f,67f); close()
                    },dark)
                    drawPath(Path().apply {
                        moveTo(9f,84f); quadraticTo(5f,65f,28f,65f)
                        quadraticTo(39f,72f,34f,83f); quadraticTo(22f,91f,9f,84f); close()
                    },body)
                    drawPath(Path().apply {
                        moveTo(9f,83f); quadraticTo(17f,77f,30f,81f)
                        quadraticTo(23f,91f,11f,89f); close()
                    },light)
                    drawOval(body,Offset(22f,48f),Size(51f,32f))
                    drawPath(Path().apply {
                        moveTo(29f,68f); quadraticTo(44f,61f,62f,69f)
                        quadraticTo(55f,79f,37f,78f); close()
                    },light)
                    drawOval(light,Offset(31f,65f),Size(36f,14f))
                    drawPath(Path().apply {
                        moveTo(58f,43f); quadraticTo(58f,20f,72f,18f)
                        lineTo(81f,42f); quadraticTo(72f,54f,58f,53f); close()
                    },body)
                    drawPath(Path().apply {
                        moveTo(65f,37f); lineTo(72f,24f); lineTo(76f,42f)
                        quadraticTo(71f,47f,65f,45f); close()
                    },light)
                    drawPath(Path().apply {
                        moveTo(74f,42f); quadraticTo(80f,20f,91f,23f)
                        lineTo(88f,49f); quadraticTo(83f,56f,74f,52f); close()
                    },body)
                    drawPath(Path().apply {
                        moveTo(81f,42f); lineTo(87f,31f); lineTo(85f,48f); close()
                    },light)
                    drawOval(light,Offset(65f,47f),Size(23f,17f))
                    drawPath(Path().apply {
                        moveTo(70f,53f); quadraticTo(79f,47f,88f,54f)
                        quadraticTo(84f,65f,75f,64f); quadraticTo(68f,62f,70f,53f); close()
                    },light)
                    drawOval(Color(0xFFFFE9CF),Offset(72f,54f),Size(16f,10f))
                    drawCircle(dark,2.7f,Offset(70f,47f))
                    drawCircle(Color.White,1.1f,Offset(71f,46f))
                    drawCircle(dark,2.5f,Offset(86f,54f))
                    drawPath(Path().apply {
                        moveTo(77f,58f); quadraticTo(80f,55f,83f,58f)
                        quadraticTo(81f,62f,79f,61f); close()
                    },Color(0xFF59313A))
                    drawLine(dark,Offset(80f,61f),Offset(80f,64f),1.5f)
                    drawLine(dark,Offset(80f,64f),Offset(76f,66f),1.2f)
                    drawLine(dark,Offset(80f,64f),Offset(84f,66f),1.2f)
                    drawOval(light,Offset(34f,70f),Size(15f,8f))
                    drawOval(light,Offset(52f,70f),Size(14f,8f))
                    drawLine(dark,Offset(39f,75f),Offset(38f,86f),4f)
                    drawLine(dark,Offset(62f,75f),Offset(62f,86f),4f)
                    drawOval(light,Offset(31f,83f),Size(15f,5f))
                    drawOval(light,Offset(55f,83f),Size(15f,5f))
                    // Soft fur tufts and warm highlights.
                    drawPath(Path().apply { moveTo(31f,48f); quadraticTo(38f,40f,44f,48f); lineTo(39f,54f); close() },light)
                    drawPath(Path().apply { moveTo(46f,47f); quadraticTo(54f,40f,59f,49f); lineTo(53f,54f); close() },light)
                    drawCircle(Color(0xFFFFE8B8),2f,Offset(26f,54f))
                    drawCircle(Color(0xFFFFE8B8),1.5f,Offset(48f,59f))
                } else {
                    drawOval(body,Offset(22f,47f),Size(50f,30f)); drawCircle(light,13f,Offset(69f,42f))
                    drawPath(Path().apply{moveTo(61f,34f);lineTo(59f,17f);lineTo(71f,32f);close()},body)
                    drawPath(Path().apply{moveTo(70f,33f);lineTo(81f,20f);lineTo(78f,40f);close()},body)
                    listOf(31f,43f,60f,70f).forEach{drawLine(dark,Offset(it,69f),Offset(it-1f,87f),5f)}
                    drawPath(Path().apply{moveTo(26f,58f);quadraticTo(3f,64f,12f,82f);quadraticTo(29f,78f,35f,64f);close()},glow)
                    drawCircle(dark,2.5f,Offset(73f,41f));drawCircle(Color.White,1f,Offset(74f,40f))
                    if(petId=="dragon"){drawPath(Path().apply{moveTo(43f,48f);lineTo(49f,27f);lineTo(57f,49f);close()},glow);drawPath(Path().apply{moveTo(45f,39f);lineTo(24f,24f);lineTo(34f,51f);close()},light)}
                    if(petId=="kitsune"){
                        repeat(5){i -> val y=42f+i*5f; drawPath(Path().apply{moveTo(27f,60f);quadraticTo(2f,y-18f,8f,y-30f);quadraticTo(27f,y-13f,35f,58f);close()},if(i%2==0) light else glow)}
                        drawCircle(Color(0xFFFFF1D1),7f,Offset(72f,43f))
                    }
                    if(petId=="littlegriffin"){
                        drawPath(Path().apply{moveTo(35f,49f);quadraticTo(12f,15f,44f,30f);quadraticTo(53f,38f,49f,54f);close()},light)
                        drawPath(Path().apply{moveTo(42f,43f);quadraticTo(26f,14f,48f,22f);lineTo(55f,47f);close()},glow)
                        drawPath(Path().apply{moveTo(65f,34f);lineTo(73f,19f);lineTo(80f,39f);close()},light)
                    }
                }
            }
            else -> {
                drawOval(body,Offset(23f,28f),Size(54f,56f));drawOval(light,Offset(32f,54f),Size(36f,26f))
                drawOval(body,Offset(16f,49f),Size(16f,25f));drawOval(body,Offset(68f,49f),Size(16f,25f))
                drawOval(dark,Offset(34f,78f),Size(14f,8f));drawOval(dark,Offset(53f,78f),Size(14f,8f))
                drawCircle(light,18f,Offset(50f,38f))
                when(petId){
                    "owl"->{drawPath(Path().apply{moveTo(34f,29f);lineTo(30f,10f);lineTo(46f,25f);close()},body);drawPath(Path().apply{moveTo(55f,25f);lineTo(71f,10f);lineTo(66f,30f);close()},body)}
                    "cat"->{drawPath(Path().apply{moveTo(33f,29f);lineTo(30f,9f);lineTo(47f,25f);close()},body);drawPath(Path().apply{moveTo(54f,25f);lineTo(72f,9f);lineTo(67f,30f);close()},body)}
                    "penguin"->drawOval(light,Offset(35f,43f),Size(30f,36f))
                    "panda"->{drawCircle(dark,7f,Offset(36f,26f));drawCircle(dark,7f,Offset(64f,26f));drawOval(dark,Offset(36f,34f),Size(11f,14f));drawOval(dark,Offset(53f,34f),Size(11f,14f))}
                    "unicorn"->{drawPath(Path().apply{moveTo(48f,25f);lineTo(55f,3f);lineTo(61f,27f);close()},glow);drawPath(Path().apply{moveTo(33f,29f);lineTo(30f,11f);lineTo(47f,26f);close()},body)}
                    "axolotl"->{listOf(Offset(18f,31f),Offset(13f,40f),Offset(82f,31f),Offset(87f,40f)).forEach{drawCircle(glow,6f,it)}}
                    "robot"->{drawRoundRect(dark,Offset(30f,20f),Size(40f,39f),androidx.compose.ui.geometry.CornerRadius(8f));drawLine(glow,Offset(50f,20f),Offset(50f,9f),3f);drawCircle(glow,4f,Offset(50f,7f))}
                    "turtle"->{drawOval(dark,Offset(23f,35f),Size(54f,39f),style=Stroke(5f));drawCircle(light,9f,Offset(79f,58f))}
                    "hamster"->{drawCircle(light,8f,Offset(31f,40f));drawCircle(light,8f,Offset(69f,40f))}
                }
                drawCircle(dark,2.5f,Offset(43f,39f));drawCircle(dark,2.5f,Offset(57f,39f))
                drawCircle(Color.White,1f,Offset(44f,38f));drawCircle(Color.White,1f,Offset(58f,38f))
                drawOval(glow,Offset(47f,46f),Size(6f,4f));drawLine(dark,Offset(50f,49f),Offset(50f,53f),1.5f)
                drawLine(dark,Offset(50f,53f),Offset(45f,55f),1.5f);drawLine(dark,Offset(50f,53f),Offset(55f,55f),1.5f)
            }
        }
        drawCircle(Color.White.copy(alpha=.55f),2f,Offset(30f,30f))
        drawContext.transform.scale(1f/scale,1f/scale,Offset.Zero)
    }
}

private fun colors(id:String):List<Color> = when(id){
    "cloudcat","cat"->listOf(Color(0xFFE5F4FF),Color.White,Color(0xFF414B9B),Color(0xFF83DFFF))
    "starwhale","dolphin"->listOf(Color(0xFF3977D8),Color(0xFFBDEEFF),Color(0xFF183D86),Color(0xFFFFD978))
    "crystaldeer"->listOf(Color(0xFF65CFEA),Color(0xFFD8FFFF),Color(0xFF2876A6),Color(0xFFB7A2FF))
    "phoenix"->listOf(Color(0xFFFF8B32),Color(0xFFFFD65B),Color(0xFFB73525),Color(0xFFFFE9A0))
    "dragon"->listOf(Color(0xFF7852D6),Color(0xFFC4A5FF),Color(0xFF33205F),Color(0xFF63E4E8))
    "kitsune","fox"->listOf(Color(0xFFF08A43),Color(0xFFFFD4A0),Color(0xFF813B2C),Color(0xFFFFF1D1))
    "littlegriffin"->listOf(Color(0xFFB77C42),Color(0xFFFFD99A),Color(0xFF633C2A),Color(0xFFFFC45B))
    "owl"->listOf(Color(0xFF9B704E),Color(0xFFFFE1A6),Color(0xFF503B37),Color(0xFFFFC45B))
    "penguin"->listOf(Color(0xFF435B83),Color(0xFFF7FBFF),Color(0xFF1F2C49),Color(0xFFFFB45C))
    "panda"->listOf(Color(0xFF343744),Color.White,Color(0xFF181A24),Color(0xFF79C99A))
    "robot"->listOf(Color(0xFF7E8CA8),Color(0xFFDDEBFF),Color(0xFF303C5C),Color(0xFF63E4E8))
    "axolotl"->listOf(Color(0xFFFFA6C8),Color(0xFFFFE0ED),Color(0xFF9C4B78),Color(0xFF8EEBFF))
    "turtle"->listOf(Color(0xFF69B979),Color(0xFFC5ED9C),Color(0xFF356A48),Color(0xFF9FE8C2))
    "unicorn"->listOf(Color(0xFFF4E8FF),Color.White,Color(0xFF7654A9),Color(0xFFFF9CD6))
    "hamster"->listOf(Color(0xFFC98D61),Color(0xFFFFE2C2),Color(0xFF75472F),Color(0xFFFFB0C7))
    else->listOf(Color(0xFF8B82D9),Color(0xFFE2DDFF),Color(0xFF38316F),Color(0xFF72E4E8))
}
