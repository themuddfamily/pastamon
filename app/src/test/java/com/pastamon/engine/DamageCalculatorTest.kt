package com.pastamon.engine

import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.engine.battle.DamageCalculator
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class DamageCalculatorTest {

    private val damageCalculator = DamageCalculator

    @Test
    fun `damage is at least 1`() {
        val move = createTestMove(power = 10)

        val result = damageCalculator.calculateDamage(
            attackerLevel = 5,
            attackerAttack = 10,
            attackerTypes = listOf(PastamonType.MEAT),
            defenderDefense = 200,
            defenderTypes = listOf(PastamonType.MEAT),
            move = move,
            random = Random(42)
        )

        assertTrue(result.damage >= 1)
    }

    @Test
    fun `higher level deals more damage`() {
        val move = createTestMove(power = 50)

        val lowDamage = damageCalculator.calculateDamage(
            attackerLevel = 10,
            attackerAttack = 50,
            attackerTypes = listOf(PastamonType.MEAT),
            defenderDefense = 50,
            defenderTypes = listOf(PastamonType.MEAT),
            move = move,
            random = Random(42)
        ).damage

        val highDamage = damageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerAttack = 50,
            attackerTypes = listOf(PastamonType.MEAT),
            defenderDefense = 50,
            defenderTypes = listOf(PastamonType.MEAT),
            move = move,
            random = Random(42)
        ).damage

        assertTrue(highDamage > lowDamage)
    }

    @Test
    fun `stab applies when move type matches attacker type`() {
        val move = createTestMove(power = 50)

        val result = damageCalculator.calculateDamage(
            attackerLevel = 20,
            attackerAttack = 50,
            attackerTypes = listOf(PastamonType.WHEAT),
            defenderDefense = 50,
            defenderTypes = listOf(PastamonType.MEAT),
            move = move,
            random = Random(42)
        )

        assertTrue(result.wasStab)
        assertEquals(
            DamageCalculator.STAB_MULTIPLIER,
            result.modifiers.stabMultiplier,
            0.01f
        )
    }

    @Test
    fun `status moves deal no damage`() {
        val statusMove = createTestMove(power = 0, category = MoveCategory.STATUS)

        val result = damageCalculator.calculateDamage(
            attackerLevel = 20,
            attackerAttack = 50,
            attackerTypes = listOf(PastamonType.MEAT),
            defenderDefense = 50,
            defenderTypes = listOf(PastamonType.MEAT),
            move = statusMove,
            random = Random(42)
        )

        assertEquals(0, result.damage)
    }

    @Test
    fun `type effectiveness is reflected in result`() {
        val move = createTestMove(power = 50, type = PastamonType.CHEESE)

        val result = damageCalculator.calculateDamage(
            attackerLevel = 20,
            attackerAttack = 50,
            attackerTypes = listOf(PastamonType.CHEESE),
            defenderDefense = 50,
            defenderTypes = listOf(PastamonType.MEAT),
            move = move,
            random = Random(42)
        )

        assertEquals(2.0f, result.typeEffectiveness, 0.01f)
    }

    private fun createTestMove(
        power: Int,
        type: PastamonType = PastamonType.WHEAT,
        category: MoveCategory = MoveCategory.PHYSICAL
    ): Move {
        return Move(
            id = "test",
            name = "Test Move",
            type = type,
            category = category,
            power = power,
            accuracy = 100,
            pp = 10,
            effects = emptyList(),
            description = "Test",
            priority = 0,
            makesContact = true,
            soundBased = false
        )
    }
}
