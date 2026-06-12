package com.pastamon.engine.world

import com.pastamon.domain.model.world.EventAction
import com.pastamon.domain.model.world.EventTrigger
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TriggerType

/**
 * Handles story events and triggers throughout the game world.
 * Manages location-based, progress-based, and item-based event triggers.
 */
class EventTriggerSystem {

    // Track which one-time events have been triggered
    private val triggeredEvents = mutableSetOf<String>()

    // Track story progress flags
    private val progressFlags = mutableMapOf<String, Boolean>()

    // Track items in player inventory (for item-based triggers)
    private var playerItems: Set<String> = emptySet()

    // Track Pastamon in player's team (for Pastamon-based triggers)
    private var playerPastamon: Set<String> = emptySet()

    // Current event queue
    private val eventQueue = mutableListOf<QueuedEvent>()

    /**
     * Check for events when player steps on a tile
     */
    fun checkStepTriggers(
        position: Position,
        location: Location
    ): List<EventTrigger> {
        return location.events.filter { event ->
            event.triggerType == TriggerType.STEP_ON &&
            event.triggerPosition?.x == position.x &&
            event.triggerPosition?.y == position.y &&
            canTrigger(event)
        }
    }

    /**
     * Check for events when player interacts at a position
     */
    fun checkInteractTriggers(
        position: Position,
        location: Location
    ): List<EventTrigger> {
        return location.events.filter { event ->
            event.triggerType == TriggerType.INTERACT &&
            event.triggerPosition?.x == position.x &&
            event.triggerPosition?.y == position.y &&
            canTrigger(event)
        }
    }

    /**
     * Check for events when entering an area
     */
    fun checkEnterAreaTriggers(location: Location): List<EventTrigger> {
        return location.events.filter { event ->
            event.triggerType == TriggerType.ENTER_AREA &&
            canTrigger(event)
        }
    }

    /**
     * Check for events when leaving an area
     */
    fun checkExitAreaTriggers(location: Location): List<EventTrigger> {
        return location.events.filter { event ->
            event.triggerType == TriggerType.EXIT_AREA &&
            canTrigger(event)
        }
    }

    /**
     * Check for progress-based triggers (called when progress changes)
     */
    fun checkProgressTriggers(location: Location): List<EventTrigger> {
        return location.events.filter { event ->
            event.triggerType == TriggerType.PROGRESS &&
            canTrigger(event)
        }
    }

    /**
     * Check for item-use triggers
     */
    fun checkItemUseTriggers(
        itemId: String,
        position: Position,
        location: Location
    ): List<EventTrigger> {
        return location.events.filter { event ->
            event.triggerType == TriggerType.ITEM_USE &&
            event.requiredItem == itemId &&
            (event.triggerPosition == null ||
             (event.triggerPosition.x == position.x && event.triggerPosition.y == position.y)) &&
            canTrigger(event)
        }
    }

    /**
     * Check if an event can be triggered based on its conditions
     */
    private fun canTrigger(event: EventTrigger): Boolean {
        // Check if one-time event already triggered
        if (event.isOneTime && triggeredEvents.contains(event.id)) {
            return false
        }

        // Check required progress flag
        if (event.requiredProgress != null) {
            if (progressFlags[event.requiredProgress] != true) {
                return false
            }
        }

        // Check required item
        if (event.requiredItem != null) {
            if (!playerItems.contains(event.requiredItem)) {
                return false
            }
        }

        // Check required Pastamon
        if (event.requiredPastamon != null) {
            if (!playerPastamon.contains(event.requiredPastamon)) {
                return false
            }
        }

        return true
    }

    /**
     * Trigger an event and mark it as triggered if one-time
     */
    fun triggerEvent(event: EventTrigger): EventExecutionResult {
        if (event.isOneTime) {
            triggeredEvents.add(event.id)
        }

        return executeAction(event.eventAction)
    }

    /**
     * Execute an event action
     */
    private fun executeAction(action: EventAction): EventExecutionResult {
        return when (action) {
            is EventAction.ShowDialogue -> {
                EventExecutionResult.ShowDialogue(action.lines)
            }

            is EventAction.GiveItem -> {
                EventExecutionResult.GiveItem(action.itemId, action.quantity)
            }

            is EventAction.GivePastamon -> {
                EventExecutionResult.GivePastamon(action.pastamonId, action.level)
            }

            is EventAction.StartBattle -> {
                EventExecutionResult.StartBattle(action.trainerId)
            }

            is EventAction.WarpTo -> {
                EventExecutionResult.Warp(action.locationId, action.x, action.y)
            }

            is EventAction.SetFlag -> {
                setProgressFlag(action.flagId, action.value)
                EventExecutionResult.FlagSet(action.flagId, action.value)
            }

            is EventAction.PlaySound -> {
                EventExecutionResult.PlaySound(action.soundId)
            }

            is EventAction.PlayMusic -> {
                EventExecutionResult.PlayMusic(action.musicId)
            }

            is EventAction.HealTeam -> {
                EventExecutionResult.HealTeam(action.message)
            }

            is EventAction.RunScript -> {
                EventExecutionResult.RunScript(action.scriptId)
            }

            is EventAction.Sequence -> {
                val results = action.actions.map { executeAction(it) }
                EventExecutionResult.Sequence(results)
            }
        }
    }

