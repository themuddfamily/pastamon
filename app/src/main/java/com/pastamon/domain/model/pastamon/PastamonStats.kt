package com.pastamon.domain.model.pastamon

/**
 * Represents the six core stats for a Pastamon.
 * Used for base stats, IVs (Individual Values), and EVs (Effort Values).
 *
 * @property hp Hit Points - determines total health
 * @property attack Physical attack power
 * @property defense Physical defense
 * @property speed Determines turn order in battle
 * @property specialAttack Special/magical attack power
 * @property specialDefense Special/magical defense
 */
data class PastamonStats(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val specialAttack: Int,
    val specialDefense: Int
) {
    /**
     * Returns the total of all stats (Base Stat Total)
     */
    val total: Int
        get() = hp + attack + defense + speed + specialAttack + specialDefense

    /**
     * Returns the highest stat value
     */
    val highestStat: Int
        get() = maxOf(hp, attack, defense, speed, specialAttack, specialDefense)

    /**
     * Returns the lowest stat value
     */
    val lowestStat: Int
        get() = minOf(hp, attack, defense, speed, specialAttack, specialDefense)

    /**
     * Adds two PastamonStats together (useful for combining base stats with IVs/EVs)
     */
    operator fun plus(other: PastamonStats): PastamonStats = PastamonStats(
        hp = this.hp + other.hp,
        attack = this.attack + other.attack,
        defense = this.defense + other.defense,
        speed = this.speed + other.speed,
        specialAttack = this.specialAttack + other.specialAttack,
        specialDefense = this.specialDefense + other.specialDefense
    )

    companion object {
        /**
         * Creates stats with all values set to zero
         */
        fun zero(): PastamonStats = PastamonStats(0, 0, 0, 0, 0, 0)

        /**
         * Creates random IVs (0-31 for each stat)
         */
        fun randomIVs(): PastamonStats = PastamonStats(
            hp = (0..31).random(),
            attack = (0..31).random(),
            defense = (0..31).random(),
            speed = (0..31).random(),
            specialAttack = (0..31).random(),
            specialDefense = (0..31).random()
        )

        /**
         * Creates perfect IVs (31 for each stat)
         */
        fun perfectIVs(): PastamonStats = PastamonStats(31, 31, 31, 31, 31, 31)

        /**
         * Maximum EV total allowed (510 in Pokemon formula)
         */
        const val MAX_TOTAL_EVS = 510

        /**
         * Maximum EV per stat (252 in Pokemon formula)
         */
        const val MAX_EV_PER_STAT = 252

        /**
         * Maximum IV value
         */
        const val MAX_IV = 31
    }
}
