package com.pryatkiwords.mobile

/** Shared pet illustration palette, usable by both Compose and Android Canvas renderers. */
object PetPalette {
    fun colors(id: String): IntArray = when(id) {
    "snowfox"->intArrayOf(0xFFEAF6FF.toInt(),0xFFFFFFFF.toInt(),0xFF789AB8.toInt(),0xFFFFE7A8.toInt())
    "gingerpenguin"->intArrayOf(0xFF243B61.toInt(),0xFFFFF4E4.toInt(),0xFF111827.toInt(),0xFFFFB84E.toInt())
    "cloudcat","cat"->intArrayOf(0xFFE5F4FF.toInt(),0xFFFFFFFF.toInt(),0xFF414B9B.toInt(),0xFF83DFFF.toInt())
    "starwhale","dolphin"->intArrayOf(0xFF3977D8.toInt(),0xFFBDEEFF.toInt(),0xFF183D86.toInt(),0xFFFFD978.toInt())
    "crystaldeer"->intArrayOf(0xFF65CFEA.toInt(),0xFFD8FFFF.toInt(),0xFF2876A6.toInt(),0xFFB7A2FF.toInt())
    "phoenix"->intArrayOf(0xFFFF8B32.toInt(),0xFFFFD65B.toInt(),0xFFB73525.toInt(),0xFFFFE9A0.toInt())
    "dragon"->intArrayOf(0xFF7852D6.toInt(),0xFFC4A5FF.toInt(),0xFF33205F.toInt(),0xFF63E4E8.toInt())
    "kitsune","fox"->intArrayOf(0xFFF08A43.toInt(),0xFFFFD4A0.toInt(),0xFF813B2C.toInt(),0xFFFFF1D1.toInt())
    "littlegriffin"->intArrayOf(0xFFB77C42.toInt(),0xFFFFD99A.toInt(),0xFF633C2A.toInt(),0xFFFFC45B.toInt())
    "owl"->intArrayOf(0xFF9B704E.toInt(),0xFFFFE1A6.toInt(),0xFF503B37.toInt(),0xFFFFC45B.toInt())
    "penguin"->intArrayOf(0xFF435B83.toInt(),0xFFF7FBFF.toInt(),0xFF1F2C49.toInt(),0xFFFFB45C.toInt())
    "panda"->intArrayOf(0xFF343744.toInt(),0xFFFFFFFF.toInt(),0xFF181A24.toInt(),0xFF79C99A.toInt())
    "robot"->intArrayOf(0xFF7E8CA8.toInt(),0xFFDDEBFF.toInt(),0xFF303C5C.toInt(),0xFF63E4E8.toInt())
    "axolotl"->intArrayOf(0xFFFFA6C8.toInt(),0xFFFFE0ED.toInt(),0xFF9C4B78.toInt(),0xFF8EEBFF.toInt())
    "turtle"->intArrayOf(0xFF69B979.toInt(),0xFFC5ED9C.toInt(),0xFF356A48.toInt(),0xFF9FE8C2.toInt())
    "unicorn"->intArrayOf(0xFFF4E8FF.toInt(),0xFFFFFFFF.toInt(),0xFF7654A9.toInt(),0xFFFF9CD6.toInt())
    "hamster"->intArrayOf(0xFFC98D61.toInt(),0xFFFFE2C2.toInt(),0xFF75472F.toInt(),0xFFFFB0C7.toInt())
    else->intArrayOf(0xFF8B82D9.toInt(),0xFFE2DDFF.toInt(),0xFF38316F.toInt(),0xFF72E4E8.toInt())
    }
}
