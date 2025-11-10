package com.mysticrealm

import kotlin.math.pow

data class Generator(
    val name: String,
    val baseCost: Double,
    val baseProduction: Double,
    val description: String,
    val emoji: String
)

data class GameState(
    val essence: Double = 0.0,
    val essencePerSecond: Double = 0.0,
    val generators: List<GeneratorState> = emptyList(),
    val totalEssenceEarned: Double = 0.0,
    val clickPower: Double = 1.0
)

data class GeneratorState(
    val generator: Generator,
    val count: Int = 0,
    val currentCost: Double = generator.baseCost
) {
    fun getCost(): Double {
        return generator.baseCost * pow(1.15, count.toDouble())
    }

    fun getProduction(): Double {
        return generator.baseProduction * count
    }
}

object GameData {
    val generators = listOf(
        Generator(
            name = "Apprentice",
            baseCost = 10.0,
            baseProduction = 0.1,
            description = "A novice learning the mystic arts",
            emoji = "🧙‍♂️"
        ),
        Generator(
            name = "Crystal",
            baseCost = 100.0,
            baseProduction = 1.0,
            description = "A glowing crystal of power",
            emoji = "💎"
        ),
        Generator(
            name = "Wizard",
            baseCost = 1100.0,
            baseProduction = 8.0,
            description = "A master of elemental magic",
            emoji = "🔮"
        ),
        Generator(
            name = "Dragon",
            baseCost = 12000.0,
            baseProduction = 47.0,
            description = "A majestic creature of legend",
            emoji = "🐉"
        ),
        Generator(
            name = "Portal",
            baseCost = 130000.0,
            baseProduction = 260.0,
            description = "A gateway to other realms",
            emoji = "🌀"
        ),
        Generator(
            name = "Archmage",
            baseCost = 1400000.0,
            baseProduction = 1400.0,
            description = "The pinnacle of magical prowess",
            emoji = "⚡"
        ),
        Generator(
            name = "Ancient Tome",
            baseCost = 20000000.0,
            baseProduction = 7800.0,
            description = "Knowledge from the dawn of time",
            emoji = "📖"
        ),
        Generator(
            name = "Celestial",
            baseCost = 330000000.0,
            baseProduction = 44000.0,
            description = "A being from the heavens",
            emoji = "✨"
        ),
        Generator(
            name = "Time Rift",
            baseCost = 5100000000.0,
            baseProduction = 260000.0,
            description = "Manipulate the flow of time itself",
            emoji = "⏳"
        ),
        Generator(
            name = "Realm Lord",
            baseCost = 75000000000.0,
            baseProduction = 1600000.0,
            description = "Ruler of infinite dimensions",
            emoji = "👑"
        )
    )
}
