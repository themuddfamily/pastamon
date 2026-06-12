package com.pastamon.presentation.screens.battle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.SauceCoat
import com.pastamon.domain.model.battle.SauceType
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.presentation.components.battle.BattleAnimationContainer
import com.pastamon.presentation.components.battle.CompactTemperatureDisplay
import com.pastamon.presentation.components.battle.HPBar
import com.pastamon.presentation.components.battle.MoveSelector
import com.pastamon.presentation.components.battle.SauceIndicator
import com.pastamon.presentation.components.battle.getSauceColor
import com.pastamon.presentation.theme.TypeColors

/**
 * Battle screen composable - handles Pastamon battles.
 * Can be either a wild encounter or a trainer battle.
 *
 * @param navController Navigation controller for screen transitions
 * @param viewModel The battle view model
 */
@Composable
fun BattleScreen(
    navController: NavController,
    viewModel: BattleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentAnimation by remember { mutableStateOf<AnimationType?>(null) }
    var currentMessage by remember { mutableStateOf<String?>(null) }

    // Handle one-time events
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is BattleUiEvent.BowlShake -> {
                    currentAnimation = AnimationType.POKEBALL_SHAKE
                }
                is BattleUiEvent.BattleComplete -> {
                    navController.popBackStack()
                }
                is BattleUiEvent.ShowAnimation -> {
                    // Map animation type string to AnimationType
                }
            }
        }
    }

    // Show messages from battle
    LaunchedEffect(uiState.battleMessages) {
        if (uiState.battleMessages.isNotEmpty()) {
            currentMessage = uiState.battleMessages.last()
        }
    }

    BattleScreenContent(
        uiState = uiState,
        currentAnimation = currentAnimation,
        currentMessage = currentMessage,
        onAnimationComplete = { currentAnimation = null },
        onMessageDismiss = {
            currentMessage = null
            // Let the ViewModel leave SHOWING_MESSAGE, otherwise the message
            // box is re-shown from uiState and the battle soft-locks.
            viewModel.onMessageDismissed()
        },
        onFightClick = viewModel::onFightPressed,
        onBagClick = viewModel::onBagPressed,
        onPastamonClick = viewModel::onPastamonPressed,
        onRunClick = viewModel::onFlee,
        // Quick-catch goes through the bag path so a bowl is actually consumed.
        onCatchClick = { viewModel.onBagItemSelected("pasta_bowl") },
        onMoveSelected = { index ->
            val move = uiState.availableMoves.getOrNull(index)
            move?.let { viewModel.onMoveSelected(it.id) }
        },
        onBackFromMoves = viewModel::onBackFromMoves,
        onBagItemSelected = viewModel::onBagItemSelected,
        onBackFromBag = viewModel::onBackFromBag,
        onSwitchPastamon = viewModel::onSwitchPastamon,
        onBackFromTeam = viewModel::onBackFromTeam,
        onBattleEnd = { navController.popBackStack() }
    )
}

/**
 * Battle screen content (stateless for preview).
 */
@Composable
private fun BattleScreenContent(
    uiState: BattleUiState,
    currentAnimation: AnimationType?,
    currentMessage: String?,
    onAnimationComplete: () -> Unit,
    onMessageDismiss: () -> Unit,
    onFightClick: () -> Unit,
    onBagClick: () -> Unit,
    onPastamonClick: () -> Unit,
    onRunClick: () -> Unit,
    onCatchClick: () -> Unit,
    onMoveSelected: (Int) -> Unit,
    onBackFromMoves: () -> Unit,
    onBagItemSelected: (String) -> Unit,
    onBackFromBag: () -> Unit,
    onSwitchPastamon: (Int) -> Unit,
    onBackFromTeam: () -> Unit,
    onBattleEnd: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top section - Enemy Pastamon
            EnemyPastamonSection(
                pastamon = uiState.enemyPastamon,
                currentAnimation = if (currentAnimation == AnimationType.TAKE_DAMAGE &&
                    uiState.currentPhase == BattlePhase.ANIMATING) currentAnimation else null,
                onAnimationComplete = onAnimationComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.35f)
            )

            // Middle section - Battle arena with temperature
            BattleArenaSection(
                temperature = uiState.currentTemperature,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.1f)
            )

            // Bottom section - Player Pastamon
            PlayerPastamonSection(
                pastamon = uiState.playerPastamon,
                currentAnimation = currentAnimation,
                onAnimationComplete = onAnimationComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.25f)
            )

            // Action/Message area
            ActionSection(
                uiState = uiState,
                currentMessage = currentMessage,
                onMessageDismiss = onMessageDismiss,
                onFightClick = onFightClick,
                onBagClick = onBagClick,
                onPastamonClick = onPastamonClick,
                onRunClick = onRunClick,
                onCatchClick = onCatchClick,
                onBattleEnd = onBattleEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.3f)
            )
        }

        // Move selector overlay
        AnimatedVisibility(
            visible = uiState.showMoveSelector,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            MoveSelector(
                moves = uiState.availableMoves.map { move ->
                    com.pastamon.presentation.screens.battle.MoveUiForSelector(
                        id = move.id,
                        name = move.name,
                        type = move.type,
                        categoryName = move.category.name,
                        power = move.power,
                        accuracy = move.accuracy,
                        currentPp = move.pp,
                        maxPp = move.maxPp,
                        description = "",
                        isDisabled = false
                    )
                },
                onMoveSelected = onMoveSelected,
                onBackPressed = onBackFromMoves
            )
        }

        // Bag menu overlay
        AnimatedVisibility(
            visible = uiState.showBagMenu,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BattleBagMenu(
                items = uiState.bagItems,
                isWildBattle = uiState.isWildBattle,
                onItemSelected = onBagItemSelected,
                onBackPressed = onBackFromBag
            )
        }

        // Team selector overlay
        AnimatedVisibility(
            visible = uiState.showTeamSelector,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BattleTeamSelector(
                team = uiState.playerTeam,
                activeIndex = uiState.playerActiveIndex,
                onPastamonSelected = onSwitchPastamon,
                onBackPressed = onBackFromTeam
            )
        }
    }
}

