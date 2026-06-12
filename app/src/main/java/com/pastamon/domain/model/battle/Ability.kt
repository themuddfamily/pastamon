package com.pastamon.domain.model.battle

/**
 * Represents an ability that a Pastamon can have.
 * Abilities provide passive or triggered effects during battle.
 *
 * @param id Unique identifier for the ability
 * @param name Display name of the ability
 * @param description Explanation of what the ability does
 * @param trigger When this ability activates
 */
data class Ability(
    val id: String,
    val name: String,
    val description: String,
    val trigger: AbilityTrigger
) {
    companion object {
        /**
         * Creates a passive ability that is always active
         */
        fun passive(id: String, name: String, description: String): Ability =
            Ability(id, name, description, AbilityTrigger.PASSIVE)

        /**
         * Creates an ability that triggers on entering battle
         */
        fun onEnter(id: String, name: String, description: String): Ability =
            Ability(id, name, description, AbilityTrigger.ON_ENTER)

        /**
         * Creates an ability that triggers when taking damage
         */
        fun onDamaged(id: String, name: String, description: String): Ability =
            Ability(id, name, description, AbilityTrigger.ON_DAMAGED)

        /**
         * Creates an ability that triggers when landing a hit
         */
        fun onHit(id: String, name: String, description: String): Ability =
            Ability(id, name, description, AbilityTrigger.ON_HIT)
    }
}
