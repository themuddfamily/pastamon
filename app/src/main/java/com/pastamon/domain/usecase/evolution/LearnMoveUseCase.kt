package com.pastamon.domain.usecase.evolution

import com.pastamon.domain.model.pastamon.PastamonInstance
import javax.inject.Inject

/**
 * Result of learning a move.
 *
 * @property updatedPastamon The Pastamon with updated moves
 * @property moveLearnedId The ID of the move that was learned
 * @property moveForgottenId The ID of the move that was forgotten (null if none)
 * @property success Whether the move was successfully learned
 * @property message Message describing the result
 */
data class LearnMoveResult(
    val updatedPastamon: PastamonInstance,
    val moveLearnedId: String?,
    val moveForgottenId: String?,
    val success: Boolean,
    val message: String
)

/**
 * Use case for learning new moves.
 * Handles adding moves and replacing existing moves when at the 4-move limit.
 */
class LearnMoveUseCase @Inject constructor() {

    /**
     * Teaches a move to a Pastamon.
     *
     * @param pastamon The Pastamon to teach
     * @param moveId The ID of the move to learn
     * @param moveSlotToReplace Index of move slot to replace (0-3), or null to add if space available
     * @return LearnMoveResult with the updated Pastamon and details
     */
    operator fun invoke(
        pastamon: PastamonInstance,
        moveId: String,
        moveSlotToReplace: Int? = null
    ): LearnMoveResult {
        // Check if already knows this move
        if (pastamon.moves.contains(moveId)) {
            return LearnMoveResult(
                updatedPastamon = pastamon,
                moveLearnedId = null,
                moveForgottenId = null,
                success = false,
                message = "Already knows this move!"
            )
        }

        // If has space for more moves
        if (pastamon.moves.size < PastamonInstance.MAX_MOVES) {
            val updatedMoves = pastamon.moves + moveId
            val updatedPastamon = pastamon.copy(moves = updatedMoves)

            return LearnMoveResult(
                updatedPastamon = updatedPastamon,
                moveLearnedId = moveId,
                moveForgottenId = null,
                success = true,
                message = "Learned $moveId!"
            )
        }

        // At max moves, need to replace one
        if (moveSlotToReplace == null) {
            return LearnMoveResult(
                updatedPastamon = pastamon,
                moveLearnedId = null,
                moveForgottenId = null,
                success = false,
                message = "Cannot learn more moves. Choose a move to forget."
            )
        }

        // Validate slot index
        if (moveSlotToReplace !in 0 until PastamonInstance.MAX_MOVES) {
            return LearnMoveResult(
                updatedPastamon = pastamon,
                moveLearnedId = null,
                moveForgottenId = null,
                success = false,
                message = "Invalid move slot."
            )
        }

        if (moveSlotToReplace >= pastamon.moves.size) {
            return LearnMoveResult(
                updatedPastamon = pastamon,
                moveLearnedId = null,
                moveForgottenId = null,
                success = false,
                message = "No move in that slot."
            )
        }

        // Replace the move
        val forgottenMove = pastamon.moves[moveSlotToReplace]
        val updatedMoves = pastamon.moves.toMutableList().apply {
            this[moveSlotToReplace] = moveId
        }
        val updatedPastamon = pastamon.copy(moves = updatedMoves)

        return LearnMoveResult(
            updatedPastamon = updatedPastamon,
            moveLearnedId = moveId,
            moveForgottenId = forgottenMove,
            success = true,
            message = "Forgot $forgottenMove and learned $moveId!"
        )
    }

    /**
     * Checks if a Pastamon can learn a specific move.
     * This would typically check against a learnset.
     *
     * @param pastamon The Pastamon to check
     * @param moveId The move to check
     * @param learnableMoves Set of move IDs this Pastamon can learn
     * @return True if the move can be learned
     */
    fun canLearnMove(
        pastamon: PastamonInstance,
        moveId: String,
        learnableMoves: Set<String>
    ): Boolean {
        // Check if already knows
        if (pastamon.moves.contains(moveId)) {
            return false
        }

        // Check if in learnable set
        return learnableMoves.contains(moveId)
    }

    /**
     * Gets moves that can be learned at a specific level.
     *
     * @param level The level to check
     * @param learnset Map of level -> list of move IDs
     * @param currentMoves Currently known moves
     * @return List of move IDs learnable at this level that aren't already known
     */
    fun getMovesForLevel(
        level: Int,
        learnset: Map<Int, List<String>>,
        currentMoves: List<String>
    ): List<String> {
        val movesAtLevel = learnset[level] ?: emptyList()
        return movesAtLevel.filter { it !in currentMoves }
    }

    /**
     * Gets all moves learnable up to a specific level.
     *
     * @param level The maximum level to check
     * @param learnset Map of level -> list of move IDs
     * @return List of all move IDs learnable up to this level
     */
    fun getAllMovesUpToLevel(
        level: Int,
        learnset: Map<Int, List<String>>
    ): List<String> {
        return learnset
            .filter { it.key <= level }
            .flatMap { it.value }
            .distinct()
    }

    /**
     * Forgets a move without learning a new one.
     *
     * @param pastamon The Pastamon
     * @param moveSlot The slot index of the move to forget (0-3)
     * @return Updated Pastamon with the move removed
     */
    fun forgetMove(
        pastamon: PastamonInstance,
        moveSlot: Int
    ): LearnMoveResult {
        if (moveSlot !in pastamon.moves.indices) {
            return LearnMoveResult(
                updatedPastamon = pastamon,
                moveLearnedId = null,
                moveForgottenId = null,
                success = false,
                message = "Invalid move slot."
            )
        }

        // Don't allow forgetting the last move
        if (pastamon.moves.size <= 1) {
            return LearnMoveResult(
                updatedPastamon = pastamon,
                moveLearnedId = null,
                moveForgottenId = null,
                success = false,
                message = "Cannot forget the last move!"
            )
        }

        val forgottenMove = pastamon.moves[moveSlot]
        val updatedMoves = pastamon.moves.toMutableList().apply {
            removeAt(moveSlot)
        }
        val updatedPastamon = pastamon.copy(moves = updatedMoves)

        return LearnMoveResult(
            updatedPastamon = updatedPastamon,
            moveLearnedId = null,
            moveForgottenId = forgottenMove,
            success = true,
            message = "Forgot $forgottenMove."
        )
    }

    /**
     * Reorders moves in the moveset.
     *
     * @param pastamon The Pastamon
     * @param newOrder The new order of move indices (e.g., [2, 0, 1, 3] moves slot 2 to first)
     * @return Updated Pastamon with reordered moves
     */
    fun reorderMoves(
        pastamon: PastamonInstance,
        newOrder: List<Int>
    ): PastamonInstance {
        if (newOrder.size != pastamon.moves.size) {
            return pastamon
        }

        if (newOrder.toSet() != pastamon.moves.indices.toSet()) {
            return pastamon // Invalid order
        }

        val reorderedMoves = newOrder.map { pastamon.moves[it] }
        return pastamon.copy(moves = reorderedMoves)
    }
}
