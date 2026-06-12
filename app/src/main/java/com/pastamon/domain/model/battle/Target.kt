package com.pastamon.domain.model.battle

/**
 * Target of a move effect.
 */
enum class Target {
    SELF,
    OPPONENT,
    ALL_OPPONENTS,
    ALL_ALLIES,
    ALL,
    USER_AND_ALLIES,
    RANDOM_OPPONENT
}
