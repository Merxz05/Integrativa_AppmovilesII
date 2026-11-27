package com.example.quevemos.ui.consensus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.RecommendedMovie
import com.example.quevemos.domain.model.TmdbGenres
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.ui.theme.QuevemosTheme
import com.example.quevemos.ui.theme.SemanticSuccess

/**
 * Pantalla Stateful de Consenso Social ("¿Qué vemos en grupo?").
 */
@Composable
fun ConsensusScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    onMovieClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ConsensusViewModel = viewModel(
        factory = ConsensusViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    ConsensusContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onNavigateToProfiles = onNavigateToProfiles,
        onToggleProfile = viewModel::toggleProfileSelection,
        onToggleRequiredGenre = viewModel::toggleRequiredGenre,
        onClearRequiredGenres = viewModel::clearRequiredGenres,
        onToggleExcludedGenre = viewModel::toggleExcludedGenre,
        onClearSessionFilters = viewModel::clearSessionGenreFilters,
        onCalculateClick = viewModel::findGroupMovies,
        onMovieClick = onMovieClick,
        modifier = modifier
    )
}

/**
 * Pantalla Stateless de Consenso Social en Material Design 3.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConsensusContent(
    uiState: ConsensusUiState,
    onNavigateBack: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    onToggleProfile: (Int) -> Unit,
    onToggleRequiredGenre: (Int) -> Unit = {},
    onClearRequiredGenres: () -> Unit = {},
    onToggleExcludedGenre: (Int) -> Unit = {},
    onClearSessionFilters: () -> Unit = {},
    onCalculateClick: () -> Unit,
    onMovieClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var expandAllGenres by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "¿Qué vemos en grupo?",
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onNavigateToProfiles) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Gestionar perfiles",
                            tint = colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Perfil",
                            color = colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    titleContentColor = colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Bloque 1: Selección de participantes + Filtros rápidos de categorías para hoy
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    border = BorderStroke(1.dp, colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "¿Quiénes ven película hoy?",
                            color = colorScheme.onSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Selecciona 2 o más perfiles para cruzar sus gustos ❤️. Las películas vistas 👁️ o rechazadas 👎 se excluyen automáticamente.",
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (uiState.allProfiles.isEmpty()) {
                            Text(
                                text = "Aún no hay perfiles guardados.",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.allProfiles.forEach { profile ->
                                    val isSelected = profile.id in uiState.selectedProfileIds
                                    val likesCount = uiState.likesCountByProfile[profile.id] ?: 0
                                    val watchedCount = uiState.watchedCountByProfile[profile.id] ?: 0
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onToggleProfile(profile.id) },
                                        label = {
                                            Text(
                                                text = "${profile.avatarEmoji} ${profile.name} ($likesCount ❤️ · $watchedCount 👁️)",
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = if (isSelected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = colorScheme.surfaceVariant,
                                            labelColor = colorScheme.onSurfaceVariant,
                                            selectedContainerColor = colorScheme.primary.copy(alpha = 0.22f),
                                            selectedLabelColor = colorScheme.primary,
                                            selectedLeadingIconColor = colorScheme.primary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSelected,
                                            borderColor = colorScheme.surfaceVariant,
                                            selectedBorderColor = colorScheme.primary
                                        )
                                    )
                                }
                            }
                        }

                        if (uiState.allProfiles.size < 2) {
                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(
                                onClick = onNavigateToProfiles,
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "+ Crear otro perfil invitado para activar el consenso",
                                    color = colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Filtros de categorías en la misma página (Solo ver hoy / Excluir hoy)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "¿Qué tienen ganas de ver hoy?",
                                color = colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = { expandAllGenres = !expandAllGenres },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text(
                                        text = if (expandAllGenres) "Compactar" else "Ver todos (${TmdbGenres.all.size})",
                                        color = colorScheme.primary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (uiState.hasActiveGenreFilters) {
                                    TextButton(
                                        onClick = onClearSessionFilters,
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text(
                                            text = "Limpiar",
                                            color = colorScheme.secondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Fila 1: Elegir categoría específica (ej. Comedia, Misterio, Bélica...) o Todos
                        if (expandAllGenres) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                RequiredAllChip(
                                    selected = uiState.requiredGenreIds.isEmpty(),
                                    onClick = onClearRequiredGenres
                                )
                                TmdbGenres.all.forEach { genre ->
                                    RequiredGenreChip(
                                        name = genre.name,
                                        selected = genre.id in uiState.requiredGenreIds,
                                        onClick = { onToggleRequiredGenre(genre.id) }
                                    )
                                }
                            }
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    RequiredAllChip(
                                        selected = uiState.requiredGenreIds.isEmpty(),
                                        onClick = onClearRequiredGenres
                                    )
                                }
                                items(items = TmdbGenres.all, key = { "req_${it.id}" }) { genre ->
                                    RequiredGenreChip(
                                        name = genre.name,
                                        selected = genre.id in uiState.requiredGenreIds,
                                        onClick = { onToggleRequiredGenre(genre.id) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Fila 2: Excluir categorías hoy (ej. Terror, Drama, Bélica...)
                        Text(
                            text = "Excluir categorías hoy (${uiState.excludedGenreIds.size})",
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        if (expandAllGenres) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TmdbGenres.all.forEach { genre ->
                                    ExcludedGenreChip(
                                        name = genre.name,
                                        excluded = genre.id in uiState.excludedGenreIds,
                                        onClick = { onToggleExcludedGenre(genre.id) }
                                    )
                                }
                            }
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(items = TmdbGenres.all, key = { "exc_${it.id}" }) { genre ->
                                    ExcludedGenreChip(
                                        name = genre.name,
                                        excluded = genre.id in uiState.excludedGenreIds,
                                        onClick = { onToggleExcludedGenre(genre.id) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onCalculateClick,
                            enabled = uiState.canCalculate,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            Text(
                                text = if (uiState.isCalculating) {
                                    "Calculando consenso..."
                                } else {
                                    "Encontrar película para el grupo"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Bloque 2: Estados de carga, error o resultados ordenados de mayor a menor afinidad
            when {
                uiState.isCalculating -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Ordenando películas por afinidad grupal...",
                                    color = colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                            border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = uiState.errorMessage,
                                    color = colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onCalculateClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colorScheme.primary,
                                        contentColor = colorScheme.onPrimary
                                    )
                                ) {
                                    Text("Reintentar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                uiState.hasCalculated && uiState.recommendations.isEmpty() -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No encontramos películas que cumplan con los filtros seleccionados hoy.",
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (uiState.hasActiveGenreFilters) {
                                Spacer(modifier = Modifier.height(10.dp))
                                TextButton(onClick = onClearSessionFilters) {
                                    Text("Quitar filtros de categorías", color = colorScheme.secondary)
                                }
                            }
                        }
                    }
                }

                uiState.recommendations.isNotEmpty() -> {
                    item {
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = "Mejores coincidencias (${uiState.recommendations.size})",
                                color = colorScheme.onBackground,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ordenadas de mayor a menor afinidad con el grupo",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }

                    itemsIndexed(
                        items = uiState.recommendations,
                        key = { _, item -> item.movie.id }
                    ) { index, recommendation ->
                        RecommendationCard(
                            rank = index + 1,
                            recommendation = recommendation,
                            onClick = { onMovieClick(recommendation.movie.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RequiredAllChip(
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = "Todos",
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colorScheme.surfaceVariant,
            labelColor = colorScheme.onSurfaceVariant,
            selectedContainerColor = colorScheme.secondary.copy(alpha = 0.22f),
            selectedLabelColor = colorScheme.secondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colorScheme.surfaceVariant,
            selectedBorderColor = colorScheme.secondary
        )
    )
}

@Composable
private fun RequiredGenreChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = name,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colorScheme.surfaceVariant,
            labelColor = colorScheme.onSurfaceVariant,
            selectedContainerColor = colorScheme.secondary.copy(alpha = 0.22f),
            selectedLabelColor = colorScheme.secondary,
            selectedLeadingIconColor = colorScheme.secondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colorScheme.surfaceVariant,
            selectedBorderColor = colorScheme.secondary
        )
    )
}

@Composable
private fun ExcludedGenreChip(
    name: String,
    excluded: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = excluded,
        onClick = onClick,
        label = {
            Text(
                text = name,
                fontSize = 12.sp,
                fontWeight = if (excluded) FontWeight.Bold else FontWeight.Medium
            )
        },
        leadingIcon = if (excluded) {
            {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Categoría excluida",
                    modifier = Modifier.size(14.dp)
                )
            }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colorScheme.surfaceVariant,
            labelColor = colorScheme.onSurfaceVariant,
            selectedContainerColor = colorScheme.error.copy(alpha = 0.22f),
            selectedLabelColor = colorScheme.error,
            selectedLeadingIconColor = colorScheme.error
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = excluded,
            borderColor = colorScheme.surfaceVariant,
            selectedBorderColor = colorScheme.error
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendationCard(
    rank: Int,
    recommendation: RecommendedMovie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val movie = recommendation.movie
    val matchBadgeColor = when {
        recommendation.matchPercentage >= 80 -> SemanticSuccess
        recommendation.matchPercentage >= 60 -> colorScheme.primary
        else -> colorScheme.secondary
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (rank == 1) matchBadgeColor.copy(alpha = 0.65f) else colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = movie.fullPosterUrl.ifEmpty { null },
                    contentDescription = movie.title,
                    modifier = Modifier
                        .width(96.dp)
                        .height(144.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = matchBadgeColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, matchBadgeColor)
                        ) {
                            Text(
                                text = "#$rank · ${recommendation.matchPercentage}% Match",
                                color = matchBadgeColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "⭐ ${String.format("%.1f", movie.voteAverage)}",
                            color = colorScheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = movie.title,
                        color = colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (recommendation.matchedGenres.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            recommendation.matchedGenres.take(3).forEach { genreName ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = genreName,
                                        color = colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (movie.overview.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = movie.overview,
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explicación transparente del algoritmo de consenso
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ) {
                Text(
                    text = "💡 ${recommendation.reasonSummary}",
                    color = colorScheme.onSurface,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConsensusContentPreview() {
    QuevemosTheme {
        ConsensusContent(
            uiState = ConsensusUiState(
                allProfiles = listOf(
                    UserProfile(
                        id = 1,
                        name = "Max",
                        avatarEmoji = "🍿",
                        isMainUser = true,
                        favoriteGenreIds = listOf(28, 878)
                    ),
                    UserProfile(
                        id = 2,
                        name = "Ana",
                        avatarEmoji = "😎",
                        isMainUser = false,
                        favoriteGenreIds = listOf(35, 12, 878)
                    )
                ),
                likesCountByProfile = mapOf(1 to 5, 2 to 3),
                watchedCountByProfile = mapOf(1 to 4, 2 to 2),
                selectedProfileIds = setOf(1, 2),
                requiredGenreIds = setOf(35),
                excludedGenreIds = setOf(27),
                hasCalculated = true,
                recommendations = listOf(
                    RecommendedMovie(
                        movie = Movie(
                            id = 101,
                            title = "Guardianes de la Galaxia Vol. 3",
                            overview = "Peter Quill reúne a su equipo para defender el universo y proteger a uno de los suyos.",
                            fullPosterUrl = "",
                            releaseDate = "2023-05-03",
                            voteAverage = 8.1,
                            genreIds = listOf(878, 12, 35)
                        ),
                        matchPercentage = 95,
                        matchedGenres = listOf("Ciencia Ficción", "Aventura", "Comedia"),
                        reasonSummary = "Coincide con los Me gusta ❤️ de Max y Ana en Ciencia Ficción y Comedia"
                    )
                )
            ),
            onNavigateBack = {},
            onNavigateToProfiles = {},
            onToggleProfile = {},
            onCalculateClick = {}
        )
    }
}
