package com.pastamon.engine

import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.engine.battle.TypeChart
import org.junit.Assert.*
import org.junit.Test

class TypeChartTest {

    private val typeChart = TypeChart

    @Test
    fun `cheese is super effective against meat`() {
        val effectiveness = typeChart.getEffectiveness(
            PastamonType.CHEESE,
            listOf(PastamonType.MEAT)
        )
        assertEquals(2.0f, effectiveness, 0.01f)
    }

    @Test
    fun `fire is super effective against ice`() {
        val effectiveness = typeChart.getEffectiveness(
            PastamonType.FIRE,
            listOf(PastamonType.ICE)
        )
        assertEquals(2.0f, effectiveness, 0.01f)
    }

    @Test
    fun `dual type multiplies effectiveness`() {
        val effectiveness = typeChart.getEffectiveness(
            PastamonType.FIRE,
            listOf(PastamonType.ICE, PastamonType.STEEL)
        )
        assertEquals(4.0f, effectiveness, 0.01f)
    }

    @Test
    fun `same type resists itself`() {
        val effectiveness = typeChart.getEffectiveness(
            PastamonType.CHEESE,
            listOf(PastamonType.CHEESE)
        )
        assertEquals(0.5f, effectiveness, 0.01f)
    }

    @Test
    fun `neutral matchup returns 1`() {
        val effectiveness = typeChart.getEffectiveness(
            PastamonType.WHEAT,
            listOf(PastamonType.MEAT)
        )
        assertEquals(1.0f, effectiveness, 0.01f)
    }
}
