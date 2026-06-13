package com.pastamon.engine.save

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoSaveSystem @Inject constructor(
    private val saveManager: SaveManager
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var autoSaveJob: Job? = null

    private val _lastAutoSave = MutableStateFlow(0L)
    val lastAutoSave: StateFlow<Long> = _lastAutoSave

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    fun startAutoSave(
        intervalMs: Long = AUTO_SAVE_INTERVAL,
        onSave: suspend () -> Unit
    ) {
        stopAutoSave()
        autoSaveJob = scope.launch {
            while (isActive) {
                delay(intervalMs)
                _isSaving.value = true
                try {
                    onSave()
                    _lastAutoSave.value = System.currentTimeMillis()
                } finally {
                    _isSaving.value = false
                }
            }
        }
    }

    fun stopAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = null
    }

    fun triggerManualSave(onSave: suspend () -> Unit): Job {
        return scope.launch {
            _isSaving.value = true
            try {
                onSave()
                _lastAutoSave.value = System.currentTimeMillis()
            } finally {
                _isSaving.value = false
            }
        }
    }

    /**
     * Cancels the internal coroutine scope. Expose for the DI layer to call
     * on app teardown; this class does not wire itself into a lifecycle.
     */
    fun shutdown() {
        scope.cancel()
    }

    companion object {
        const val AUTO_SAVE_INTERVAL = 5 * 60 * 1000L // 5 minutes
    }
}
