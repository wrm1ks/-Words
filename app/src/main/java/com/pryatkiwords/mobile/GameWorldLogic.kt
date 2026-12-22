package com.pryatkiwords.mobile

data class AdventureWorld(
    val id: String, val name: String, val emoji: String, val description: String,
    val start: Int, val end: Int, val tint: Int
)

object GameWorlds {
    val all = listOf(
        AdventureWorld("forest","Изумрудный лес","🌲","Тропы и шёпот деревьев",1,15,0xFF62D6A8.toInt()),
        AdventureWorld("ice","Ледяные вершины","❄️","Загадки среди кристаллов",16,30,0xFF7CCFFF.toInt()),
        AdventureWorld("desert","Золотая пустыня","🏜️","Тайны затерянных городов",31,45,0xFFFFC66E.toInt()),
        AdventureWorld("ocean","Подводный мир","🐠","Морские глубины",46,60,0xFF63C9F2.toInt()),
        AdventureWorld("cloud","Небесные острова","☁️","Парящие острова",61,75,0xFFC4A5FF.toInt()),
        AdventureWorld("space","Космическая одиссея","🚀","Звёзды и неизвестность",76,90,0xFFE6A1FF.toInt()),
        AdventureWorld("crystal","Кристальные пещеры","💎","Светящиеся лабиринты",91,105,0xFFFF91DD.toInt()),
        AdventureWorld("volcano","Огненные земли","🌋","Вулканические загадки",106,120,0xFFFF9A74.toInt()),
        AdventureWorld("magic","Королевство магии","🪄","Чары и древние секреты",121,135,0xFFA99BFF.toInt()),
        AdventureWorld("legend","Долина легенд","🏰","Последний путь искателя",136,151,0xFFF6D27B.toInt()),
        AdventureWorld("mystic","Таинственные земли","🗿","Забытые загадки и древние тайны",152,166,0xFFC6A4FF.toInt()),
        AdventureWorld("ancient","Древние руины","🏛️","Следы исчезнувших цивилизаций",167,181,0xFFE0BD83.toInt()),
        AdventureWorld("dream","Мир фантазий","🦋","Необычные открытия и сказочные места",182,196,0xFFF4A8D4.toInt()),
        AdventureWorld("north","Северные просторы","🧊","Последние испытания прежнего пути",197,201,0xFF8FDcff.toInt()),
        AdventureWorld("horizon","За горизонтом","🧭","Новые открытия и неизведанные земли",202,226,0xFF8BD7FF.toInt()),
        AdventureWorld("starlight","Свет звёзд","🌠","Созвездия и новые спутники",227,233,0xFFF5B8FF.toInt()),
        AdventureWorld("echo","Долина эха","🔮","Звуки прошлого и тайные тропы",234,241,0xFF9BE8FF.toInt())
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
