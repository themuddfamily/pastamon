package com.pastamon.presentation.screens.pastadex

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.screens.pastadex.components.pastamon.PastadexGridCard
import com.pastamon.presentation.screens.pastadex.components.pastamon.PastadexListItem
import com.pastamon.presentation.screens.pastadex.components.pastamon.TypeBadge
import com.pastamon.presentation.screens.pastadex.components.pastamon.TypeBadgeSize

/**
 * The main Pastadex screen showing all Pastamon entries.
 *
 * @param navController Navigation controller for navigating to detail screens
 * @param viewModel The PastadexViewModel instance
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastadexScreen(
    navController: NavController,
    viewModel: PastadexViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var isGridView by remember { mutableStateOf(true) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showTypeFilter by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pastadex") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // View toggle
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = if (isGridView) "List view" else "Grid view"
                        )
                    }

                    // Sort button
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.Sort,
                                contentDescription = "Sort"
                            )
                        }
                        SortDropdownMenu(
                            expanded = showSortMenu,
                            currentSort = uiState.sortOrder,
                            onDismiss = { showSortMenu = false },
                            onSortSelected = { sortOrder ->
                                viewModel.setSortOrder(sortOrder)
                                showSortMenu = false
                            }
                        )
                    }

                    // Filter button
                    IconButton(onClick = { showTypeFilter = !showTypeFilter }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Completion stats header
            CompletionStatsHeader(
                seenCount = uiState.seenCount,
                caughtCount = uiState.caughtCount,
                totalCount = uiState.totalCount,
                modifier = Modifier.fillMaxWidth()
            )

            // Search bar
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.search(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Type filter chips (expandable)
            if (showTypeFilter) {
                TypeFilterChips(
                    selectedType = uiState.typeFilter,
                    onTypeSelected = { viewModel.filterByType(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Status filter chips
            StatusFilterChips(
                filter = uiState.filter,
                onShowOnlyCaught = { viewModel.filterByCaughtStatus(showOnlyCaught = it) },
                onShowOnlyUncaught = { viewModel.filterByCaughtStatus(showOnlyUncaught = it) },
                onClearFilters = { viewModel.clearFilters() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Loading indicator
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                // Error state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.error ?: "An error occurred",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                // Entries list/grid
                if (isGridView) {
                    PastadexGrid(
                        entries = uiState.filteredEntries,
                        onEntryClick = { speciesId ->
                            navController.navigate(Screen.PastadexDetail.createRoute(speciesId))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    PastadexList(
                        entries = uiState.filteredEntries,
                        onEntryClick = { speciesId ->
                            navController.navigate(Screen.PastadexDetail.createRoute(speciesId))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * Header showing completion statistics.
 */
@Composable
fun CompletionStatsHeader(
    seenCount: Int,
    caughtCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val seenProgress = seenCount.toFloat() / totalCount
    val caughtProgress = caughtCount.toFloat() / totalCount

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Seen",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$seenCount / $totalCount",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Caught",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$caughtCount / $totalCount",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                LinearProgressIndicator(
                    progress = { seenProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                LinearProgressIndicator(
                    progress = { caughtProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

/**
 * Search bar component.
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search by name...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

/**
 * Type filter chips.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeFilterChips(
    selectedType: PastamonType?,
    onTypeSelected: (PastamonType?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 80.dp),
        modifier = modifier.height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        // "All" chip
        item {
            FilterChip(
                selected = selectedType == null,
                onClick = { onTypeSelected(null) },
                label = { Text("All", style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.height(32.dp)
            )
        }

        items(PastamonType.entries.toList()) { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = {
                    onTypeSelected(if (selectedType == type) null else type)
                },
                label = {
                    TypeBadge(type = type, size = TypeBadgeSize.Small)
                },
                modifier = Modifier.height(32.dp)
            )
        }
    }
}

/**
 * Status filter chips (caught/uncaught).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusFilterChips(
    filter: PastadexFilter,
    onShowOnlyCaught: (Boolean) -> Unit,
    onShowOnlyUncaught: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = filter.showOnlyCaught,
            onClick = { onShowOnlyCaught(!filter.showOnlyCaught) },
            label = { Text("Caught") }
        )
        FilterChip(
            selected = filter.showOnlyUncaught,
            onClick = { onShowOnlyUncaught(!filter.showOnlyUncaught) },
            label = { Text("Uncaught") }
        )

        if (filter.searchQuery.isNotEmpty() || filter.typeFilter != null ||
            filter.showOnlyCaught || filter.showOnlyUncaught
        ) {
            Spacer(modifier = Modifier.weight(1f))
            FilterChip(
                selected = false,
                onClick = onClearFilters,
                label = { Text("Clear") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear filters",
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

/**
 * Sort dropdown menu.
 */
@Composable
fun SortDropdownMenu(
    expanded: Boolean,
    currentSort: SortOrder,
    onDismiss: () -> Unit,
    onSortSelected: (SortOrder) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        SortOrder.entries.forEach { sortOrder ->
            DropdownMenuItem(
                text = {
                    Text(
                        text = sortOrder.toDisplayString(),
                        fontWeight = if (sortOrder == currentSort) FontWeight.Bold else FontWeight.Normal
                    )
                },
                onClick = { onSortSelected(sortOrder) }
            )
        }
    }
}

/**
 * Grid view of Pastadex entries.
 */
@Composable
fun PastadexGrid(
    entries: List<PastadexEntry>,
    onEntryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 100.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(entries) { entry ->
            PastadexGridCard(
                speciesId = entry.speciesId,
                name = entry.displayName,
                types = entry.types,
                isSeen = entry.isSeen,
                isCaught = entry.isCaught,
                onClick = if (entry.isSeen) {
                    { onEntryClick(entry.speciesId) }
                } else null
            )
        }
    }
}

/**
 * List view of Pastadex entries.
 */
@Composable
fun PastadexList(
    entries: List<PastadexEntry>,
    onEntryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(entries) { entry ->
            PastadexListItem(
                speciesId = entry.speciesId,
                name = entry.displayName,
                types = entry.types,
                isSeen = entry.isSeen,
                isCaught = entry.isCaught,
                onClick = if (entry.isSeen) {
                    { onEntryClick(entry.speciesId) }
                } else null
            )
        }
    }
}

/**
 * Extension function to convert SortOrder to display string.
 */
fun SortOrder.toDisplayString(): String = when (this) {
    SortOrder.NUMBER_ASC -> "Number (Ascending)"
    SortOrder.NUMBER_DESC -> "Number (Descending)"
    SortOrder.NAME_ASC -> "Name (A-Z)"
    SortOrder.NAME_DESC -> "Name (Z-A)"
    SortOrder.TYPE -> "Type"
    SortOrder.CAUGHT_FIRST -> "Caught First"
    SortOrder.CAUGHT_LAST -> "Caught Last"
}
