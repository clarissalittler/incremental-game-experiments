package com.mysticrealm

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.floor

class GameViewModel : ViewModel() {
    private val _gameState = MutableStateFlow(
        GameState(
            generators = GameData.generators.map { GeneratorState(it) }
        )
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    fun clickEssence() {
        _gameState.update { state ->
            state.copy(
                essence = state.essence + state.clickPower,
                totalEssenceEarned = state.totalEssenceEarned + state.clickPower
            )
        }
    }

    fun buyGenerator(index: Int) {
        _gameState.update { state ->
            val generatorState = state.generators[index]
            val cost = generatorState.getCost()

            if (state.essence >= cost) {
                val newGenerators = state.generators.toMutableList()
                newGenerators[index] = generatorState.copy(
                    count = generatorState.count + 1
                )

                val newEssencePerSecond = calculateEssencePerSecond(newGenerators)

                state.copy(
                    essence = state.essence - cost,
                    generators = newGenerators,
                    essencePerSecond = newEssencePerSecond
                )
            } else {
                state
            }
        }
    }

    fun buyMaxGenerator(index: Int) {
        _gameState.update { state ->
            val generatorState = state.generators[index]
            var remainingEssence = state.essence
            var count = generatorState.count
            var purchased = 0

            // Calculate how many we can afford
            while (purchased < 100) {
                val cost = generatorState.generator.baseCost * (1.15).pow(count)
                if (remainingEssence >= cost) {
                    remainingEssence -= cost
                    count++
                    purchased++
                } else {
                    break
                }
            }

            if (purchased > 0) {
                val newGenerators = state.generators.toMutableList()
                newGenerators[index] = generatorState.copy(count = count)

                val newEssencePerSecond = calculateEssencePerSecond(newGenerators)

                state.copy(
                    essence = remainingEssence,
                    generators = newGenerators,
                    essencePerSecond = newEssencePerSecond
                )
            } else {
                state
            }
        }
    }

    fun updateGame(deltaTime: Float) {
        _gameState.update { state ->
            val essenceGained = state.essencePerSecond * deltaTime
            state.copy(
                essence = state.essence + essenceGained,
                totalEssenceEarned = state.totalEssenceEarned + essenceGained
            )
        }
    }

    private fun calculateEssencePerSecond(generators: List<GeneratorState>): Double {
        return generators.sumOf { it.getProduction() }
    }

    private fun Double.pow(exp: Int): Double {
        return kotlin.math.pow(this, exp.toDouble())
    }
}
