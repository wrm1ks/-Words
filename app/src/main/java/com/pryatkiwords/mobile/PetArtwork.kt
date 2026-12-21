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
            "snowfox" -> {
                // Снежок — белоснежный лисёнок в праздничном шарфе.
                drawPath(Path().apply { moveTo(30f,66f);quadraticTo(5f,65f,7f,84f);quadraticTo(20f,98f,43f,77f);close() },Color(0xFFB9D7EE))
                drawPath(Path().apply { moveTo(9f,82f);quadraticTo(20f,71f,39f,79f);quadraticTo(27f,94f,13f,90f);close() },Color.White)
                drawOval(Color(0xFFEAF6FF),Offset(24f,49f),Size(49f,32f));drawOval(Color.White,Offset(35f,59f),Size(30f,18f))
                drawPath(Path().apply { moveTo(57f,53f);quadraticTo(55f,34f,69f,31f);quadraticTo(86f,32f,89f,49f);quadraticTo(83f,65f,68f,62f);close() },Color(0xFFF4FAFF))
                drawPath(Path().apply { moveTo(59f,42f);quadraticTo(53f,17f,67f,12f);quadraticTo(77f,26f,73f,43f);close() },Color(0xFFB9D7EE))
                drawPath(Path().apply { moveTo(76f,42f);quadraticTo(81f,17f,95f,21f);quadraticTo(94f,39f,86f,50f);close() },Color(0xFFB9D7EE))
                drawPath(Path().apply { moveTo(63f,39f);lineTo(66f,20f);lineTo(70f,39f);close() },Color(0xFFFFB8C9))
                drawPath(Path().apply { moveTo(81f,40f);lineTo(89f,28f);lineTo(86f,44f);close() },Color(0xFFFFB8C9))
                drawOval(Color.White,Offset(70f,45f),Size(20f,18f));drawPath(Path().apply { moveTo(77f,53f);quadraticTo(87f,49f,95f,55f);quadraticTo(87f,64f,78f,61f);close() },Color.White)
                drawCircle(Color(0xFF293C58),2.8f,Offset(92f,55f));drawOval(Color(0xFF263B59),Offset(70f,43f),Size(5f,7f));drawCircle(Color.White,1.5f,Offset(72f,44f))
                drawRoundRect(Color(0xFFB82F4C),Offset(42f,57f),Size(29f,7f),androidx.compose.ui.geometry.CornerRadius(3f))
                drawPath(Path().apply { moveTo(59f,60f);lineTo(67f,73f);lineTo(58f,70f);close() },Color(0xFFE94D62))
                drawCircle(Color.White,2f,Offset(24f,36f));drawCircle(Color(0xFFFFE7A8),2f,Offset(84f,19f))
                drawLine(Color(0xFFFFE7A8),Offset(84f,12f),Offset(84f,26f),1.2f);drawLine(Color(0xFFFFE7A8),Offset(77f,19f),Offset(91f,19f),1.2f)
            }
            "gingerpenguin" -> {
                // Плюш — круглый пингвин с карамельным шарфом и новогодней шапкой.
                drawOval(Color(0xFF243B61),Offset(22f,28f),Size(56f,61f));drawOval(Color(0xFFFFF4E4),Offset(32f,43f),Size(36f,40f))
                drawOval(Color(0xFF243B61),Offset(12f,51f),Size(17f,29f));drawOval(Color(0xFF243B61),Offset(71f,51f),Size(17f,29f))
                drawPath(Path().apply { moveTo(42f,26f);quadraticTo(34f,12f,49f,7f);lineTo(69f,15f);lineTo(64f,30f);close() },Color(0xFFCC3D55))
                drawPath(Path().apply { moveTo(45f,18f);quadraticTo(54f,4f,68f,15f);lineTo(65f,21f);close() },Color(0xFFE75B68))
                drawCircle(Color.White,5f,Offset(68f,12f));drawCircle(Color(0xFFFFF4E4),3f,Offset(72f,9f))
                drawPath(Path().apply { moveTo(47f,49f);lineTo(62f,49f);lineTo(55f,58f);close() },Color(0xFFFFA84D))
                drawCircle(Color(0xFF111827),2.8f,Offset(43f,42f));drawCircle(Color(0xFF111827),2.8f,Offset(58f,42f))
                drawCircle(Color.White,1.1f,Offset(44f,41f));drawCircle(Color.White,1.1f,Offset(59f,41f))
                drawRoundRect(Color(0xFFFFB84E),Offset(33f,62f),Size(35f,7f),androidx.compose.ui.geometry.CornerRadius(3f))
                drawPath(Path().apply { moveTo(59f,65f);lineTo(66f,78f);lineTo(56f,73f);close() },Color(0xFFE88B32))
                drawOval(Color(0xFFFFA84D),Offset(28f,83f),Size(18f,6f));drawOval(Color(0xFFFFA84D),Offset(54f,83f),Size(18f,6f))
                drawCircle(Color.White.copy(.85f),2f,Offset(28f,33f));drawCircle(Color(0xFFFFE7A8),2f,Offset(79f,29f))
            }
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
            "axolotl" -> {
                // Аксолотль: водная саламандра с широкой головой, перистыми жабрами и хвостовым плавником.
                drawOval(Color(0xFF8ED9D7), Offset(12f,84f), Size(76f,7f))
                // Хвост с прозрачным плавниковым краем.
                drawPath(Path().apply {
                    moveTo(28f,60f); quadraticTo(8f,66f,5f,84f)
                    quadraticTo(25f,80f,42f,68f); close()
                }, Color(0xFFFFB4C9))
                drawPath(Path().apply {
                    moveTo(9f,79f); quadraticTo(17f,69f,35f,64f)
                    quadraticTo(24f,78f,9f,79f); close()
                }, Color(0xFFFFE1E9))
                // Четыре короткие лапки.
                drawPath(Path().apply { moveTo(31f,64f); quadraticTo(20f,70f,19f,80f); lineTo(31f,77f); lineTo(39f,67f); close() }, body)
                drawPath(Path().apply { moveTo(61f,64f); quadraticTo(73f,70f,76f,80f); lineTo(64f,77f); lineTo(56f,67f); close() }, body)
                drawPath(Path().apply { moveTo(37f,72f); quadraticTo(30f,79f,34f,87f); lineTo(45f,82f); lineTo(47f,73f); close() }, light)
                drawPath(Path().apply { moveTo(57f,72f); quadraticTo(65f,79f,61f,87f); lineTo(50f,82f); lineTo(48f,73f); close() }, light)
                // Мягкое вытянутое тело и светлое брюшко.
                drawOval(body, Offset(23f,47f), Size(53f,31f))
                drawOval(light, Offset(31f,61f), Size(38f,15f))
                // Голова широкая, слегка приплюснутая.
                drawOval(body, Offset(24f,29f), Size(54f,38f))
                drawOval(light, Offset(31f,49f), Size(40f,17f))
                // Три ветвистые жабры с каждой стороны: стержень и тонкие лепестки.
                for (side in listOf(-1f, 1f)) {
                    val rootX = if (side < 0f) 28f else 74f
                    val direction = side
                    for (i in 0..2) {
                        val y = 39f + i * 7f
                        val endX = rootX + direction * (13f + (i % 2) * 2f)
                        drawLine(Color(0xFFB94F83), Offset(rootX, y), Offset(endX, y - 5f), 2.3f)
                        drawLine(Color(0xFFFF8FB5), Offset(endX, y - 5f), Offset(endX + direction * 4f, y - 10f), 2.1f)
                        drawLine(Color(0xFFFF8FB5), Offset(endX, y - 5f), Offset(endX + direction * 5f, y - 3f), 2.1f)
                        drawLine(Color(0xFFFFC1D5), Offset(rootX, y + 1f), Offset(endX + direction * 2f, y + 4f), 1.5f)
                    }
                }
                // Глаза, маленькая улыбка и ноздри.
                drawCircle(Color(0xFF63364E), 3.2f, Offset(40f,44f))
                drawCircle(Color(0xFF63364E), 3.2f, Offset(62f,44f))
                drawCircle(Color.White, 1.2f, Offset(41f,43f))
                drawCircle(Color.White, 1.2f, Offset(63f,43f))
                drawCircle(Color(0xFF8B526A), 1.1f, Offset(47f,54f))
                drawCircle(Color(0xFF8B526A), 1.1f, Offset(55f,54f))
                drawPath(Path().apply {
                    moveTo(46f,57f); quadraticTo(51f,62f,56f,57f)
                }, Color(0xFF9C4B78), style=Stroke(1.4f))
                // Нежные пятнышки и блики влажной кожи.
                listOf(Offset(34f,35f),Offset(48f,32f),Offset(66f,36f),Offset(30f,57f),Offset(70f,58f)).forEach {
                    drawCircle(Color(0xFFFFD5E4), 1.5f, it)
                }
                drawOval(Color.White.copy(alpha=.28f), Offset(36f,31f), Size(15f,5f))
            }
            "dragon","kitsune","littlegriffin","fox" -> {
                if (petId == "fox") {
                    // Рыжик: более натуралистичный молодой рыжий лис с выразительной шерстью.
                    // Пушистый хвост с характерным светлым кончиком.
                    drawPath(Path().apply {
                        moveTo(31f,65f); quadraticTo(7f,61f,5f,79f)
                        quadraticTo(2f,94f,19f,94f); quadraticTo(39f,92f,45f,73f)
                        quadraticTo(41f,64f,31f,65f); close()
                    }, dark)
                    drawPath(Path().apply {
                        moveTo(8f,81f); quadraticTo(12f,65f,30f,68f)
                        quadraticTo(42f,72f,39f,83f); quadraticTo(28f,94f,13f,89f); close()
                    }, body)
                    drawPath(Path().apply {
                        moveTo(8f,83f); quadraticTo(20f,76f,37f,82f)
                        quadraticTo(29f,94f,13f,90f); close()
                    }, Color(0xFFFFF0D8))
                    // Основной корпус и кремовая грудка.
                    drawOval(body, Offset(24f,49f), Size(49f,31f))
                    drawPath(Path().apply {
                        moveTo(44f,53f); quadraticTo(58f,53f,66f,68f)
                        quadraticTo(56f,82f,39f,77f); quadraticTo(35f,65f,44f,53f); close()
                    }, Color(0xFFFFE6C7))
                    // Шея и голова.
                    drawPath(Path().apply {
                        moveTo(57f,53f); quadraticTo(55f,38f,67f,34f)
                        quadraticTo(82f,34f,85f,49f); quadraticTo(81f,62f,68f,62f); close()
                    }, body)
                    // Уши с тёмными наружными кончиками и тёплой внутренней шерстью.
                    drawPath(Path().apply {
                        moveTo(59f,43f); quadraticTo(54f,20f,68f,14f)
                        quadraticTo(76f,27f,73f,43f); close()
                    }, dark)
                    drawPath(Path().apply {
                        moveTo(63f,38f); quadraticTo(61f,24f,68f,21f)
                        lineTo(70f,39f); close()
                    }, Color(0xFFFFB18D))
                    drawPath(Path().apply {
                        moveTo(75f,42f); quadraticTo(79f,19f,94f,21f)
                        quadraticTo(94f,39f,86f,51f); close()
                    }, dark)
                    drawPath(Path().apply {
                        moveTo(81f,40f); quadraticTo(85f,27f,90f,27f)
                        lineTo(86f,44f); close()
                    }, Color(0xFFFFB18D))
                    // Белые щёки, вытянутая мордочка и тёмный нос.
                    drawPath(Path().apply {
                        moveTo(67f,48f); quadraticTo(78f,43f,91f,52f)
                        quadraticTo(88f,66f,75f,66f); quadraticTo(65f,61f,67f,48f); close()
                    }, Color(0xFFFFEBD6))
                    drawPath(Path().apply {
                        moveTo(77f,54f); quadraticTo(86f,50f,94f,55f)
                        quadraticTo(89f,64f,79f,62f); close()
                    }, Color(0xFFFFF7E9))
                    drawCircle(Color(0xFF38252A), 3f, Offset(92f,55f))
                    drawCircle(Color.White.copy(alpha=.8f), 1f, Offset(93f,54f))
                    // Глаза и блики.
                    drawOval(Color(0xFF3B261F), Offset(70f,44f), Size(5f,7f))
                    drawCircle(Color.White, 1.5f, Offset(72f,45f))
                    // Небольшая улыбка и усы.
                    drawLine(dark, Offset(84f,62f), Offset(82f,65f), 1.4f)
                    drawLine(dark, Offset(82f,65f), Offset(78f,64f), 1.2f)
                    drawLine(dark.copy(alpha=.65f), Offset(78f,59f), Offset(66f,57f), .8f)
                    drawLine(dark.copy(alpha=.65f), Offset(79f,62f), Offset(67f,63f), .8f)
                    // Лапы с тёмными аккуратными носочками.
                    drawPath(Path().apply {
                        moveTo(34f,70f); quadraticTo(30f,78f,32f,87f)
                        quadraticTo(40f,91f,44f,85f); lineTo(45f,73f); close()
                    }, body)
                    drawPath(Path().apply {
                        moveTo(54f,72f); quadraticTo(51f,80f,54f,88f)
                        quadraticTo(62f,91f,66f,85f); lineTo(65f,72f); close()
                    }, body)
                    drawOval(Color(0xFF4A302A), Offset(30f,84f), Size(15f,6f))
                    drawOval(Color(0xFF4A302A), Offset(52f,84f), Size(16f,6f))
                    // Тонкие пряди, контуры шерсти и светлые отметины.
                    listOf(
                        Offset(31f,53f) to Offset(40f,58f),
                        Offset(39f,50f) to Offset(47f,55f),
                        Offset(48f,51f) to Offset(55f,56f),
                        Offset(56f,55f) to Offset(62f,60f),
                        Offset(35f,62f) to Offset(44f,65f),
                        Offset(47f,64f) to Offset(55f,67f)
                    ).forEach { (a,b) -> drawLine(Color(0xFFFFC184), a, b, 1.2f) }
                    drawPath(Path().apply {
                        moveTo(58f,51f); quadraticTo(62f,46f,67f,48f)
                        lineTo(63f,55f); close()
                    }, Color(0xFFFFD29B))
                    drawCircle(Color(0xFFFFE5B9), 1.7f, Offset(27f,58f))
                    drawCircle(Color(0xFFFFE5B9), 1.4f, Offset(44f,73f))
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
    "snowfox"->listOf(Color(0xFFEAF6FF),Color.White,Color(0xFF789AB8),Color(0xFFFFE7A8))
    "gingerpenguin"->listOf(Color(0xFF243B61),Color(0xFFFFF4E4),Color(0xFF111827),Color(0xFFFFB84E))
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
