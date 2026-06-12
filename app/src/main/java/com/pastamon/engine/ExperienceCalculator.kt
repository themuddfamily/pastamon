package com.pastamon.engine

import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.pastamon.PastamonInstance
import javax.inject.Inject
import kotlin.math.pow

class ExperienceCalculator @Inject constructor() {

    // Experience groups (like Pokemon)
    enum class ExpGroup {
        FAST,        // 800,000 exp to level 100
        MEDIUM_FAST, // 1,000,000 exp to level 100
        MEDIUM_SLOW, // 1,059,860 exp to level 100
        SLOW,        // 1,250,000 exp to level 100
        ERRATIC,     // 600,000 exp to level 100
        FLUCTUATING  // 1,640,000 exp to level 100
    }

    fun getExpForLevel(level: Int, group: ExpGroup = ExpGroup.MEDIUM_FAST): Int {
        return when (group) {
            ExpGroup.FAST -> (4 * level.toDouble().pow(3) / 5).toInt()
            ExpGroup.MEDIUM_FAST -> level.toDouble().pow(3).toInt()
            ExpGroup.MEDIUM_SLOW -> ((6.0/5) * level.toDouble().pow(3) - 15 * level * level + 100 * level - 140).toInt()
            ExpGroup.SLOW -> (5 * level.toDouble().pow(3) / 4).toInt()
            ExpGroup.ERRATIC -> calculateErratic(level)
            ExpGroup.FLUCTUATING -> calculateFluctuating(level)
        }.coerceAtLeast(0)
    }

    private fun calculateErratic(level: Int): Int {
        val n = level.toDouble()
        return when {
            level <= 50 -> ((n.pow(3) * (100 - n)) / 50).toInt()
            level <= 68 -> ((n.pow(3) * (150 - n)) / 100).toInt()
            level <= 98 -> ((n.pow(3) * ((1911 - 10 * n) / 3).toInt()) / 500).toInt()
            else -> ((n.pow(3) * (160 - n)) / 100).toInt()
        }
    }

    private fun calculateFluctuating(level: Int): Int {
        val n = level.toDouble()
        return when {
            level <= 15 -> (n.pow(3) * ((((n + 1) / 3).toInt() + 24) / 50.0)).toInt()
            level <= 36 -> (n.pow(3) * ((n + 14) / 50.0)).toInt()
            else -> (n.pow(3) * (((n / 2).toInt() + 32) / 50.0)).toInt()
        }
    }

    fun getLevelForExp(exp: Int, group: ExpGroup = ExpGroup.MEDIUM_FAST): Int {
        for (level in 1..100) {
            if (getExpForLevel(level, group) > exp) {
                return level - 1
            }
        }
        return 100
    }

    fun calculateBattleExp(
        defeatedPastamon: PastamonInstance,
        participatingPastamon: List<PastamonInstance>,
        isWildBattle: Boolean,
        hasExpShare: Boolean = false,
        mealTimeMultiplier: Float = 1.0f
    ): Map<Long, Int> {
        val species = PastamonDataSource.getById(defeatedPastamon.speciesId)
        val baseExp = species?.baseStats?.let {
            // Calculate base exp yield from stats
            (it.hp + it.attack + it.defense + it.speed + it.specialAttack + it.specialDefense) / 6
        } ?: 50

        val result = mutableMapOf<Long, Int>()

        // Calculate exp for each participant
        val wildMultiplier = if (isWildBattle) 1.0f else 1.5f

        participatingPastamon.forEachIndexed { index, pastamon ->
            // First participant gets full exp, others get less
            val participationMultiplier = if (index == 0) 1.0f else 0.5f

            val levelMultiplier = defeatedPastamon.level.toFloat() / pastamon.level

            var exp = (baseExp * wildMultiplier * participationMultiplier * levelMultiplier * mealTimeMultiplier).toInt()

            // Lucky egg bonus (if held)
            if (pastamon.heldItem == "lucky_egg") {
                exp = (exp * 1.5f).toInt()
            }

            result[pastamon.id] = exp.coerceAtLeast(1)
        }

        // Exp share distribution (if any team member has exp share)
        if (hasExpShare) {
            val expShareRecipients = participatingPastamon.filter { it.heldItem == "exp_share" }
            val shareAmount = result.values.sum() / 2 / expShareRecipients.size.coerceAtLeast(1)
            expShareRecipients.forEach { pastamon ->
                result[pastamon.id] = (result[pastamon.id] ?: 0) + shareAmount
            }
        }

        return result
    }

    fun calculateEvsGained(
        defeatedSpeciesId: Int
    ): Map<String, Int> {
        val species = PastamonDataSource.getById(defeatedSpeciesId)
        // Determine EV yield based on stats (simplified)
        val stats = species?.baseStats ?: return emptyMap()

        val result = mutableMapOf<String, Int>()

        // Highest stat gives EVs
        val maxStat = maxOf(stats.hp, stats.attack, stats.defense, stats.speed, stats.specialAttack, stats.specialDefense)
        when (maxStat) {
            stats.hp -> result["hp"] = 1
            stats.attack -> result["attack"] = 1
            stats.defense -> result["defense"] = 1
            stats.speed -> result["speed"] = 1
            stats.specialAttack -> result["specialAttack"] = 1
            stats.specialDefense -> result["specialDefense"] = 1
        }

        return result
    }

    fun getExpToNextLevel(currentExp: Int, currentLevel: Int, group: ExpGroup = ExpGroup.MEDIUM_FAST): Int {
        if (currentLevel >= 100) return 0
        val nextLevelExp = getExpForLevel(currentLevel + 1, group)
        return (nextLevelExp - currentExp).coerceAtLeast(0)
    }

    fun getExpProgress(currentExp: Int, currentLevel: Int, group: ExpGroup = ExpGroup.MEDIUM_FAST): Float {
        if (currentLevel >= 100) return 1f
        val currentLevelExp = getExpForLevel(currentLevel, group)
        val nextLevelExp = getExpForLevel(currentLevel + 1, group)
        val range = nextLevelExp - currentLevelExp
        val progress = currentExp - currentLevelExp
        return (progress.toFloat() / range).coerceIn(0f, 1f)
    }
}