    /**
     * Queue an event for later execution
     */
    fun queueEvent(event: EventTrigger, delay: Long = 0) {
        eventQueue.add(QueuedEvent(event, System.currentTimeMillis() + delay))
    }

    /**
     * Process queued events
     */
    fun processQueue(): List<EventExecutionResult> {
        val currentTime = System.currentTimeMillis()
        val readyEvents = eventQueue.filter { it.triggerTime <= currentTime }
        eventQueue.removeAll(readyEvents)

        return readyEvents.map { triggerEvent(it.event) }
    }

    /**
     * Set a story progress flag
     */
    fun setProgressFlag(flagId: String, value: Boolean = true) {
        progressFlags[flagId] = value
    }

    /**
     * Get a story progress flag
     */
    fun getProgressFlag(flagId: String): Boolean {
        return progressFlags[flagId] ?: false
    }

    /**
     * Check if an event has been triggered
     */
    fun isEventTriggered(eventId: String): Boolean {
        return triggeredEvents.contains(eventId)
    }

    /**
     * Update player items (called by inventory system)
     */
    fun updatePlayerItems(items: Set<String>) {
        playerItems = items
    }

    /**
     * Update player Pastamon (called by team system)
     */
    fun updatePlayerPastamon(pastamon: Set<String>) {
        playerPastamon = pastamon
    }

    /**
     * Reset an event (for testing or special cases)
     */
    fun resetEvent(eventId: String) {
        triggeredEvents.remove(eventId)
    }

    /**
     * Save state for serialization
     */
    fun saveState(): EventSystemState {
        return EventSystemState(
            triggeredEvents = triggeredEvents.toSet(),
            progressFlags = progressFlags.toMap()
        )
    }

    /**
     * Load state from save data
     */
    fun loadState(state: EventSystemState) {
        triggeredEvents.clear()
        triggeredEvents.addAll(state.triggeredEvents)
        progressFlags.clear()
        progressFlags.putAll(state.progressFlags)
    }

    /**
     * Get all active story flags (for debugging/display)
     */
    fun getActiveFlags(): Map<String, Boolean> {
        return progressFlags.toMap()
    }

    /**
     * Check if a specific story milestone has been reached
     */
    fun hasReachedMilestone(milestone: StoryMilestone): Boolean {
        return getProgressFlag(milestone.flagId)
    }

    /**
     * Mark a story milestone as completed
     */
    fun completeMilestone(milestone: StoryMilestone) {
        setProgressFlag(milestone.flagId, true)
    }
}

/**
 * Result of executing an event action
 */
sealed class EventExecutionResult {
    data class ShowDialogue(val lines: List<String>) : EventExecutionResult()
    data class GiveItem(val itemId: String, val quantity: Int) : EventExecutionResult()
    data class GivePastamon(val pastamonId: String, val level: Int) : EventExecutionResult()
    data class StartBattle(val trainerId: String) : EventExecutionResult()
    data class Warp(val locationId: String, val x: Int, val y: Int) : EventExecutionResult()
    data class FlagSet(val flagId: String, val value: Boolean) : EventExecutionResult()
    data class PlaySound(val soundId: String) : EventExecutionResult()
    data class PlayMusic(val musicId: String) : EventExecutionResult()
    data class HealTeam(val message: String) : EventExecutionResult()
    data class RunScript(val scriptId: String) : EventExecutionResult()
    data class Sequence(val results: List<EventExecutionResult>) : EventExecutionResult()
}

/**
 * A queued event waiting to be triggered
 */
data class QueuedEvent(
    val event: EventTrigger,
    val triggerTime: Long
)

/**
 * Saved state of the event system
 */
data class EventSystemState(
    val triggeredEvents: Set<String>,
    val progressFlags: Map<String, Boolean>
)

/**
 * Major story milestones
 */
enum class StoryMilestone(val flagId: String, val description: String) {
    RECEIVED_STARTER("milestone_received_starter", "Received first Pastamon"),
    FIRST_BADGE("milestone_first_badge", "Defeated first Kitchen Boss"),
    OBTAINED_BIKE("milestone_obtained_bike", "Obtained the Delivery Bike"),
    REACHED_SECOND_CITY("milestone_second_city", "Arrived at Porto Marinara"),
    DEFEATED_RIVAL_FIRST("milestone_rival_1", "Won first battle against rival"),
    LEARNED_CUT("milestone_learned_cut", "Taught a Pastamon to Cut"),
    LEGENDARY_ENCOUNTERED("milestone_legendary_seen", "First legendary sighting"),
    ELITE_FOUR_UNLOCKED("milestone_elite_four", "Qualified for the Elite Kitchen"),
    CHAMPION_DEFEATED("milestone_champion", "Became Pastamon Champion"),
    POSTGAME_STARTED("milestone_postgame", "Started postgame content")
}
