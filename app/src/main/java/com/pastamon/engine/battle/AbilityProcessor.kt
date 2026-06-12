package com.pastamon.engine.battle

import com.pastamon.domain.model.battle.Ability
import com.pastamon.domain.model.battle.AbilityTrigger
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.pastamon.PastamonType
import kotlin.random.Random

/**
 * Processes ability triggers and effects during Pastamon battles.
 *
 * Ability triggers:
 * - ON_ENTER: When Pastamon enters battle
 * - ON_HIT: When landing an attack
 * - ON_DAMAGED: When taking damage
 * - PASSIVE: Always active
 * - And many more...
 *
 * This processor handles the 10+ key abilities from the Pastamon design.
 */
object AbilityProcessor {

    /**
     * Well-known ability IDs for the core Pastamon abilities.
     */
    object AbilityIds {
        const val AL_DENTE = "al_dente"
        const val PASTA_PERFECTION = "pasta_perfection"
        const val SAUCE_SHIELD = "sauce_shield"
        const val GOLDEN_CRUST = "golden_crust"
        const val FRESH_OUT_THE_POT = "fresh_out_the_pot"
        const val UMAMI_BOOST = "umami_boost"
        const val CARB_LOAD = "carb_load"
        const val LEFTOVERS = "leftovers"
        const val SOGGY_NOODLE = "soggy_noodle"
        const val BLAZING_HEAT = "blazing_heat"
        const val DEEP_FREEZE = "deep_freeze"
        const val STICKY_CHEESE = "sticky_cheese"
        const val HERB_AROMA = "herb_aroma"
        const val THICK_SAUCE = "thick_sauce"
    }

    /**
     * Result of an ability trigger.
     */
    data class AbilityTriggerResult(
        val activated: Boolean = false,
        val message: String? = null,
        val damageModifier: Float = 1.0f,
        val statChanges: List<StatChangeEffect> = emptyList(),
        val statusInflicted: StatusEffect? = null,
        val statusPrevented: Boolean = false,
        val healing: Int = 0,
        val damage: Int = 0,
        val temperatureChange: Int = 0,
        val forceSwitch: Boolean = false,
        val speedPriority: Int = 0,
        val critBonus: Int = 0,
        val additionalEffects: List<AdditionalEffect> = emptyList()
    )

    /**
     * Stat change from ability effect.
     */
    data class StatChangeEffect(
        val stat: Stat,
        val stages: Int,
        val targetIsSelf: Boolean
    )

    /**
     * Additional effects that abilities can trigger.
     */
    sealed class AdditionalEffect {
        data object PreventFlinch : AdditionalEffect()
        data object PreventStatDrop : AdditionalEffect()
        data object IgnoreTypeImmunity : AdditionalEffect()
        data class AddType(val type: PastamonType) : AdditionalEffect()
        data class ContactDamage(val percent: Float) : AdditionalEffect()
    }

    /**
     * Context for ability trigger evaluation.
     */
    data class AbilityContext(
        val abilityId: String,
        val trigger: AbilityTrigger,
        val userTypes: List<PastamonType>,
        val userCurrentHp: Int,
        val userMaxHp: Int,
        val userLevel: Int = 50,
        val moveType: PastamonType? = null,
        val moveCategory: MoveCategory? = null,
        val makesContact: Boolean = false,
        val opponentTypes: List<PastamonType> = emptyList(),
        val temperature: Int = TemperatureSystem.DEFAULT_TEMPERATURE,
        val incomingDamage: Int = 0,
        val incomingStatus: StatusEffect? = null,
        val random: Random = Random.Default
    )

    /**
     * Processes an ability trigger and returns its effects.
     *
     * @param context The context for the ability evaluation
     * @return AbilityTriggerResult containing all effects
     */
    fun processAbilityTrigger(context: AbilityContext): AbilityTriggerResult {
        return when (context.abilityId) {
            AbilityIds.AL_DENTE -> processAlDente(context)
            AbilityIds.PASTA_PERFECTION -> processPastaPerfection(context)
            AbilityIds.SAUCE_SHIELD -> processSauceShield(context)
            AbilityIds.GOLDEN_CRUST -> processGoldenCrust(context)
            AbilityIds.FRESH_OUT_THE_POT -> processFreshOutThePot(context)
            AbilityIds.UMAMI_BOOST -> processUmamiBoost(context)
            AbilityIds.CARB_LOAD -> processCarbLoad(context)
            AbilityIds.LEFTOVERS -> processLeftovers(context)
            AbilityIds.SOGGY_NOODLE -> processSoggyNoodle(context)
            AbilityIds.BLAZING_HEAT -> processBlazingHeat(context)
            AbilityIds.DEEP_FREEZE -> processDeepFreeze(context)
            AbilityIds.STICKY_CHEESE -> processStickyCheese(context)
            AbilityIds.HERB_AROMA -> processHerbAroma(context)
            AbilityIds.THICK_SAUCE -> processThickSauce(context)
            else -> AbilityTriggerResult()  // Unknown ability
        }
    }