/**
 * Wrapper class for MoveSelector that matches its expected interface.
 */
data class MoveUiForSelector(
    val id: String,
    val name: String,
    val type: PastamonType,
    val categoryName: String,
    val power: Int?,
    val accuracy: Int?,
    val currentPp: Int,
    val maxPp: Int,
    val description: String,
    val isDisabled: Boolean = false
) {
    val isOutOfPp: Boolean
        get() = currentPp <= 0

    val ppText: String
        get() = "$currentPp/$maxPp"
}

/**
 * Enemy Pastamon display section.
 */
@Composable
private fun EnemyPastamonSection(
    pastamon: BattlePastamonUi?,
    currentAnimation: AnimationType?,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(16.dp)
    ) {
        if (pastamon != null) {
            // Info card (top-left)
            PastamonInfoCard(
                pastamon = pastamon,
                isPlayer = false,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .width(200.dp)
            )

            // Sprite (center-right)
            BattleAnimationContainer(
                animationType = currentAnimation,
                onAnimationComplete = onAnimationComplete,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                PastamonSprite(
                    pastamon = pastamon,
                    isBackSprite = false,
                    modifier = Modifier.size(120.dp)
                )
            }
        }
    }
}

/**
 * Player Pastamon display section.
 */
@Composable
private fun PlayerPastamonSection(
    pastamon: BattlePastamonUi?,
    currentAnimation: AnimationType?,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(16.dp)
    ) {
        if (pastamon != null) {
            // Sprite (center-left) - back view
            BattleAnimationContainer(
                animationType = currentAnimation,
                onAnimationComplete = onAnimationComplete,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                PastamonSprite(
                    pastamon = pastamon,
                    isBackSprite = true,
                    modifier = Modifier.size(140.dp)
                )
            }

            // Info card (bottom-right)
            PastamonInfoCard(
                pastamon = pastamon,
                isPlayer = true,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(220.dp)
            )
        }
    }
}

/**
 * Battle arena section with temperature gauge.
 */
