package com.pryatkiwords.mobile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
    val animated = frameId in setOf("cosmic","prism","inferno","stardust","emerald","royalblue","newyear_aurora")
    val transition = rememberInfiniteTransition(label = "frameParticles")
    val phase by transition.animateFloat(initialValue = 0f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(2600), repeatMode = RepeatMode.Restart), label = "particlePhase")
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val inset = w * .09f
        val stroke = (w * .075f).coerceAtLeast(2f)
        if (circular) {
            drawCircle(color.copy(alpha = .18f), radius = w * .49f)
            drawCircle(color, radius = w * .43f, style = Stroke(stroke))
            drawCircle(Color.White.copy(alpha = .75f), radius = w * .36f, style = Stroke(stroke * .22f))
        } else {
            drawRoundRect(color.copy(alpha = .14f), Offset(inset, inset), Size(w - inset * 2, h - inset * 2), CornerRadius(w * .19f))
            drawRoundRect(color, Offset(inset, inset), Size(w - inset * 2, h - inset * 2), CornerRadius(w * .19f), style = Stroke(stroke))
            drawRoundRect(Color.White.copy(alpha = .55f), Offset(inset + stroke, inset + stroke), Size(w - (inset + stroke) * 2, h - (inset + stroke) * 2), CornerRadius(w * .16f), style = Stroke(stroke * .22f))
        }
        // Distinct corner ornaments and particles for effect frames.
        val points = when (frameId) {
            "inferno" -> listOf(Offset(.20f,.19f),Offset(.79f,.18f),Offset(.18f,.80f),Offset(.82f,.79f),Offset(.50f,.08f))
            "stardust","nebula","cosmic" -> listOf(Offset(.18f,.22f),Offset(.78f,.20f),Offset(.22f,.77f),Offset(.80f,.76f),Offset(.50f,.10f),Offset(.50f,.90f))
            "prism" -> listOf(Offset(.16f,.50f),Offset(.84f,.50f),Offset(.50f,.15f),Offset(.50f,.85f))
            "aurora","ice","ocean" -> listOf(Offset(.18f,.24f),Offset(.82f,.24f),Offset(.18f,.76f),Offset(.82f,.76f))
            "newyear_aurora" -> listOf(Offset(.12f,.20f),Offset(.88f,.20f),Offset(.12f,.80f),Offset(.88f,.80f),Offset(.50f,.08f),Offset(.50f,.92f))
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
                val x = ((i * 37f / count) + phase * (if (i % 2 == 0) 24f else -18f) + 100f) % 100f
                val y = ((i * 61f / count) + phase * (if (i % 2 == 0) -28f else 20f) + 100f) % 100f
                val particle = when(frameId) {
                    "inferno" -> Color(0xFFFF9A63)
                    "newyear_aurora" -> listOf(Color(0xFF7DEBFF),Color(0xFFFFD77A),Color(0xFFC9A7FF))[i%3]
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
