package com.pryatkiwords.mobile

/** Shared frame accent palette for Compose and Android Canvas renderers. */
object FramePalette {
    fun color(id: String): Int = when (id) {
    "aurora" -> 0xFF8CE8E2.toInt()
    "royal" -> 0xFFF3C76B.toInt()
    "nebula" -> 0xFFC49AFF.toInt()
    "rose" -> 0xFFFF9FCF.toInt()
    "ocean" -> 0xFF65C9EF.toInt()
    "sun" -> 0xFFFFB45C.toInt()
    "moon" -> 0xFFB8C8FF.toInt()
    "forest" -> 0xFF79D6A2.toInt()
    "flame" -> 0xFFFF805F.toInt()
    "ice" -> 0xFF8FE5FF.toInt()
    "candy" -> 0xFFFF9DC9.toInt()
    "crown" -> 0xFFF5D36E.toInt()
    "cosmic" -> 0xFFA78BFA.toInt()
    "prism" -> 0xFF67E8F9.toInt()
    "inferno" -> 0xFFFB7185.toInt()
    "stardust" -> 0xFFFACC15.toInt()
    "emerald" -> 0xFF4ADE80.toInt()
    "royalblue" -> 0xFF60A5FA.toInt()
    "newyear_classic" -> 0xFFFFD166.toInt()
    "newyear_aurora" -> 0xFF75E8E2.toInt()
    else -> 0xFF9A7BFF.toInt()
    }
}
