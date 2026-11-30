package com.eventia.app.ui.events

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventia.app.ui.components.EmptyStateView
import com.eventia.app.ui.components.ErrorStateView
import com.eventia.app.ui.components.EventCard
import com.eventia.app.ui.components.OfflineBanner

@Composable
fun EventsCatalogScreen(
    onEventClick: (Int) -> Unit,
    viewModel: EventsViewModel = hiltViewModel()
) {
    val state = viewModel.catalogState
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Cabecera
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CARTELERA",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Explora Eventos",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(onClick = { viewModel.refreshCatalog() }) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Actualizar",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Buscador
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            placeholder = { Text("Buscar conciertos, talleres, teatro...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(Icons.Outlined.Clear, contentDescription = "Limpiar")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filtros de categorías
        if (state.categories.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.selectedCategoryId == null,
                        onClick = { viewModel.onCategorySelect(null) },
                        label = { Text("Todos") },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (state.selectedCategoryId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    )
                }
                items(state.categories) { category ->
                    val selected = state.selectedCategoryId == category.id
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.onCategorySelect(category.id) },
                        label = { Text(category.name) },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (state.isFromCache) {
            OfflineBanner(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        }

        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            state.errorMessage != null && state.events.isEmpty() -> {
                ErrorStateView(
                    message = state.errorMessage,
                    onRetry = { viewModel.loadInitialData() },
                    modifier = Modifier.fillMaxSize()
                )
            }
            state.events.isEmpty() -> {
                EmptyStateView(
                    title = "Sin resultados",
                    subtitle = "No encontramos eventos con los filtros seleccionados.",
                    actionLabel = "Limpiar filtros",
                    onAction = {
                        viewModel.onSearchQueryChange("")
                        viewModel.onCategorySelect(null)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.events, key = { it.id }) { event ->
                        EventCard(
                            event = event,
                            isFavorite = favoriteIds.contains(event.id),
                            onToggleFavorite = { viewModel.toggleFavorite(event.id) },
                            onClick = { onEventClick(event.id) }
                        )
                    }
                }
            }
        }
    }
}