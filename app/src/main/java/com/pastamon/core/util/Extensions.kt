package com.pastamon.core.util

import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

// ==================== Flow Extensions ====================

/**
 * Collect flow safely with lifecycle awareness.
 * Only collects when lifecycle is at least STARTED.
 */
fun <T> Flow<T>.collectWithLifecycle(
    lifecycleOwner: LifecycleOwner,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    collector: suspend (T) -> Unit
) {
    lifecycleOwner.lifecycleScope.launch {
        lifecycleOwner.repeatOnLifecycle(minActiveState) {
            collect { collector(it) }
        }
    }
}

/**
 * Convert a Flow to StateFlow with default value.
 */
fun <T> Flow<T>.toStateFlow(
    scope: CoroutineScope,
    initialValue: T,
    started: SharingStarted = SharingStarted.WhileSubscribed(5000)
): StateFlow<T> = stateIn(scope, started, initialValue)

/**
 * Emit loading, success, or error states.
 */
fun <T> Flow<T>.asResult(): Flow<Result<T>> = map<T, Result<T>> { Result.success(it) }
    .catch { emit(Result.failure(it)) }

/**
 * Log flow emissions for debugging.
 */
fun <T> Flow<T>.debugLog(tag: String): Flow<T> = onEach {
    println("[$tag] Emitted: $it")
}

/**
 * Skip duplicate emissions based on a key selector.
 */
fun <T, K> Flow<T>.distinctUntilChangedBy(keySelector: (T) -> K): Flow<T> =
    map { it to keySelector(it) }
        .distinctUntilChanged { old, new -> old.second == new.second }
        .map { it.first }

// ==================== List/Collection Extensions ====================

/**
 * Safely get element at index or return default.
 */
fun <T> List<T>.getOrDefault(index: Int, default: T): T =
    if (index in indices) this[index] else default

/**
 * Swap two elements in a mutable list.
 */
fun <T> MutableList<T>.swap(index1: Int, index2: Int) {
    if (index1 in indices && index2 in indices) {
        val temp = this[index1]
        this[index1] = this[index2]
        this[index2] = temp
    }
}

/**
 * Move element from one index to another.
 */
fun <T> MutableList<T>.move(fromIndex: Int, toIndex: Int) {
    if (fromIndex in indices && toIndex in indices && fromIndex != toIndex) {
        val item = removeAt(fromIndex)
        add(toIndex, item)
    }
}

/**
 * Split list into chunks of specified size.
 */
fun <T> List<T>.chunkedWithRemainder(size: Int): List<List<T>> {
    if (size <= 0) return listOf(this)
    return chunked(size)
}

/**
 * Find element or null with predicate, returning pair of index and element.
 */
fun <T> List<T>.findIndexed(predicate: (T) -> Boolean): Pair<Int, T>? {
    forEachIndexed { index, item ->
        if (predicate(item)) return index to item
    }
    return null
}

/**
 * Replace first element matching predicate with new value.
 */
fun <T> List<T>.replaceFirst(predicate: (T) -> Boolean, newValue: T): List<T> {
    val mutableList = toMutableList()
    val index = mutableList.indexOfFirst(predicate)
    if (index != -1) {
        mutableList[index] = newValue
    }
    return mutableList
}

/**
 * Replace all elements matching predicate with new value.
 */
fun <T> List<T>.replaceAll(predicate: (T) -> Boolean, newValue: (T) -> T): List<T> =
    map { if (predicate(it)) newValue(it) else it }

/**
 * Returns a random element or null if empty.
 */
fun <T> List<T>.randomOrNull(): T? = if (isEmpty()) null else random()

/**
 * Shuffle and return as new list.
 */
fun <T> List<T>.shuffledCopy(): List<T> = toMutableList().apply { shuffle() }

// ==================== String Formatting Extensions ====================

/**
 * Format stat value with proper padding.
 */
fun Int.toStatString(padLength: Int = 3): String = toString().padStart(padLength, ' ')

/**
 * Format HP as "current/max" format.
 */
fun Pair<Int, Int>.toHpString(): String = "${first}/${second}"

/**
 * Format level display.
 */
fun Int.toLevelString(): String = "Lv.$this"

/**
 * Format percentage with specified decimal places.
 */
fun Float.toPercentString(decimals: Int = 1): String =
    "%.${decimals}f%%".format(this * 100)

/**
 * Format freshness as a readable string.
 */
fun Float.toFreshnessString(): String = when {
    this >= Constants.FRESH_THRESHOLD -> "Fresh"
    this >= Constants.WILTING_THRESHOLD -> "Good"
    this >= Constants.STALE_THRESHOLD -> "Wilting"
    else -> "Stale"
}

/**
 * Format type effectiveness for display.
 */
fun Float.toEffectivenessString(): String = when {
    this >= 2.0f -> "Super Effective!"
    this > 1.0f -> "Effective"
    this == 1.0f -> "Normal"
    this > 0.0f -> "Not Very Effective..."
    else -> "No Effect!"
}

