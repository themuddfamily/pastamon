package com.pastamon.domain.model.player

import com.pastamon.domain.model.pastamon.PastamonInstance

data class Party(
    val members: List<PastamonInstance> = emptyList()
) {
    init {
        require(members.size <= MAX_SIZE) { "Party cannot exceed $MAX_SIZE members" }
    }

    val size: Int get() = members.size
    val isFull: Boolean get() = members.size >= MAX_SIZE
    val isEmpty: Boolean get() = members.isEmpty()
    val hasHealthyMember: Boolean get() = members.any { it.currentHp > 0 }
    val firstHealthyIndex: Int get() = members.indexOfFirst { it.currentHp > 0 }

    fun getLeader(): PastamonInstance? = members.firstOrNull()

    companion object {
        const val MAX_SIZE = 6
    }
}
