package com.pastamon.presentation.screens.dialogue

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun DialogueScreen(
    dialogue: DialogueData,
    onComplete: () -> Unit
) {
    var currentLineIndex by remember { mutableIntStateOf(0) }
    var displayedText by remember { mutableStateOf("") }
    var isTextComplete by remember { mutableStateOf(false) }

    val currentLine = dialogue.lines.getOrNull(currentLineIndex)

    // Text typewriter effect
    LaunchedEffect(currentLineIndex) {
        displayedText = ""
        isTextComplete = false
        currentLine?.text?.let { fullText ->
            fullText.forEachIndexed { index, _ ->
                delay(30) // Text speed
                displayedText = fullText.take(index + 1)
            }
            isTextComplete = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                if (isTextComplete) {
                    if (currentLineIndex < dialogue.lines.size - 1) {
                        currentLineIndex++
                    } else {
                        onComplete()
                    }
                } else {
                    // Skip to full text
                    displayedText = currentLine?.text ?: ""
                    isTextComplete = true
                }
            }
    ) {
        // Semi-transparent background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
        )

        // Dialogue box at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            // Speaker portrait (if any)
            currentLine?.speakerPortrait?.let { portrait ->
                // Portrait would go here
            }

            // Dialogue box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Speaker name
                    currentLine?.speaker?.let { speaker ->
                        Text(
                            text = speaker,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Dialogue text
                    Text(
                        text = displayedText,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Continue indicator
                    if (isTextComplete) {
                        Text(
                            text = if (currentLineIndex < dialogue.lines.size - 1) "▼" else "✓",
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 8.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Choices (if any)
            currentLine?.choices?.let { choices ->
                if (isTextComplete && choices.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    choices.forEach { choice ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    choice.onSelect()
                                },
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = choice.text,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

data class DialogueData(
    val id: String,
    val lines: List<DialogueLine>
)

data class DialogueLine(
    val text: String,
    val speaker: String? = null,
    val speakerPortrait: String? = null,
    val choices: List<DialogueChoice>? = null
)

data class DialogueChoice(
    val text: String,
    val onSelect: () -> Unit
)
