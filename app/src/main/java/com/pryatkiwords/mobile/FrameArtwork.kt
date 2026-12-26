package com.pryatkiwords.mobile

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Draws the actual frame shape and its visual accents; no emoji placeholders. */
@Composable
fun FrameArtwork(
    frameId: String,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    circular: Boolean = false
) {
    val color = frameColor(frameId)
    val animated = frameId in setOf("cosmic","prism","inferno","stardust","emerald","royalblue","newyear_classic","newyear_aurora")
    val transition = rememberInfiniteTransition(label = "frameParticles")
    val phase by transition.animateFloat(initialValue = 0f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(16000, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "particlePhase")
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val inset = w * .09f
        val stroke = (w * .075f).coerceAtLeast(2f)

        if (frameId == "newyear_classic") {
            val red = Color(0xFFB72F48)
            val deepRed = Color(0xFF641D36)
            val gold = Color(0xFFFFD66E)
            val ivory = Color(0xFFFFF0C2)
            if (circular) {
                // Transparent center keeps the equipped pet visible beneath the circular frame.
                drawCircle(deepRed, radius = w * .485f, style = Stroke(w * .075f))
                drawCircle(Brush.sweepGradient(listOf(gold, ivory, Color(0xFFB77A25), gold)), radius = w * .445f, style = Stroke(w * .095f))
                drawCircle(red, radius = w * .365f, style = Stroke(w * .075f))
                drawCircle(ivory.copy(alpha = .8f), radius = w * .315f, style = Stroke(w * .018f))
                listOf(Offset(.5f,.055f),Offset(.945f,.5f),Offset(.5f,.945f),Offset(.055f,.5f)).forEach { p ->
                    val center = Offset(w*p.x,h*p.y)
                    drawCircle(gold, w * .052f, center)
                    drawCircle(red, w * .027f, center)
                }
            } else {
                drawRoundRect(deepRed, Offset(w*.035f,h*.035f), Size(w*.93f,h*.93f), CornerRadius(w*.22f))
                drawRoundRect(Brush.linearGradient(listOf(gold, ivory, Color(0xFFB77A25), gold)), Offset(w*.075f,h*.075f), Size(w*.85f,h*.85f), CornerRadius(w*.19f), style=Stroke(w*.09f))
                drawRoundRect(red, Offset(w*.17f,h*.17f), Size(w*.66f,h*.66f), CornerRadius(w*.14f), style=Stroke(w*.055f))
                drawRoundRect(ivory.copy(alpha=.85f), Offset(w*.235f,h*.235f), Size(w*.53f,h*.53f), CornerRadius(w*.11f), style=Stroke(w*.018f))
                drawRoundRect(gold, Offset(w*.42f,h*.035f), Size(w*.16f,h*.13f), CornerRadius(w*.035f))
                drawCircle(red, w*.045f, Offset(w*.5f,h*.10f))
            }
            val ornaments = if (circular) listOf(Offset(.5f,.055f),Offset(.945f,.5f),Offset(.5f,.945f),Offset(.055f,.5f)) else listOf(Offset(.15f,.15f),Offset(.85f,.15f),Offset(.15f,.85f),Offset(.85f,.85f))
            ornaments.forEachIndexed { index, p ->
                val center = Offset(p.x*w,p.y*h)
                drawCircle(gold, w*.055f, center)
                drawCircle(if(index%2==0) red else Color(0xFF26734D), w*.032f, center)
                drawCircle(ivory, w*.012f, Offset(center.x-w*.018f,center.y-w*.018f))
            }
            // Subtle twinkles keep the festive frame animated without moving its outline.
            val sparklePoints = if (circular) {
                listOf(Offset(.5f,.07f),Offset(.93f,.5f),Offset(.5f,.93f),Offset(.07f,.5f),
                    Offset(.22f,.22f),Offset(.78f,.22f),Offset(.22f,.78f),Offset(.78f,.78f))
            } else {
                listOf(Offset(.12f,.12f),Offset(.5f,.08f),Offset(.88f,.12f),Offset(.92f,.5f),
                    Offset(.88f,.88f),Offset(.5f,.92f),Offset(.12f,.88f),Offset(.08f,.5f))
            }
            sparklePoints.forEachIndexed { index, point ->
                val pulse = .22f + .72f * (.5f + .5f * kotlin.math.sin((phase * 6.28318f + index * .83f).toDouble()).toFloat())
                val center = Offset(point.x*w, point.y*h)
                drawCircle(ivory.copy(alpha=pulse), w*.018f, center)
                drawCircle(gold.copy(alpha=pulse*.8f), w*.034f, center, style=Stroke(w*.009f))
            }
            // Tiny evergreen sprigs make this a festive ornament, not a standard outline.
            if (!circular) {
                for (side in listOf(.12f,.88f)) {
                    val x=w*side
                    drawLine(Color(0xFF3B9B68),Offset(x-w*.045f,h*.5f),Offset(x+w*.045f,h*.5f),w*.025f)
                    drawCircle(Color(0xFF3B9B68),w*.035f,Offset(x-w*.025f,h*.47f))
                    drawCircle(Color(0xFF3B9B68),w*.035f,Offset(x+w*.025f,h*.53f))
                }
            }
        } else if (frameId == "newyear_aurora") {
            val aurora = Brush.sweepGradient(listOf(Color(0xFF53DDE0),Color(0xFFB58BFF),Color(0xFFFFD77A),Color(0xFF66E6B7),Color(0xFF53DDE0)))
            val glow = Brush.linearGradient(listOf(Color(0xFF173B67),Color(0xFF4A3C83),Color(0xFF176D75)))
            if (circular) {
                // Draw only the border; a filled center would cover the equipped pet.
                drawCircle(glow, radius=w*.485f, style=Stroke(w*.075f))
                drawCircle(aurora, radius=w*.445f, style=Stroke(w*.12f))
                drawCircle(Color(0xFFBDFBFF).copy(alpha=.85f), radius=w*.365f, style=Stroke(w*.025f))
                drawCircle(Color.White.copy(alpha=.55f), radius=w*.325f, style=Stroke(w*.012f))
            } else {
                drawRoundRect(glow, Offset(w*.035f,h*.035f), Size(w*.93f,h*.93f), CornerRadius(w*.22f))
                drawRoundRect(aurora, Offset(w*.075f,h*.075f), Size(w*.85f,h*.85f), CornerRadius(w*.19f), style=Stroke(w*.11f))
                drawRoundRect(Color(0xFFBDFBFF).copy(alpha=.9f), Offset(w*.18f,h*.18f), Size(w*.64f,h*.64f), CornerRadius(w*.14f), style=Stroke(w*.025f))
                drawRoundRect(Color.White.copy(alpha=.45f), Offset(w*.235f,h*.235f), Size(w*.53f,h*.53f), CornerRadius(w*.11f), style=Stroke(w*.012f))
            }
            // Aurora particles radiate outward from the frame edge in colored circular waves.
            val cx = w * .5f
            val cy = h * .5f
            val colors = listOf(Color(0xFF53DDE0),Color(0xFFB58BFF),Color(0xFFFFD77A),Color(0xFF66E6B7))
            repeat(28) { i ->
                val angle = i * (Math.PI * 2.0 / 28.0) + phase * (Math.PI * 2.0)
                val travel = .5f + .5f * kotlin.math.sin((phase * 6.28318f + (i % 4) * 1.5708f).toDouble()).toFloat()
                val baseRadius = if(circular) w*.455f else w*.44f
                val radius = baseRadius + travel * w*.18f
                val dot = w * (.012f + (1f-travel)*.018f)
                val center = Offset(cx + kotlin.math.cos(angle).toFloat()*radius, cy + kotlin.math.sin(angle).toFloat()*radius)
                val color = colors[i%colors.size]
                drawCircle(color.copy(alpha=(1f-travel)*.72f),dot*2.2f,center)
                drawCircle(color.copy(alpha=(1f-travel)*.95f),dot,center)
            }
            repeat(10) { i ->
                val x = i * 29f / 10f + 50f + 18f * kotlin.math.sin((phase * 6.28318f + i * .91f).toDouble()).toFloat()
                val y = i * 43f / 10f + 50f + 22f * kotlin.math.cos((phase * 6.28318f + i * .73f).toDouble()).toFloat()
                val r = w*(.012f+(i%3)*.004f)
                val sparkle = if(i%3==0) Color(0xFFFFE6A1) else Color(0xFFD8FFFF)
                drawCircle(sparkle.copy(alpha=.5f+.45f*kotlin.math.abs(kotlin.math.sin((phase*6.28318f+i).toDouble()).toFloat())),r,Offset(w*x/100f,h*y/100f))
            }
        } else {
            if (circular) {
                drawCircle(color.copy(alpha = .18f), radius = w * .49f)
                drawCircle(color, radius = w * .43f, style = Stroke(stroke))
                drawCircle(Color.White.copy(alpha = .75f), radius = w * .36f, style = Stroke(stroke * .22f))
            } else {
                drawRoundRect(color.copy(alpha = .14f), Offset(inset, inset), Size(w - inset * 2, h - inset * 2), CornerRadius(w * .19f))
                drawRoundRect(color, Offset(inset, inset), Size(w - inset * 2, h - inset * 2), CornerRadius(w * .19f), style = Stroke(stroke))
                drawRoundRect(Color.White.copy(alpha = .55f), Offset(inset + stroke, inset + stroke), Size(w - (inset + stroke) * 2, h - (inset + stroke) * 2), CornerRadius(w * .16f), style = Stroke(stroke * .22f))
            }
            val points = when (frameId) {
                "inferno" -> listOf(Offset(.20f,.19f),Offset(.79f,.18f),Offset(.18f,.80f),Offset(.82f,.79f),Offset(.50f,.08f))
                "stardust","nebula","cosmic" -> listOf(Offset(.18f,.22f),Offset(.78f,.20f),Offset(.22f,.77f),Offset(.80f,.76f),Offset(.50f,.10f),Offset(.50f,.90f))
                "prism" -> listOf(Offset(.16f,.50f),Offset(.84f,.50f),Offset(.50f,.15f),Offset(.50f,.85f))
                "aurora","ice","ocean" -> listOf(Offset(.18f,.24f),Offset(.82f,.24f),Offset(.18f,.76f),Offset(.82f,.76f))
                else -> listOf(Offset(.20f,.20f),Offset(.80f,.20f),Offset(.20f,.80f),Offset(.80f,.80f))
            }
            points.forEachIndexed { index, point ->
                val radius = if (frameId in setOf("inferno","stardust","prism","cosmic","nebula")) w * .055f else w * .035f
                val particleColor = if (index % 2 == 0) Color.White else color.copy(alpha = .95f)
                drawCircle(particleColor, radius, Offset(point.x * w, point.y * h))
                if (frameId in setOf("inferno","stardust","prism","cosmic","nebula")) {
                    drawLine(particleColor.copy(alpha = .7f), Offset(point.x*w-radius*1.8f,point.y*h), Offset(point.x*w+radius*1.8f,point.y*h), radius*.35f)
                    drawLine(particleColor.copy(alpha = .7f), Offset(point.x*w,point.y*h-radius*1.8f), Offset(point.x*w,point.y*h+radius*1.8f), radius*.35f)
                }
            }
            if (animated) {
                val count = if (frameId == "inferno") 12 else 8
                repeat(count) { i ->
                    val x = i * 37f / count + 50f + 24f * kotlin.math.sin((phase * 6.28318f + i * 1.17f).toDouble()).toFloat()
                    val y = i * 61f / count + 50f + 28f * kotlin.math.cos((phase * 6.28318f + i * .89f).toDouble()).toFloat()
                    val particle = when(frameId) {
                        "inferno" -> Color(0xFFFF9A63)
                        "prism" -> listOf(Color(0xFF67E8F9),Color(0xFFF0ABFC),Color(0xFFC4B5FD))[i%3]
                        "emerald" -> Color(0xFF86EFAC)
                        else -> Color.White
                    }
                    drawCircle(particle.copy(alpha=.45f + .4f * (1f-kotlin.math.abs(phase-.5f)*2f)), w*.018f, Offset(w*x/100f,h*y/100f))
                }
            }
            if (frameId == "royal" || frameId == "royalblue") {
                val crownY = h * .08f
                drawLine(color, Offset(w*.34f,crownY+w*.10f), Offset(w*.25f,crownY), stroke)
                drawLine(color, Offset(w*.25f,crownY), Offset(w*.50f,crownY+w*.08f), stroke)
                drawLine(color, Offset(w*.50f,crownY+w*.08f), Offset(w*.75f,crownY), stroke)
                drawLine(color, Offset(w*.75f,crownY), Offset(w*.66f,crownY+w*.10f), stroke)
            }
        }
    }
}


private fun frameColor(id: String): Color = when (id) {
    "aurora" -> Color(0xFF8CE8E2)
    "royal" -> Color(0xFFF3C76B)
    "nebula" -> Color(0xFFC49AFF)
    "rose" -> Color(0xFFFF9FCF)
    "ocean" -> Color(0xFF65C9EF)
    "sun" -> Color(0xFFFFB45C)
    "moon" -> Color(0xFFB8C8FF)
    "forest" -> Color(0xFF79D6A2)
    "flame" -> Color(0xFFFF805F)
    "ice" -> Color(0xFF8FE5FF)
    "candy" -> Color(0xFFFF9DC9)
    "crown" -> Color(0xFFF5D36E)
    "cosmic" -> Color(0xFFA78BFA)
    "prism" -> Color(0xFF67E8F9)
    "inferno" -> Color(0xFFFB7185)
    "stardust" -> Color(0xFFFACC15)
    "emerald" -> Color(0xFF4ADE80)
    "royalblue" -> Color(0xFF60A5FA)
    "newyear_classic" -> Color(0xFFFFD166)
    "newyear_aurora" -> Color(0xFF75E8E2)
    else -> Color(0xFF9A7BFF)
}
