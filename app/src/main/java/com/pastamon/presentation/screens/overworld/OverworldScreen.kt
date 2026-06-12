package com.pastamon.presentation.screens.overworld

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.animation.core.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.domain.model.world.*
import com.pastamon.domain.model.world.Direction
import com.pastamon.engine.world.NPCState
import com.pastamon.engine.world.SkyTint
import com.pastamon.engine.world.Tile
import com.pastamon.engine.world.TileMap
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.navigation.navigateToBattle
import kotlinx.coroutines.flow.collectLatest

/**
 * Overworld screen composable - the main gameplay area.
 * Players explore the world, encounter wild Pastamon, and interact with NPCs.
 */
@Composable
fun OverworldScreen(
    navController: NavController,
    viewModel: OverworldViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMessageDialog by remember { mutableStateOf(false) }
    var currentMessage by remember { mutableStateOf("") }
    var showDialogueBox by remember { mutableStateOf(false) }
    var dialogueLines by remember { mutableStateOf<List<String>>(emptyList()) }
    var dialogueIndex by remember { mutableIntStateOf(0) }

    // Handle events
    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is OverworldEvent.WildEncounter -> {
                    // Only navigate with a valid species id; navigating with a
                    // null id would start an uninitialized (unplayable) battle.
                    event.pastamonId.toIntOrNull()?.takeIf { it > 0 }?.let { speciesId ->
                        navController.navigateToBattle(wildPastamonId = speciesId)
                    }
                }
                is OverworldEvent.TrainerBattle -> {
                    navController.navigateToBattle(enemyTrainerId = event.trainerId)
                }
                is OverworldEvent.ShowMessage -> {
                    currentMessage = event.text
                    showMessageDialog = true
                }
                is OverworldEvent.ShowDialogue -> {
                    dialogueLines = event.lines
                    dialogueIndex = 0
                    showDialogueBox = true
                }
                is OverworldEvent.OpenShop -> {
                    navController.navigate(Screen.Shop.createRoute(event.shopId))
                }
                is OverworldEvent.OpenMenu -> {
                    navController.navigate(Screen.Menu.route)
                }
                is OverworldEvent.StoryEvent -> {
                    // Handle story event
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Game World Canvas
        GameWorldView(
            uiState = uiState,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .align(Alignment.TopCenter)
        )

        // Location name overlay
        uiState.currentLocation?.let { location ->
            LocationNameBadge(
                locationName = location.name,
                mealPeriod = uiState.currentMealPeriod,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }

        // Menu button
        FloatingActionButton(
            onClick = { viewModel.openMenu() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(48.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menu"
            )
        }

        // D-Pad controller
        DPadController(
            onDirectionPressed = { direction -> viewModel.movePlayer(direction) },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        )

        // Action buttons (A and B)
        ActionButtons(
            onAPressed = { viewModel.interactWithFacing() },
            onBPressed = { /* Cancel / Run */ },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        )

        // Message dialog
        if (showMessageDialog) {
            MessageBox(
                message = currentMessage,
                onDismiss = { showMessageDialog = false },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 80.dp)
            )
        }

        // Dialogue box
        if (showDialogueBox && dialogueLines.isNotEmpty()) {
            DialogueBox(
                text = dialogueLines.getOrElse(dialogueIndex) { "" },
                hasMore = dialogueIndex < dialogueLines.size - 1,
                onAdvance = {
                    if (dialogueIndex < dialogueLines.size - 1) {
                        dialogueIndex++
                    } else {
                        showDialogueBox = false
                        dialogueIndex = 0
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 80.dp)
            )
        }
    }
}

@Composable
private fun GameWorldView(
    uiState: OverworldUiState,
    modifier: Modifier = Modifier
) {
    val skyTint = remember(uiState.currentMealPeriod) {
        getMealPeriodSkyTint(uiState.currentMealPeriod)
    }

    // Animate player position for smooth movement
    val animatedPlayerX by animateFloatAsState(
        targetValue = uiState.playerPosition.x.toFloat(),
        animationSpec = tween(durationMillis = 150, easing = LinearEasing),
        label = "playerX"
    )
    val animatedPlayerY by animateFloatAsState(
        targetValue = uiState.playerPosition.y.toFloat(),
        animationSpec = tween(durationMillis = 150, easing = LinearEasing),
        label = "playerY"
    )

    // Walking animation - bob effect when position is changing
    val isMoving = animatedPlayerX != uiState.playerPosition.x.toFloat() ||
                   animatedPlayerY != uiState.playerPosition.y.toFloat()

    val walkBob by animateFloatAsState(
        targetValue = if (isMoving) 1f else 0f,
        animationSpec = if (isMoving) {
            infiniteRepeatable(
                animation = tween(75, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        } else {
            tween(0)
        },
        label = "walkBob"
    )

    Canvas(modifier = modifier.background(Color(0xFF2D5016))) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Calculate tile size to fit viewport
        val viewportTilesX = 15
        val viewportTilesY = 10
        val tileSize = minOf(canvasWidth / viewportTilesX, canvasHeight / viewportTilesY)

        // Camera offset to center on player (using animated position)
        val cameraOffsetX = animatedPlayerX - viewportTilesX / 2f
        val cameraOffsetY = animatedPlayerY - viewportTilesY / 2f

        // Draw tiles
        if (uiState.visibleTiles.isNotEmpty()) {
            for (row in uiState.visibleTiles) {
                for (tile in row) {
                    // Use tile's actual world coordinates, not array indices
                    val screenX = (tile.x.toFloat() - cameraOffsetX) * tileSize
                    val screenY = (tile.y.toFloat() - cameraOffsetY) * tileSize

                    // Only draw if visible
                    if (screenX + tileSize >= 0 && screenX < canvasWidth &&
                        screenY + tileSize >= 0 && screenY < canvasHeight
                    ) {
                        drawTile(tile, screenX, screenY, tileSize)
                    }
                }
            }
        } else {
            // Draw placeholder grid when no tiles loaded
            drawPlaceholderGrid(viewportTilesX, viewportTilesY, tileSize)
        }

        // Draw NPCs
        for (npc in uiState.visibleNpcs) {
            val screenX = (npc.position.x.toFloat() - cameraOffsetX) * tileSize
            val screenY = (npc.position.y.toFloat() - cameraOffsetY) * tileSize

            if (screenX + tileSize >= 0 && screenX < canvasWidth &&
                screenY + tileSize >= 0 && screenY < canvasHeight
            ) {
                drawNPC(npc, screenX, screenY, tileSize)
            }
        }

        // Draw player (always centered, camera follows animated position)
        val playerScreenX = (viewportTilesX / 2f) * tileSize
        val playerScreenY = (viewportTilesY / 2f) * tileSize - (walkBob * tileSize * 0.1f)
        drawPlayer(playerScreenX, playerScreenY, tileSize, uiState.playerFacing)

        // Draw time of day overlay
        if (skyTint.alpha > 0f) {
            drawRect(
                color = Color(skyTint.red, skyTint.green, skyTint.blue, skyTint.alpha),
                topLeft = Offset.Zero,
                size = size
            )
        }
    }
}

private fun DrawScope.drawPlaceholderGrid(tilesX: Int, tilesY: Int, tileSize: Float) {
    for (y in 0 until tilesY) {
        for (x in 0 until tilesX) {
            val screenX = x * tileSize
            val screenY = y * tileSize

            // Alternate ground and grass for visual interest
            val color = if ((x + y) % 2 == 0) {
                Color(0xFF228B22) // Green grass
            } else {
                Color(0xFF32CD32) // Lighter grass
            }

            drawRect(
                color = color,
                topLeft = Offset(screenX, screenY),
                size = Size(tileSize, tileSize)
            )

            // Grid lines
            drawRect(
                color = Color.Black.copy(alpha = 0.1f),
                topLeft = Offset(screenX, screenY),
                size = Size(tileSize, tileSize),
                style = Stroke(width = 1f)
            )
        }
    }
}

private fun DrawScope.drawTile(tile: Tile, x: Float, y: Float, size: Float) {
    val color = getTileColor(tile.type)

    // Draw base tile
    drawRect(
        color = color,
        topLeft = Offset(x, y),
        size = Size(size, size)
    )

    // Draw tile border
    drawRect(
        color = Color.Black.copy(alpha = 0.1f),
        topLeft = Offset(x, y),
        size = Size(size, size),
        style = Stroke(width = 1f)
    )

    // Draw special overlays
    when (tile.type) {
        TileType.GRASS -> drawGrassOverlay(x, y, size)
        TileType.WATER -> drawWaterOverlay(x, y, size)
        TileType.DOOR -> drawDoorOverlay(x, y, size)
        TileType.WARP -> drawWarpOverlay(x, y, size)
        TileType.SIGN -> drawSignOverlay(x, y, size)
        else -> {}
    }
}

private fun DrawScope.drawGrassOverlay(x: Float, y: Float, size: Float) {
    val bladeColor = Color(0xFF32CD32)
    for (i in 0..2) {
        val offsetX = x + size * (0.2f + i * 0.3f)
        drawLine(
            color = bladeColor,
            start = Offset(offsetX, y + size),
            end = Offset(offsetX, y + size * 0.6f),
            strokeWidth = 2f
        )
    }
}

private fun DrawScope.drawWaterOverlay(x: Float, y: Float, size: Float) {
    val waveColor = Color.White.copy(alpha = 0.3f)
    drawLine(
        color = waveColor,
        start = Offset(x + size * 0.2f, y + size * 0.4f),
        end = Offset(x + size * 0.8f, y + size * 0.4f),
        strokeWidth = 2f
    )
    drawLine(
        color = waveColor,
        start = Offset(x + size * 0.3f, y + size * 0.6f),
        end = Offset(x + size * 0.7f, y + size * 0.6f),
        strokeWidth = 2f
    )
}

private fun DrawScope.drawDoorOverlay(x: Float, y: Float, size: Float) {
    // Door frame
    drawRect(
        color = Color(0xFF4A3728),
        topLeft = Offset(x + size * 0.2f, y + size * 0.1f),
        size = Size(size * 0.6f, size * 0.9f)
    )
    // Door handle
    drawCircle(
        color = Color.Yellow,
        radius = size * 0.05f,
        center = Offset(x + size * 0.7f, y + size * 0.5f)
    )
}

private fun DrawScope.drawWarpOverlay(x: Float, y: Float, size: Float) {
    drawCircle(
        color = Color.Magenta.copy(alpha = 0.5f),
        radius = size * 0.3f,
        center = Offset(x + size / 2, y + size / 2)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.3f),
        radius = size * 0.15f,
        center = Offset(x + size / 2, y + size / 2)
    )
}

private fun DrawScope.drawSignOverlay(x: Float, y: Float, size: Float) {
    // Sign post
    drawRect(
        color = Color(0xFF8B4513),
        topLeft = Offset(x + size * 0.45f, y + size * 0.5f),
        size = Size(size * 0.1f, size * 0.5f)
    )
    // Sign board
    drawRect(
        color = Color(0xFFDEB887),
        topLeft = Offset(x + size * 0.2f, y + size * 0.2f),
        size = Size(size * 0.6f, size * 0.35f)
    )
}

private fun DrawScope.drawPlayer(x: Float, y: Float, size: Float, facing: Direction) {
    // Player body (red circle)
    drawCircle(
        color = Color.Red,
        radius = size * 0.35f,
        center = Offset(x + size / 2, y + size / 2)
    )

    // Player outline
    drawCircle(
        color = Color.DarkGray,
        radius = size * 0.35f,
        center = Offset(x + size / 2, y + size / 2),
        style = Stroke(width = 2f)
    )

    // Direction indicator (white dot showing facing direction)
    val indicatorOffset = when (facing) {
        Direction.UP -> Offset(0f, -size * 0.2f)
        Direction.DOWN -> Offset(0f, size * 0.2f)
        Direction.LEFT -> Offset(-size * 0.2f, 0f)
        Direction.RIGHT -> Offset(size * 0.2f, 0f)
    }

    drawCircle(
        color = Color.White,
        radius = size * 0.1f,
        center = Offset(
            x + size / 2 + indicatorOffset.x,
            y + size / 2 + indicatorOffset.y
        )
    )
}

private fun DrawScope.drawNPC(npc: NPC, x: Float, y: Float, size: Float) {
    // Different colors based on NPC type (determined by trainerInfo)
    val isTrainer = npc.trainerInfo != null
    val trainerClass = npc.trainerInfo?.trainerClass?.lowercase() ?: ""

    val bodyColor = when {
        trainerClass.contains("gym") || trainerClass.contains("leader") -> Color(0xFFFFD700) // Gold
        trainerClass.contains("shop") || trainerClass.contains("keeper") -> Color(0xFF90EE90) // Light green
        trainerClass.contains("heal") || trainerClass.contains("nurse") -> Color(0xFFFF69B4) // Pink
        trainerClass.contains("rival") -> Color(0xFFFFA500) // Orange
        trainerClass.contains("grunt") || trainerClass.contains("admin") || trainerClass.contains("team") -> Color(0xFF800080) // Purple
        isTrainer -> Color.Blue
        else -> Color.Green
    }

    // NPC body
    drawCircle(
        color = bodyColor,
        radius = size * 0.35f,
        center = Offset(x + size / 2, y + size / 2)
    )

    // NPC outline
    drawCircle(
        color = Color.DarkGray,
        radius = size * 0.35f,
        center = Offset(x + size / 2, y + size / 2),
        style = Stroke(width = 2f)
    )

    // Direction indicator
    val facing = npc.facingDirection
    val indicatorOffset = when (facing) {
        Direction.UP -> Offset(0f, -size * 0.2f)
        Direction.DOWN -> Offset(0f, size * 0.2f)
        Direction.LEFT -> Offset(-size * 0.2f, 0f)
        Direction.RIGHT -> Offset(size * 0.2f, 0f)
    }

    drawCircle(
        color = Color.White,
        radius = size * 0.1f,
        center = Offset(
            x + size / 2 + indicatorOffset.x,
            y + size / 2 + indicatorOffset.y
        )
    )

    // Trainer exclamation indicator
    if (isTrainer) {
        drawCircle(
            color = Color.Yellow,
            radius = size * 0.08f,
            center = Offset(x + size * 0.8f, y + size * 0.2f)
        )
    }
}

private fun getTileColor(type: TileType): Color {
    return when (type) {
        TileType.GROUND -> Color(0xFF8B7355)
        TileType.WATER -> Color(0xFF4169E1)
        TileType.WALL -> Color(0xFF696969)
        TileType.GRASS -> Color(0xFF228B22)
        TileType.DOOR -> Color(0xFF8B4513)
        TileType.STAIRS_UP -> Color(0xFFD2691E)
        TileType.STAIRS_DOWN -> Color(0xFFA0522D)
        TileType.BRIDGE -> Color(0xFFDEB887)
        TileType.LEDGE -> Color(0xFF6B8E23)
        TileType.SAND -> Color(0xFFF4A460)
        TileType.SNOW -> Color(0xFFFFFAFA)
        TileType.ICE -> Color(0xFFADD8E6)
        TileType.LAVA -> Color(0xFFFF4500)
        TileType.PATH -> Color(0xFFD2B48C)
        TileType.COUNTER -> Color(0xFF8B4513)
        TileType.SIGN -> Color(0xFFCD853F)
        TileType.WARP -> Color(0xFF9932CC)
        TileType.HIDDEN_ITEM -> Color(0xFF8B7355)
        TileType.CUT_TREE -> Color(0xFF006400)
        TileType.ROCK_SMASH -> Color(0xFFA9A9A9)
        TileType.STRENGTH_ROCK -> Color(0xFF808080)
    }
}

private fun getMealPeriodSkyTint(mealPeriod: MealPeriod): SkyTint {
    return when (mealPeriod) {
        MealPeriod.BREAKFAST -> SkyTint.DAWN
        MealPeriod.BRUNCH, MealPeriod.LUNCH, MealPeriod.SIESTA -> SkyTint.DAY
        MealPeriod.APERITIVO -> SkyTint.SUNSET
        MealPeriod.DINNER -> SkyTint.DUSK
        MealPeriod.LATE_NIGHT, MealPeriod.MIDNIGHT -> SkyTint.NIGHT
    }
}

@Composable
private fun LocationNameBadge(
    locationName: String,
    mealPeriod: MealPeriod,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = locationName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = getMealPeriodDisplayName(mealPeriod),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

private fun getMealPeriodDisplayName(mealPeriod: MealPeriod): String {
    return when (mealPeriod) {
        MealPeriod.BREAKFAST -> "Colazione"
        MealPeriod.BRUNCH -> "Brunch"
        MealPeriod.LUNCH -> "Pranzo"
        MealPeriod.SIESTA -> "Siesta"
        MealPeriod.APERITIVO -> "Aperitivo"
        MealPeriod.DINNER -> "Cena"
        MealPeriod.LATE_NIGHT -> "Dopocena"
        MealPeriod.MIDNIGHT -> "Mezzanotte"
    }
}

@Composable
private fun DPadController(
    onDirectionPressed: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background circle
        Surface(
            modifier = Modifier.size(140.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
            tonalElevation = 4.dp
        ) {}

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Up button
            IconButton(
                onClick = { onDirectionPressed(Direction.UP) },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Up",
                    modifier = Modifier.size(32.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left button
                IconButton(
                    onClick = { onDirectionPressed(Direction.LEFT) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Left",
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.size(36.dp))

                // Right button
                IconButton(
                    onClick = { onDirectionPressed(Direction.RIGHT) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Right",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Down button
            IconButton(
                onClick = { onDirectionPressed(Direction.DOWN) },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Down",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionButtons(
    onAPressed: () -> Unit,
    onBPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // B button
        FloatingActionButton(
            onClick = onBPressed,
            modifier = Modifier.size(56.dp),
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = "B",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // A button (larger, primary action)
        FloatingActionButton(
            onClick = onAPressed,
            modifier = Modifier.size(72.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = "A",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun MessageBox(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures { onDismiss() }
            },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap to continue",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun DialogueBox(
    text: String,
    hasMore: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures { onAdvance() }
            },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (hasMore) ">" else "x",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
