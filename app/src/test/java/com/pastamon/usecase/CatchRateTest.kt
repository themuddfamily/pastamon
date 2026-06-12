package com.pastamon.usecase

import com.pastamon.domain.model.pastamon.*
import com.pastamon.domain.usecase.catching.BowlType
import com.pastamon.domain.usecase.catching.CalculateCatchRateUseCase
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CatchRateTest {

    private lateinit var calculateCatchRate: CalculateCatchRateUseCase

    @Before
    fun setup() {
        calculateCatchRate = CalculateCatchRateUseCase()
    }

    @Test
    fun `full hp has lower catch probability than low hp`() {
        val species = createTestSpecies(catchRate = 100)
        val target = createTestPastamon()
        val maxHp = target.calculateEffectiveStats(species.baseStats).hp

        val resultFullHp = calculateCatchRate(
            target = target,
            targetSpecies = species,
            bowlType = BowlType.CERAMIC_BOWL,
            currentHp = maxHp
        )

        val resultLowHp = calculateCatchRate(
            target = target,
            targetSpecies = species,
            bowlType = BowlType.CERAMIC_BOWL,
            currentHp = 10
        )

        assertTrue(resultLowHp.catchProbability > resultFullHp.catchProbability)
        assertTrue(resultLowHp.modifiedCatchRate > resultFullHp.modifiedCatchRate)
    }

    @Test
    fun `asleep status increases catch probability`() {
        val species = createTestSpecies(catchRate = 100)
        val healthy = createTestPastamon(currentHp = 58)
        val asleep = createTestPastamon(currentHp = 58, statusCondition = StatusCondition.ASLEEP)

        val resultNoStatus = calculateCatchRate(healthy, species, BowlType.CERAMIC_BOWL)
        val resultAsleep = calculateCatchRate(asleep, species, BowlType.CERAMIC_BOWL)

        assertTrue(resultAsleep.catchProbability > resultNoStatus.catchProbability)
    }

    @Test
    fun `frozen status increases catch probability`() {
        val species = createTestSpecies(catchRate = 100)
        val healthy = createTestPastamon(currentHp = 58)
        val frozen = createTestPastamon(currentHp = 58, statusCondition = StatusCondition.FROZEN)

        val resultNoStatus = calculateCatchRate(healthy, species, BowlType.CERAMIC_BOWL)
        val resultFrozen = calculateCatchRate(frozen, species, BowlType.CERAMIC_BOWL)

        assertTrue(resultFrozen.catchProbability > resultNoStatus.catchProbability)
    }

    @Test
    fun `paralyzed status helps but less than asleep`() {
        val species = createTestSpecies(catchRate = 100)
        val healthy = createTestPastamon(currentHp = 58)
        val paralyzed = createTestPastamon(currentHp = 58, statusCondition = StatusCondition.PARALYZED)
        val asleep = createTestPastamon(currentHp = 58, statusCondition = StatusCondition.ASLEEP)

        val resultNoStatus = calculateCatchRate(healthy, species, BowlType.CERAMIC_BOWL)
        val resultParalyzed = calculateCatchRate(paralyzed, species, BowlType.CERAMIC_BOWL)
        val resultAsleep = calculateCatchRate(asleep, species, BowlType.CERAMIC_BOWL)

        assertTrue(resultParalyzed.catchProbability > resultNoStatus.catchProbability)
        assertTrue(resultParalyzed.catchProbability < resultAsleep.catchProbability)
    }

    @Test
    fun `better bowls give higher catch probability`() {
        val species = createTestSpecies(catchRate = 60)
        val target = createTestPastamon(currentHp = 58)

        val resultCeramic = calculateCatchRate(target, species, BowlType.CERAMIC_BOWL)
        val resultPorcelain = calculateCatchRate(target, species, BowlType.PORCELAIN_BOWL)
        val resultCrystal = calculateCatchRate(target, species, BowlType.CRYSTAL_BOWL)
        val resultGolden = calculateCatchRate(target, species, BowlType.GOLDEN_BOWL)

        assertTrue(resultPorcelain.catchProbability > resultCeramic.catchProbability)
        assertTrue(resultCrystal.catchProbability > resultPorcelain.catchProbability)
        assertTrue(resultGolden.catchProbability > resultCrystal.catchProbability)
    }

    @Test
    fun `master bowl guarantees catch`() {
        // Even a hard-to-catch species at half HP with no status is guaranteed
        val species = createTestSpecies(catchRate = 3)
        val target = createTestPastamon(currentHp = 58)

        val result = calculateCatchRate(target, species, BowlType.MASTER_BOWL)

        assertEquals(1.0f, result.catchProbability, 0.0001f)
        assertEquals(255f, result.modifiedCatchRate, 0.0001f)
    }

    @Test
    fun `soup bowl outperforms ceramic bowl at low hp`() {
        val species = createTestSpecies(catchRate = 60)
        val target = createTestPastamon(currentHp = 10)

        val resultCeramic = calculateCatchRate(target, species, BowlType.CERAMIC_BOWL)
        val resultSoup = calculateCatchRate(target, species, BowlType.SOUP_BOWL)

        assertTrue(resultSoup.catchProbability > resultCeramic.catchProbability)
    }

    @Test
    fun `low base catch rate species is harder to catch`() {
        val commonSpecies = createTestSpecies(catchRate = 255)
        val legendarySpecies = createTestSpecies(catchRate = 3)
        val target = createTestPastamon(currentHp = 58)

        val resultCommon = calculateCatchRate(target, commonSpecies, BowlType.CERAMIC_BOWL)
        val resultLegendary = calculateCatchRate(target, legendarySpecies, BowlType.CERAMIC_BOWL)

        assertTrue(resultCommon.catchProbability > resultLegendary.catchProbability)
    }

    @Test
    fun `modified catch rate is clamped to 255 maximum`() {
        val species = createTestSpecies(catchRate = 255)
        val target = createTestPastamon(
            currentHp = 1,
            statusCondition = StatusCondition.ASLEEP,
            freshness = 10f
        )

        val result = calculateCatchRate(target, species, BowlType.GOLDEN_BOWL)

        assertEquals(255f, result.modifiedCatchRate, 0.0001f)
        assertEquals(1.0f, result.catchProbability, 0.0001f)
        assertEquals(1.0f, result.shakeProbability, 0.0001f)
    }

    @Test
    fun `modified catch rate is clamped to 1 minimum`() {
        val species = createTestSpecies(catchRate = 1)
        // Full HP and maximum freshness push the raw rate below 1
        val target = createTestPastamon(currentHp = 117, freshness = 100f)

        val result = calculateCatchRate(target, species, BowlType.CERAMIC_BOWL)

        assertEquals(1f, result.modifiedCatchRate, 0.0001f)
        assertTrue(result.catchProbability > 0f)
    }

    @Test
    fun `fresher pastamon are harder to catch`() {
        val species = createTestSpecies(catchRate = 100)
        val freshTarget = createTestPastamon(currentHp = 58, freshness = 95f)
        val staleTarget = createTestPastamon(currentHp = 58, freshness = 10f)

        val resultFresh = calculateCatchRate(freshTarget, species, BowlType.CERAMIC_BOWL)
        val resultStale = calculateCatchRate(staleTarget, species, BowlType.CERAMIC_BOWL)

        assertTrue(resultStale.catchProbability > resultFresh.catchProbability)
    }

    @Test
    fun `1 hp gives at least as much catch probability as 2 hp`() {
        val species = createTestSpecies(catchRate = 100)
        val target = createTestPastamon()

        val resultOneHp = calculateCatchRate(
            target = target,
            targetSpecies = species,
            bowlType = BowlType.CERAMIC_BOWL,
            currentHp = 1
        )

        val resultTwoHp = calculateCatchRate(
            target = target,
            targetSpecies = species,
            bowlType = BowlType.CERAMIC_BOWL,
            currentHp = 2
        )

        assertTrue(resultOneHp.catchProbability >= resultTwoHp.catchProbability)
    }

    @Test
    fun `bonuses are reported when bowl and status apply`() {
        val species = createTestSpecies(catchRate = 60)
        val plainTarget = createTestPastamon(currentHp = 58)
        val asleepTarget = createTestPastamon(currentHp = 58, statusCondition = StatusCondition.ASLEEP)

        val resultPlain = calculateCatchRate(plainTarget, species, BowlType.CERAMIC_BOWL)
        val resultBoosted = calculateCatchRate(asleepTarget, species, BowlType.GOLDEN_BOWL)

        assertTrue(resultPlain.bonusesApplied.isEmpty())
        assertEquals(2, resultBoosted.bonusesApplied.size)
    }

    private fun createTestSpecies(catchRate: Int = 100): PastamonSpecies {
        return PastamonSpecies(
            id = 1,
            name = "Testaroni",
            types = listOf(PastamonType.WHEAT),
            baseStats = PastamonStats(50, 50, 50, 50, 50, 50),
            ability = "Al Dente",
            abilityDescription = "Test ability",
            catchRate = catchRate,
            category = PastamonCategory.COMMON
        )
    }

    private fun createTestPastamon(
        currentHp: Int = 50,
        statusCondition: StatusCondition? = null,
        freshness: Float = 50f,
        level: Int = 50
    ): PastamonInstance {
        return PastamonInstance(
            id = 1,
            speciesId = 1,
            nickname = null,
            level = level,
            experience = 0,
            currentHp = currentHp,
            freshness = freshness,
            nature = PastamonNature.HARDY,
            ivs = PastamonStats(15, 15, 15, 15, 15, 15),
            evs = PastamonStats(0, 0, 0, 0, 0, 0),
            moves = listOf(),
            heldItem = null,
            friendship = 70,
            caughtLocation = "test",
            caughtTime = 0,
            originalTrainer = "test",
            statusCondition = statusCondition
        )
    }
}
