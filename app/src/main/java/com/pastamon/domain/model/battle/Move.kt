package com.pastamon.domain.model.battle

import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Represents a move that a Pastamon can use in battle.
 *
 * @param id Unique identifier for the move
 * @param name Display name of the move
 * @param type The elemental/food type of the move
 * @param category Physical, Special, or Status
 * @param power Base power (null for status moves)
 * @param accuracy Accuracy percentage (null for moves that never miss)
 * @param pp Power Points - how many times the move can be used
 * @param effects List of effects this move has
 * @param description Flavor text describing the move
 * @param priority Priority bracket (-7 to +7, 0 is normal)
 * @param makesContact Whether this move makes physical contact
 * @param soundBased Whether this move is sound-based (bypasses substitutes)
 */
data class Move(
    val id: String,
    val name: String,
    val type: PastamonType,
    val category: MoveCategory,
    val power: Int? = null,
    val accuracy: Int? = null,
    val pp: Int,
    val effects: List<MoveEffect> = emptyList(),
    val description: String,
    val priority: Int = 0,
    val makesContact: Boolean = false,
    val soundBased: Boolean = false
) {
    /**
     * Whether this move deals direct damage
     */
    val isDamaging: Boolean
        get() = category != MoveCategory.STATUS && power != null

    /**
     * Whether this move always hits (no accuracy check)
     */
    val alwaysHits: Boolean
        get() = accuracy == null

    /**
     * Whether this move has priority (moves before normal moves)
     */
    val hasPriority: Boolean
        get() = priority > 0

    /**
     * Whether this move has negative priority (moves after normal moves)
     */
    val hasNegativePriority: Boolean
        get() = priority < 0

    /**
     * Gets the damage effect if present
     */
    fun getDamageEffect(): MoveEffect.Damage? =
        effects.filterIsInstance<MoveEffect.Damage>().firstOrNull()

    /**
     * Gets all stat change effects
     */
    fun getStatChangeEffects(): List<MoveEffect.StatChange> =
        effects.filterIsInstance<MoveEffect.StatChange>()

    /**
     * Gets the status infliction effect if present
     */
    fun getStatusEffect(): MoveEffect.StatusInflict? =
        effects.filterIsInstance<MoveEffect.StatusInflict>().firstOrNull()
}