/**
 * Capitalize first letter of each word.
 */
fun String.toTitleCase(): String =
    split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }

/**
 * Convert snake_case to Title Case.
 */
fun String.snakeToTitleCase(): String =
    split("_").joinToString(" ") { it.lowercase().replaceFirstChar { c -> c.uppercase() } }

/**
 * Convert camelCase to Title Case.
 */
fun String.camelToTitleCase(): String =
    replace(Regex("([a-z])([A-Z])"), "$1 $2")
        .replaceFirstChar { it.uppercase() }

/**
 * Truncate string with ellipsis if too long.
 */
fun String.truncate(maxLength: Int, ellipsis: String = "..."): String =
    if (length <= maxLength) this
    else take(maxLength - ellipsis.length) + ellipsis

// ==================== Number Formatting Extensions ====================

/**
 * Format damage number with commas.
 */
fun Int.toDamageString(): String = NumberFormat.getNumberInstance(Locale.US).format(this)

/**
 * Format large numbers with K/M/B suffix.
 */
fun Long.toCompactString(): String = when {
    this >= 1_000_000_000 -> "%.1fB".format(this / 1_000_000_000.0)
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0)
    else -> toString()
}

/**
 * Format currency value.
 */
fun Int.toCurrencyString(symbol: String = "$"): String =
    "$symbol${NumberFormat.getNumberInstance(Locale.US).format(this)}"

/**
 * Format experience points.
 */
fun Int.toExpString(): String = "${toDamageString()} EXP"

/**
 * Format with sign (+/-).
 */
fun Int.toSignedString(): String = when {
    this > 0 -> "+$this"
    else -> toString()
}

/**
 * Format float to specified decimal places.
 */
fun Float.format(decimals: Int = 2): String = "%.${decimals}f".format(this)

/**
 * Format multiplier (e.g., "x1.5").
 */
fun Float.toMultiplierString(): String = "x${format(1)}"

/**
 * Round to nearest multiple of value.
 */
fun Int.roundToNearest(multiple: Int): Int =
    ((this + multiple / 2) / multiple) * multiple

/**
 * Clamp value between min and max.
 */
fun Int.clamp(min: Int, max: Int): Int = coerceIn(min, max)

/**
 * Clamp value between min and max.
 */
fun Float.clamp(min: Float, max: Float): Float = coerceIn(min, max)

/**
 * Check if value is within range (inclusive).
 */
fun Int.isInRange(min: Int, max: Int): Boolean = this in min..max

/**
 * Calculate percentage of max value.
 */
fun Int.percentOf(max: Int): Float = if (max == 0) 0f else this.toFloat() / max

/**
 * Format as IV/EV stat display.
 */
fun Int.toIvEvString(isIv: Boolean): String =
    if (isIv) "$this IV" else "$this EV"

// ==================== Time Formatting Extensions ====================

/**
 * Format milliseconds to MM:SS.
 */
fun Long.toTimeString(): String {
    val minutes = (this / 1000) / 60
    val seconds = (this / 1000) % 60
    return "%02d:%02d".format(minutes, seconds)
}

/**
 * Format milliseconds to HH:MM:SS.
 */
fun Long.toLongTimeString(): String {
    val hours = (this / 1000) / 3600
    val minutes = ((this / 1000) % 3600) / 60
    val seconds = (this / 1000) % 60
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

/**
 * Format seconds to human readable duration.
 */
fun Int.toDurationString(): String = when {
    this >= 3600 -> "${this / 3600}h ${(this % 3600) / 60}m"
    this >= 60 -> "${this / 60}m ${this % 60}s"
    else -> "${this}s"
}

// ==================== Boolean Extensions ====================

/**
 * Convert boolean to int (1 or 0).
 */
fun Boolean.toInt(): Int = if (this) 1 else 0

/**
 * Convert boolean to visibility-like int.
 */
fun Boolean.toVisibility(): Int = if (this) View.VISIBLE else View.GONE

/**
 * Execute block if true.
 */
inline fun Boolean.ifTrue(block: () -> Unit): Boolean {
    if (this) block()
    return this
}

/**
 * Execute block if false.
 */
inline fun Boolean.ifFalse(block: () -> Unit): Boolean {
    if (!this) block()
    return this
}

// ==================== Nullable Extensions ====================

/**
 * Execute block only if value is not null.
 */
inline fun <T, R> T?.whenNotNull(block: (T) -> R): R? = this?.let(block)

/**
 * Return this value or default if null.
 */
fun <T> T?.orDefault(default: T): T = this ?: default

/**
 * Convert null to empty string.
 */
fun String?.orEmpty(): String = this ?: ""

/**
 * Convert null to zero.
 */
fun Int?.orZero(): Int = this ?: 0

/**
 * Convert null to zero.
 */
fun Float?.orZero(): Float = this ?: 0f

/**
 * Convert null to empty list.
 */
fun <T> List<T>?.orEmpty(): List<T> = this ?: emptyList()
