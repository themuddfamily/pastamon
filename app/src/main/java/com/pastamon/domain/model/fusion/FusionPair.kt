package com.pastamon.domain.model.fusion

/**
 * Represents an active fusion process between two Pastamon.
 * Tracks the fusion from initiation to completion.
 *
 * @property pastamon1Id The database ID of the first parent Pastamon
 * @property pastamon2Id The database ID of the second parent Pastamon
 * @property catalyst The type of Fusion Flour used as catalyst
 * @property startTime Timestamp when the fusion was initiated
 * @property completionTime Timestamp when the fusion will be ready
 * @property status Current status of the fusion process
 */
data class FusionPair(
    val pastamon1Id: Long,
    val pastamon2Id: Long,
    val catalyst: String,
    val startTime: Long,
    val completionTime: Long,
    val status: FusionStatus
) {
    init {
        require(pastamon1Id != pastamon2Id) { "Cannot fuse a Pastamon with itself" }
        require(completionTime > startTime) { "Completion time must be after start time" }
    }

    /**
     * Duration of the fusion process in milliseconds
     */
    val durationMs: Long
        get() = completionTime - startTime

    /**
     * Duration of the fusion process in hours
     */
    val durationHours: Float
        get() = durationMs / (1000f * 60f * 60f)

    /**
     * Time remaining until fusion is complete (in milliseconds)
     * Returns 0 if already complete
     */
    fun timeRemainingMs(): Long {
        val now = System.currentTimeMillis()
        return if (now >= completionTime) 0L else completionTime - now
    }

    /**
     * Progress of the fusion as a percentage (0.0 to 1.0)
     */
    fun progressPercent(): Float {
        val now = System.currentTimeMillis()
        if (now >= completionTime) return 1f
        if (now <= startTime) return 0f
        return (now - startTime).toFloat() / durationMs
    }

    /**
     * Whether the fusion is ready to be collected
     */
    fun isReady(): Boolean = System.currentTimeMillis() >= completionTime && status == FusionStatus.IN_PROGRESS

    companion object {
        /**
         * Creates a new FusionPair with IN_PROGRESS status
         */
        fun create(
            pastamon1Id: Long,
            pastamon2Id: Long,
            catalyst: String,
            fusionTimeHours: Int
        ): FusionPair {
            val now = System.currentTimeMillis()
            val completionTime = now + (fusionTimeHours * 60L * 60L * 1000L)
            return FusionPair(
                pastamon1Id = pastamon1Id,
                pastamon2Id = pastamon2Id,
                catalyst = catalyst,
                startTime = now,
                completionTime = completionTime,
                status = FusionStatus.IN_PROGRESS
            )
        }
    }
}

/**
 * Status of a fusion process.
 */
enum class FusionStatus {
    /** Fusion is currently in progress */
    IN_PROGRESS,

    /** Fusion is complete and ready to be collected */
    READY,

    /** Fusion result has been collected */
    COLLECTED
}
