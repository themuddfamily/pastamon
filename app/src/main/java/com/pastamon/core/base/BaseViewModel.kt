package com.pastamon.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel class providing common functionality for all ViewModels.
 *
 * Features:
 * - Protected CoroutineScope with error handling
 * - Loading state management
 * - Error event handling
 * - Safe launch helpers
 */
abstract class BaseViewModel : ViewModel() {

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error events
    private val _errorEvent = MutableSharedFlow<ErrorEvent>()
    val errorEvent: SharedFlow<ErrorEvent> = _errorEvent.asSharedFlow()

    // Track active jobs for cancellation if needed
    private val activeJobs = mutableMapOf<String, Job>()

    /**
     * Default exception handler for coroutines.
     * Override in subclasses for custom error handling.
     */
    protected open val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        handleError(throwable)
    }

    /**
     * Protected scope for launching coroutines with error handling.
     */
    protected val safeScope: CoroutineScope
        get() = viewModelScope

    /**
     * Launch a coroutine with automatic loading state and error handling.
     *
     * @param showLoading Whether to show loading indicator
     * @param dispatcher Optional dispatcher to use
     * @param jobKey Optional key to track and cancel previous job with same key
     * @param onError Optional custom error handler
     * @param block The suspend block to execute
     */
    protected fun safeLaunch(
        showLoading: Boolean = true,
        dispatcher: CoroutineDispatcher? = null,
        jobKey: String? = null,
        onError: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit
    ): Job {
        // Cancel previous job with same key if exists
        jobKey?.let { key ->
            activeJobs[key]?.cancel()
        }

        val job = viewModelScope.launch(
            context = (dispatcher ?: viewModelScope.coroutineContext) + exceptionHandler
        ) {
            try {
                if (showLoading) setLoading(true)
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError?.invoke(e) ?: handleError(e)
            } finally {
                if (showLoading) setLoading(false)
                jobKey?.let { activeJobs.remove(it) }
            }
        }

        jobKey?.let { activeJobs[it] = job }
        return job
    }

    /**
     * Launch a coroutine without loading indicator.
     */
    protected fun launchSilently(
        dispatcher: CoroutineDispatcher? = null,
        onError: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit
    ): Job = safeLaunch(
        showLoading = false,
        dispatcher = dispatcher,
        onError = onError,
        block = block
    )

    /**
     * Set loading state.
     */
    protected fun setLoading(loading: Boolean) {
        _isLoading.value = loading
    }

    /**
     * Handle errors by emitting error events.
     * Override for custom error handling behavior.
     */
    protected open fun handleError(throwable: Throwable) {
        viewModelScope.launch {
            _errorEvent.emit(
                ErrorEvent(
                    message = throwable.message ?: "An unexpected error occurred",
                    throwable = throwable
                )
            )
        }
    }

    /**
     * Emit a custom error message.
     */
    protected fun emitError(message: String, throwable: Throwable? = null) {
        viewModelScope.launch {
            _errorEvent.emit(ErrorEvent(message, throwable))
        }
    }

    /**
     * Cancel a specific job by key.
     */
    protected fun cancelJob(key: String) {
        activeJobs[key]?.cancel()
        activeJobs.remove(key)
    }

    /**
     * Cancel all tracked jobs.
     */
    protected fun cancelAllJobs() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllJobs()
    }
}

/**
 * Data class representing an error event.
 */
data class ErrorEvent(
    val message: String,
    val throwable: Throwable? = null
)

/**
 * Sealed class for one-time UI events.
 */
sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
    data class ShowToast(val message: String) : UiEvent()
    object NavigateBack : UiEvent()
    data class Navigate(val route: String) : UiEvent()
}
