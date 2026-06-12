package com.pastamon.domain.usecase.fusion

import com.pastamon.data.datasource.FusionDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.fusion.CatalystType
import com.pastamon.domain.model.fusion.FusionCompatibility
import com.pastamon.domain.model.fusion.FusionPair
import com.pastamon.domain.model.fusion.FusionStatus
import com.pastamon.domain.model.pastamon.PastamonInstance
import javax.inject.Inject

/**
 * Use case for performing a fusion between two Pastamon.
 * Validates compatibility, consumes the catalyst, removes parents from party/storage,
 * and creates a FusionPair record.
 */
class PerformFusionUseCase @Inject constructor(
    private val checkCompatibilityUseCase: CheckFusionCompatibilityUseCase
) {

    /**
     * Result of attempting to perform a fusion.
     */
    sealed class FusionAttemptResult {
        /**
         * Fusion was successfully initiated
         */
        data class Success(
            val fusionPair: FusionPair,
            val removedPastamon1Id: Long,
            val removedPastamon2Id: Long,
            val consumedCatalyst: String
        ) : FusionAttemptResult()

        /**
         * Fusion failed due to an error
         */
        data class Failure(val reason: String) : FusionAttemptResult()
    }

    /**
     * Performs a fusion between two Pastamon.
     *
     * @param pastamon1 First Pastamon to fuse
     * @param pastamon2 Second Pastamon to fuse
     * @param catalyst The catalyst item to use
     * @param availableCatalysts Map of catalyst name to quantity available
     * @param onRemovePastamon Callback to remove Pastamon from party/storage
     * @param onConsumeCatalyst Callback to consume the catalyst item
     * @param onCreateFusionRecord Callback to save the fusion record
     * @return FusionAttemptResult indicating success or failure
     */
    operator fun invoke(
        pastamon1: PastamonInstance,
        pastamon2: PastamonInstance,
        catalyst: String,
        availableCatalysts: Map<String, Int>,
        onRemovePastamon: (Long) -> Boolean,
        onConsumeCatalyst: (String) -> Boolean,
        onCreateFusionRecord: (FusionPair) -> Boolean
    ): FusionAttemptResult {
        // Validate that both Pastamon exist
        if (pastamon1.id == 0L || pastamon2.id == 0L) {
            return FusionAttemptResult.Failure("Invalid Pastamon IDs")
        }

        // Validate not fusing same Pastamon
        if (pastamon1.id == pastamon2.id) {
            return FusionAttemptResult.Failure("Cannot fuse a Pastamon with itself")
        }

        // Check compatibility
        val compatibility = checkCompatibilityUseCase(pastamon1, pastamon2)

        // Check if fusion is possible
        if (compatibility.successChance <= 0f) {
            return FusionAttemptResult.Failure("These Pastamon are not compatible for fusion")
        }

        // Validate catalyst
        if (catalyst != compatibility.requiredCatalyst) {
            return FusionAttemptResult.Failure(
                "Incorrect catalyst. Required: ${compatibility.requiredCatalyst}, Provided: $catalyst"
            )
        }

        // Check if player has the required catalyst
        val catalystCount = availableCatalysts[catalyst] ?: 0
        if (catalystCount <= 0) {
            return FusionAttemptResult.Failure("You don't have any $catalyst")
        }

        // Consume the catalyst
        if (!onConsumeCatalyst(catalyst)) {
            return FusionAttemptResult.Failure("Failed to consume catalyst")
        }

        // Remove both Pastamon from party/storage
        if (!onRemovePastamon(pastamon1.id)) {
            // Rollback catalyst consumption would be needed in a real implementation
            return FusionAttemptResult.Failure("Failed to remove first Pastamon from party/storage")
        }

        if (!onRemovePastamon(pastamon2.id)) {
            // Rollback would be needed in a real implementation
            return FusionAttemptResult.Failure("Failed to remove second Pastamon from party/storage")
        }

        // Create the fusion pair record
        val fusionPair = FusionPair.create(
            pastamon1Id = pastamon1.id,
            pastamon2Id = pastamon2.id,
            catalyst = catalyst,
            fusionTimeHours = compatibility.fusionTimeHours
        )

        // Save the fusion record
        if (!onCreateFusionRecord(fusionPair)) {
            // Rollback would be needed in a real implementation
            return FusionAttemptResult.Failure("Failed to create fusion record")
        }

        return FusionAttemptResult.Success(
            fusionPair = fusionPair,
            removedPastamon1Id = pastamon1.id,
            removedPastamon2Id = pastamon2.id,
            consumedCatalyst = catalyst
        )
    }

    /**
     * Validates if a fusion can be performed without actually performing it.
     *
     * @param pastamon1 First Pastamon
     * @param pastamon2 Second Pastamon
     * @param catalyst Catalyst to use
     * @param availableCatalysts Available catalysts
     * @return Pair of (canFuse: Boolean, reason: String)
     */
    fun validateFusion(
        pastamon1: PastamonInstance,
        pastamon2: PastamonInstance,
        catalyst: String,
        availableCatalysts: Map<String, Int>
    ): Pair<Boolean, String> {
        if (pastamon1.id == 0L || pastamon2.id == 0L) {
            return Pair(false, "Invalid Pastamon IDs")
        }

        if (pastamon1.id == pastamon2.id) {
            return Pair(false, "Cannot fuse a Pastamon with itself")
        }

        val compatibility = checkCompatibilityUseCase(pastamon1, pastamon2)

        if (compatibility.successChance <= 0f) {
            return Pair(false, "These Pastamon are not compatible for fusion")
        }

        if (catalyst != compatibility.requiredCatalyst) {
            return Pair(false, "Requires ${compatibility.requiredCatalyst}")
        }

        val catalystCount = availableCatalysts[catalyst] ?: 0
        if (catalystCount <= 0) {
            return Pair(false, "You don't have any $catalyst")
        }

        return Pair(true, "Ready to fuse! Success chance: ${compatibility.successPercentage}%")
    }

    /**
     * Schedules a notification for when the fusion will be complete.
     * This should be implemented with the platform's notification system.
     *
     * @param fusionPair The fusion pair to schedule notification for
     * @param onScheduleNotification Callback to schedule the notification
     */
    fun scheduleFusionCompletion(
        fusionPair: FusionPair,
        onScheduleNotification: (completionTimeMs: Long, message: String) -> Unit
    ) {
        val message = "Your Pastamon fusion is complete! Come collect your new Pastamon!"
        onScheduleNotification(fusionPair.completionTime, message)
    }

    /**
     * Checks if a fusion is ready to be collected.
     *
     * @param fusionPair The fusion pair to check
     * @return True if the fusion is ready
     */
    fun isFusionReady(fusionPair: FusionPair): Boolean {
        return fusionPair.isReady()
    }

    /**
     * Gets the time remaining for a fusion in a human-readable format.
     */
    fun getTimeRemainingString(fusionPair: FusionPair): String {
        val remainingMs = fusionPair.timeRemainingMs()

        if (remainingMs <= 0) {
            return "Ready!"
        }

        val hours = remainingMs / (1000 * 60 * 60)
        val minutes = (remainingMs % (1000 * 60 * 60)) / (1000 * 60)
        val seconds = (remainingMs % (1000 * 60)) / 1000

        return when {
            hours > 0 -> "${hours}h ${minutes}m remaining"
            minutes > 0 -> "${minutes}m ${seconds}s remaining"
            else -> "${seconds}s remaining"
        }
    }
}