    /**
     * Al Dente: Speed increased by 50% when HP is above 50%.
     * Perfect texture gives the pasta optimal mobility.
     */
    private fun processAlDente(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.PASSIVE) {
            return AbilityTriggerResult()
        }

        val hpPercent = context.userCurrentHp.toFloat() / context.userMaxHp
        if (hpPercent > 0.5f) {
            return AbilityTriggerResult(
                activated = true,
                message = "Al Dente boosts speed!",
                statChanges = listOf(
                    StatChangeEffect(Stat.SPEED, 2, targetIsSelf = true)  // +50% effective speed
                )
            )
        }
        return AbilityTriggerResult()
    }

    /**
     * Pasta Perfection: Critical hits deal 3x damage instead of 2x.
     * When it hits, it hits HARD.
     */
    private fun processPastaPerfection(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_HIT && context.trigger != AbilityTrigger.PASSIVE) {
            return AbilityTriggerResult()
        }

        // This is handled in DamageCalculator, but we can mark it active
        return AbilityTriggerResult(
            activated = true,
            message = "Pasta Perfection is ready!"
        )
    }

    /**
     * Sauce Shield: Takes 25% less damage from Special attacks.
     * The sauce coating provides magical protection.
     */
    private fun processSauceShield(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_DAMAGED) {
            return AbilityTriggerResult()
        }

        if (context.moveCategory == MoveCategory.SPECIAL) {
            return AbilityTriggerResult(
                activated = true,
                message = "Sauce Shield reduced the damage!",
                damageModifier = 0.75f
            )
        }
        return AbilityTriggerResult()
    }

    /**
     * Golden Crust: Immune to burns. Physical defense +20% when HP is full.
     * The crispy exterior protects against heat damage.
     */
    private fun processGoldenCrust(context: AbilityContext): AbilityTriggerResult {
        return when (context.trigger) {
            AbilityTrigger.ON_STATUS -> {
                if (context.incomingStatus == StatusEffect.BURNED) {
                    AbilityTriggerResult(
                        activated = true,
                        message = "Golden Crust prevents burns!",
                        statusPrevented = true
                    )
                } else {
                    AbilityTriggerResult()
                }
            }
            AbilityTrigger.PASSIVE -> {
                if (context.userCurrentHp == context.userMaxHp) {
                    AbilityTriggerResult(
                        activated = true,
                        message = "Golden Crust boosts defense!",
                        statChanges = listOf(
                            StatChangeEffect(Stat.DEFENSE, 1, targetIsSelf = true)
                        )
                    )
                } else {
                    AbilityTriggerResult()
                }
            }
            else -> AbilityTriggerResult()
        }
    }

    /**
     * Fresh Out the Pot: On entry, boosts highest stat by one stage.
     * The freshly cooked Pastamon is at peak condition.
     */
    private fun processFreshOutThePot(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_ENTER) {
            return AbilityTriggerResult()
        }

        // In actual implementation, we'd need to know the Pastamon's stats
        // For now, we'll boost Attack as a default
        return AbilityTriggerResult(
            activated = true,
            message = "Fresh Out the Pot boosts attack!",
            statChanges = listOf(
                StatChangeEffect(Stat.ATTACK, 1, targetIsSelf = true)
            )
        )
    }

    /**
     * Umami Boost: After knocking out an opponent, boosts Special Attack by 1 stage.
     * The taste of victory empowers special moves.
     */
    private fun processUmamiBoost(context: AbilityContext): AbilityTriggerResult {
        // This would be triggered by BattleEngine when a KO occurs
        if (context.trigger != AbilityTrigger.ON_HIT) {
            return AbilityTriggerResult()
        }

        // Actual KO check would be done by BattleEngine
        return AbilityTriggerResult(
            activated = true,
            message = "Umami Boost increases Special Attack!",
            statChanges = listOf(
                StatChangeEffect(Stat.SPECIAL_ATTACK, 1, targetIsSelf = true)
            )
        )
    }

    /**
     * Carb Load: Physical attack power increased by 30% when HP drops below 33%.
     * Desperate times call for carb-fueled power.
     */
    private fun processCarbLoad(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.PASSIVE && context.trigger != AbilityTrigger.ON_LOW_HP) {
            return AbilityTriggerResult()
        }

        val hpPercent = context.userCurrentHp.toFloat() / context.userMaxHp
        if (hpPercent <= 0.33f && context.moveCategory == MoveCategory.PHYSICAL) {
            return AbilityTriggerResult(
                activated = true,
                message = "Carb Load powers up physical moves!",
                damageModifier = 1.3f
            )
        }
        return AbilityTriggerResult()
    }

    /**
     * Leftovers: Heals 1/16 max HP at the end of each turn.
     * The leftover portions provide sustenance.
     */
    private fun processLeftovers(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_TURN_END) {
            return AbilityTriggerResult()
        }

        val healAmount = (context.userMaxHp / 16).coerceAtLeast(1)
        val actualHeal = healAmount.coerceAtMost(context.userMaxHp - context.userCurrentHp)

        if (actualHeal > 0) {
            return AbilityTriggerResult(
                activated = true,
                message = "Leftovers restored some HP!",
                healing = actualHeal
            )
        }
        return AbilityTriggerResult()
    }

    /**
     * Soggy Noodle: Immune to Fire damage, but takes 25% more damage from Electric.
     * The waterlogged pasta is resistant to heat but conductive.
     */
    private fun processSoggyNoodle(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_DAMAGED) {
            return AbilityTriggerResult()
        }

        return when (context.moveType) {
            PastamonType.FIRE -> AbilityTriggerResult(
                activated = true,
                message = "Soggy Noodle absorbs the fire!",
                damageModifier = 0f  // Immune
            )
            PastamonType.ELECTRIC -> AbilityTriggerResult(
                activated = true,
                message = "Soggy Noodle conducts the electricity!",
                damageModifier = 1.25f
            )
            else -> AbilityTriggerResult()
        }
    }

    /**
     * Blazing Heat: Fire moves have +20% power. Raises temperature by 5 when entering battle.
     * This Pastamon brings the heat wherever it goes.
     */
    private fun processBlazingHeat(context: AbilityContext): AbilityTriggerResult {
        return when (context.trigger) {
            AbilityTrigger.ON_ENTER -> {
                AbilityTriggerResult(
                    activated = true,
                    message = "Blazing Heat raises the temperature!",
                    temperatureChange = 5
                )
            }
            AbilityTrigger.PASSIVE -> {
                if (context.moveType == PastamonType.FIRE) {
                    AbilityTriggerResult(
                        activated = true,
                        message = "Blazing Heat powers up Fire moves!",
                        damageModifier = 1.2f
                    )
                } else {
                    AbilityTriggerResult()
                }
            }
            else -> AbilityTriggerResult()
        }
    }

    /**
     * Deep Freeze: Ice moves have +20% power. Lowers temperature by 5 when entering battle.
     * This Pastamon brings a chilling presence.
     */
    private fun processDeepFreeze(context: AbilityContext): AbilityTriggerResult {
        return when (context.trigger) {
            AbilityTrigger.ON_ENTER -> {
                AbilityTriggerResult(
                    activated = true,
                    message = "Deep Freeze lowers the temperature!",
                    temperatureChange = -5
                )
            }
            AbilityTrigger.PASSIVE -> {
                if (context.moveType == PastamonType.ICE) {
                    AbilityTriggerResult(
                        activated = true,
                        message = "Deep Freeze powers up Ice moves!",
                        damageModifier = 1.2f
                    )
                } else {
                    AbilityTriggerResult()
                }
            }
            else -> AbilityTriggerResult()
        }
    }

    /**
     * Sticky Cheese: Contact moves used against this Pastamon have a 30% chance to slow the attacker.
     * The melted cheese sticks to everything.
     */
    private fun processStickyCheese(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_CONTACT) {
            return AbilityTriggerResult()
        }

        if (context.makesContact && context.random.nextFloat() < 0.3f) {
            return AbilityTriggerResult(
                activated = true,
                message = "Sticky Cheese slows down the attacker!",
                statChanges = listOf(
                    StatChangeEffect(Stat.SPEED, -1, targetIsSelf = false)
                )
            )
        }
        return AbilityTriggerResult()
    }

    /**
     * Herb Aroma: Upon entry, lowers opponent's Special Attack by 1 stage.
     * The fragrant herbs have a calming effect.
     */
    private fun processHerbAroma(context: AbilityContext): AbilityTriggerResult {
        if (context.trigger != AbilityTrigger.ON_ENTER) {
            return AbilityTriggerResult()
        }

        return AbilityTriggerResult(
            activated = true,
            message = "Herb Aroma lowers opponent's Special Attack!",
            statChanges = listOf(
                StatChangeEffect(Stat.SPECIAL_ATTACK, -1, targetIsSelf = false)
            )
        )
    }

    /**
     * Thick Sauce: Takes 10% less damage from all sources. Speed reduced by 10%.
     * The heavy sauce coating provides protection but slows movement.
     */
    private fun processThickSauce(context: AbilityContext): AbilityTriggerResult {
        return when (context.trigger) {
            AbilityTrigger.ON_DAMAGED -> {
                AbilityTriggerResult(
                    activated = true,
                    message = "Thick Sauce absorbs some damage!",
                    damageModifier = 0.9f
                )
            }
            AbilityTrigger.PASSIVE -> {
                AbilityTriggerResult(
                    activated = true,
                    statChanges = listOf(
                        StatChangeEffect(Stat.SPEED, -1, targetIsSelf = true)
                    )
                )
            }
            else -> AbilityTriggerResult()
        }
    }

    /**
     * Gets the definition of a known ability.
     */
    fun getAbilityDefinition(abilityId: String): Ability? {
        return when (abilityId) {
            AbilityIds.AL_DENTE -> Ability.passive(
                AbilityIds.AL_DENTE,
                "Al Dente",
                "Speed increased by 50% when HP is above 50%."
            )
            AbilityIds.PASTA_PERFECTION -> Ability.passive(
                AbilityIds.PASTA_PERFECTION,
                "Pasta Perfection",
                "Critical hits deal 3x damage instead of 2x."
            )
            AbilityIds.SAUCE_SHIELD -> Ability.onDamaged(
                AbilityIds.SAUCE_SHIELD,
                "Sauce Shield",
                "Takes 25% less damage from Special attacks."
            )
            AbilityIds.GOLDEN_CRUST -> Ability(
                AbilityIds.GOLDEN_CRUST,
                "Golden Crust",
                "Immune to burns. Physical defense +20% when HP is full.",
                AbilityTrigger.ON_STATUS
            )
            AbilityIds.FRESH_OUT_THE_POT -> Ability.onEnter(
                AbilityIds.FRESH_OUT_THE_POT,
                "Fresh Out the Pot",
                "On entry, boosts highest stat by one stage."
            )
            AbilityIds.UMAMI_BOOST -> Ability.onHit(
                AbilityIds.UMAMI_BOOST,
                "Umami Boost",
                "After knocking out an opponent, boosts Special Attack by 1 stage."
            )
            AbilityIds.CARB_LOAD -> Ability.passive(
                AbilityIds.CARB_LOAD,
                "Carb Load",
                "Physical attack power increased by 30% when HP drops below 33%."
            )
            AbilityIds.LEFTOVERS -> Ability(
                AbilityIds.LEFTOVERS,
                "Leftovers",
                "Heals 1/16 max HP at the end of each turn.",
                AbilityTrigger.ON_TURN_END
            )
            AbilityIds.SOGGY_NOODLE -> Ability.onDamaged(
                AbilityIds.SOGGY_NOODLE,
                "Soggy Noodle",
                "Immune to Fire damage, but takes 25% more damage from Electric."
            )
            AbilityIds.BLAZING_HEAT -> Ability.onEnter(
                AbilityIds.BLAZING_HEAT,
                "Blazing Heat",
                "Fire moves have +20% power. Raises temperature by 5 when entering battle."
            )
            AbilityIds.DEEP_FREEZE -> Ability.onEnter(
                AbilityIds.DEEP_FREEZE,
                "Deep Freeze",
                "Ice moves have +20% power. Lowers temperature by 5 when entering battle."
            )
            AbilityIds.STICKY_CHEESE -> Ability(
                AbilityIds.STICKY_CHEESE,
                "Sticky Cheese",
                "Contact moves have a 30% chance to slow the attacker.",
                AbilityTrigger.ON_CONTACT
            )
            AbilityIds.HERB_AROMA -> Ability.onEnter(
                AbilityIds.HERB_AROMA,
                "Herb Aroma",
                "Upon entry, lowers opponent's Special Attack by 1 stage."
            )
            AbilityIds.THICK_SAUCE -> Ability.passive(
                AbilityIds.THICK_SAUCE,
                "Thick Sauce",
                "Takes 10% less damage from all sources. Speed reduced by 10%."
            )
            else -> null
        }
    }

    /**
     * Gets all ability triggers that should be checked for a given game event.
     */
    fun getTriggersForEvent(event: AbilityTrigger): List<String> {
        return listOf(
            AbilityIds.AL_DENTE,
            AbilityIds.PASTA_PERFECTION,
            AbilityIds.SAUCE_SHIELD,
            AbilityIds.GOLDEN_CRUST,
            AbilityIds.FRESH_OUT_THE_POT,
            AbilityIds.UMAMI_BOOST,
            AbilityIds.CARB_LOAD,
            AbilityIds.LEFTOVERS,
            AbilityIds.SOGGY_NOODLE,
            AbilityIds.BLAZING_HEAT,
            AbilityIds.DEEP_FREEZE,
            AbilityIds.STICKY_CHEESE,
            AbilityIds.HERB_AROMA,
            AbilityIds.THICK_SAUCE
        ).filter { abilityId ->
            val ability = getAbilityDefinition(abilityId)
            ability?.trigger == event || ability?.trigger == AbilityTrigger.PASSIVE
        }
    }
}