@Composable
private fun BattleArenaSection(
    temperature: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Ground/arena visual
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    RoundedCornerShape(2.dp)
                )
        )

        // Temperature display
        CompactTemperatureDisplay(
            currentTemperature = temperature,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

/**
 * Action/message section at the bottom.
 */
@Composable
private fun ActionSection(
    uiState: BattleUiState,
    currentMessage: String?,
    onMessageDismiss: () -> Unit,
    onFightClick: () -> Unit,
    onBagClick: () -> Unit,
    onPastamonClick: () -> Unit,
    onRunClick: () -> Unit,
    onCatchClick: () -> Unit,
    onBattleEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 8.dp
    ) {
        when {
            // Show message
            currentMessage != null || uiState.currentPhase == BattlePhase.SHOWING_MESSAGE -> {
                MessageBox(
                    message = currentMessage ?: uiState.battleMessages.lastOrNull() ?: "",
                    onClick = onMessageDismiss,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            // Battle ended
            uiState.currentPhase == BattlePhase.BATTLE_END -> {
                BattleEndDisplay(
                    result = uiState.result,
                    onContinue = onBattleEnd,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            // Action selection
            uiState.currentPhase == BattlePhase.SELECTING_ACTION -> {
                ActionMenu(
                    isWildBattle = uiState.isWildBattle,
                    canCatch = uiState.canCatch,
                    onFightClick = onFightClick,
                    onBagClick = onBagClick,
                    onPastamonClick = onPastamonClick,
                    onRunClick = onRunClick,
                    onCatchClick = onCatchClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            // Animating - show waiting state
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Pastamon info card showing name, level, HP, and status.
 */
@Composable
private fun PastamonInfoCard(
    pastamon: BattlePastamonUi,
    isPlayer: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Name and level row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pastamon.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Lv${pastamon.level}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Type badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pastamon.types.forEach { type ->
                    TypeBadge(type = type)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // HP Bar
            HPBar(
                currentHp = pastamon.currentHp,
                maxHp = pastamon.maxHp,
                showNumbers = isPlayer,
                showLabel = true
            )

            // Sauce indicator (if present)
            pastamon.sauceCoat?.let { sauce ->
                Spacer(modifier = Modifier.height(4.dp))
                SauceIndicatorCompact(sauceCoat = sauce)
            }
        }
    }
}

/**
 * Compact sauce indicator for info card.
 */
@Composable
private fun SauceIndicatorCompact(
    sauceCoat: SauceCoat,
    modifier: Modifier = Modifier
) {
    val sauceColor = getSauceColor(sauceCoat.type)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(sauceColor.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(sauceColor)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "${sauceCoat.turnsRemaining}t",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Type badge component.
 */
@Composable
private fun TypeBadge(
    type: PastamonType,
    modifier: Modifier = Modifier
) {
    val backgroundColor = TypeColors.getColor(type)
    val textColor = TypeColors.getOnColor(type)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = type.name,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

/**
 * Battle sprite: renders the species' procedural shaded sprite.
 * The player's Pastamon (back view) is mirrored so it reads as facing away.
 */
@Composable
private fun PastamonSprite(
    pastamon: BattlePastamonUi,
    isBackSprite: Boolean,
    modifier: Modifier = Modifier
) {
    val species = remember(pastamon.speciesId) {
        PastamonDataSource.getById(pastamon.speciesId)
    }

    if (species != null) {
        com.pastamon.presentation.components.pastamon.PastamonSprite(
            species = species,
            size = if (isBackSprite) 140.dp else 120.dp,
            isBattleSprite = true,
            modifier = modifier.graphicsLayer {
                if (isBackSprite) scaleX = -1f
            }
        )
    } else {
        // Unknown species: fall back to a type-tinted disc
        val typeColor = if (pastamon.types.isNotEmpty()) {
            TypeColors.getColor(pastamon.types.first())
        } else {
            MaterialTheme.colorScheme.primary
        }
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(typeColor.copy(alpha = 0.3f))
                .border(3.dp, typeColor, CircleShape)
        )
    }
}

/**
 * Message box for battle text.
 */
@Composable
private fun MessageBox(
    message: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap to continue...",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

/**
 * Action menu with Fight, Bag, Pastamon, Run buttons.
 */
@Composable
private fun ActionMenu(
    isWildBattle: Boolean,
    canCatch: Boolean,
    onFightClick: () -> Unit,
    onBagClick: () -> Unit,
    onPastamonClick: () -> Unit,
    onRunClick: () -> Unit,
    onCatchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "What will you do?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Action buttons grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                text = "FIGHT",
                color = Color(0xFFF44336),
                onClick = onFightClick,
                modifier = Modifier.weight(1f)
            )
            ActionButton(
                text = "BAG",
                color = Color(0xFF4CAF50),
                onClick = onBagClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                text = "PASTAMON",
                color = Color(0xFF2196F3),
                onClick = onPastamonClick,
                modifier = Modifier.weight(1f)
            )

            // CATCH is an extra option in wild battles; RUN must stay
            // available so the player can always flee a wild encounter.
            if (isWildBattle && canCatch) {
                ActionButton(
                    text = "CATCH",
                    color = Color(0xFFFF9800),
                    onClick = onCatchClick,
                    modifier = Modifier.weight(1f)
                )
            }

            ActionButton(
                text = "RUN",
                color = Color(0xFF9E9E9E),
                onClick = onRunClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Action button component.
 */
@Composable
private fun ActionButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * In-battle bag menu listing usable items (catching bowls).
 * Mirrors the MoveSelector layout: header with back button, then item list.
 */
@Composable
private fun BattleBagMenu(
    items: List<BattleBagItemUi>,
    isWildBattle: Boolean,
    onItemSelected: (String) -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header with back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Bag",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!isWildBattle && items.isNotEmpty()) {
                Text(
                    text = "Can't catch a trainer's Pastamon!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No usable items",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        BagItemRow(
                            item = item,
                            enabled = isWildBattle,
                            onClick = { onItemSelected(item.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single bag item row showing name, description, and quantity.
 */
@Composable
private fun BagItemRow(
    item: BattleBagItemUi,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alpha = if (enabled) 1f else 0.5f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f * alpha))
            .border(
                width = 2.dp,
                color = Color(0xFF4CAF50).copy(alpha = alpha),
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (enabled) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .alpha(alpha)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "x${item.quantity}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * In-battle team selector for switching Pastamon.
 * Mirrors the bag/move overlay layout: header with back button, then team list.
 * The active Pastamon and fainted Pastamon are non-selectable, matching
 * BattleEngine's switch validation.
 */
@Composable
private fun BattleTeamSelector(
    team: List<BattlePastamonUi>,
    activeIndex: Int,
    onPastamonSelected: (Int) -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header with back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Pastamon",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (team.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Pastamon in team",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(team) { index, member ->
                        TeamMemberRow(
                            member = member,
                            isActive = index == activeIndex,
                            onClick = { onPastamonSelected(index) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single team member row showing name, level, HP, and status.
 * Disabled (non-selectable) when the member is the active Pastamon or fainted.
 */
@Composable
private fun TeamMemberRow(
    member: BattlePastamonUi,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFainted = member.currentHp <= 0
    val enabled = !isActive && !isFainted
    val alpha = if (enabled) 1f else 0.5f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f * alpha))
            .border(
                width = 2.dp,
                color = Color(0xFF2196F3).copy(alpha = alpha),
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (enabled) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .alpha(alpha)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lv${member.level}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                member.statusEffect?.let { status ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = status.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            HPBar(
                currentHp = member.currentHp,
                maxHp = member.maxHp,
                height = 8.dp,
                showNumbers = true,
                showLabel = false
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        when {
            isActive -> Text(
                text = "ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2196F3)
            )
            isFainted -> Text(
                text = "FAINTED",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/**
 * Battle end display showing results.
 */
@Composable
private fun BattleEndDisplay(
    result: BattleResult?,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (result) {
            is BattleResult.Victory -> {
                Text(
                    text = "VICTORY!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
            }
            is BattleResult.Defeat -> {
                Text(
                    text = "DEFEAT",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF44336)
                )
            }
            is BattleResult.Fled -> {
                Text(
                    text = "Got away safely!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            is BattleResult.Caught -> {
                Text(
                    text = "CAUGHT!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800)
                )
            }
            null -> {
                Text(
                    text = "Battle Ended",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(text = "Continue")
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 700)
@Composable
private fun BattleScreenPreview() {
    val previewPlayer = BattlePastamonUi(
        speciesId = 1,
        name = "Spaghettini",
        level = 25,
        currentHp = 65,
        maxHp = 100,
        hpPercent = 0.65f,
        types = listOf(PastamonType.WHEAT, PastamonType.FIRE),
        statusEffect = null,
        sauceCoat = SauceCoat(SauceType.MARINARA, 3)
    )
    val previewState = BattleUiState(
        playerPastamon = previewPlayer,
        playerTeam = listOf(
            previewPlayer,
            BattlePastamonUi(
                speciesId = 30,
                name = "Fusillux",
                level = 22,
                currentHp = 0,
                maxHp = 80,
                hpPercent = 0f,
                types = listOf(PastamonType.WHEAT),
                statusEffect = null,
                sauceCoat = null
            )
        ),
        playerActiveIndex = 0,
        enemyPastamon = BattlePastamonUi(
            speciesId = 5,
            name = "Raviolion",
            level = 23,
            currentHp = 45,
            maxHp = 85,
            hpPercent = 0.53f,
            types = listOf(PastamonType.MEAT),
            statusEffect = null,
            sauceCoat = null
        ),
        currentTemperature = 75,
        availableMoves = listOf(
            MoveUi(
                id = "tackle",
                name = "Pasta Slam",
                type = PastamonType.WHEAT,
                category = MoveCategory.PHYSICAL,
                power = 50,
                accuracy = 100,
                pp = 25,
                maxPp = 30
            )
        ),
        isWildBattle = true,
        canCatch = true,
        currentPhase = BattlePhase.SELECTING_ACTION
    )

    MaterialTheme {
        BattleScreenContent(
            uiState = previewState,
            currentAnimation = null,
            currentMessage = null,
            onAnimationComplete = {},
            onMessageDismiss = {},
            onFightClick = {},
            onBagClick = {},
            onPastamonClick = {},
            onRunClick = {},
            onCatchClick = {},
            onMoveSelected = {},
            onBackFromMoves = {},
            onBagItemSelected = {},
            onBackFromBag = {},
            onSwitchPastamon = {},
            onBackFromTeam = {},
            onBattleEnd = {}
        )
    }
}
