package com.example.quevemos.ui.home
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.ui.theme.QuevemosTheme

/**
 * Composable Stateful de la pantalla principal.
 * Conecta con [HomeViewModel], recolecta el estado reactivo mediante UDF
 * y delega el renderizado al Composable Stateless [HomeContent].
 */
@Composable
fun HomeScreen(
    onNavigateToProfiles: () -> Unit = {},
    onNavigateToConsensus: () -> Unit = {},
    onMovieClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    HomeContent(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onClearSearch = viewModel::clearSearch,
        onRetry = viewModel::retryCurrentQuery,
        onNavigateToProfiles = onNavigateToProfiles,
        onNavigateToConsensus = onNavigateToConsensus,
        onSelectProfile = viewModel::selectActiveProfile,
        onToggleLike = viewModel::toggleMovieLike,
        onMovieClick = onMovieClick,
        modifier = modifier
    )
}

/**
 * Composable Stateless de la pantalla principal.
 * Diseñado bajo el sistema de diseño oficial de QueVemos (60-30-10) usando MaterialTheme semántico.
 */
@Composable
fun HomeContent(
    uiState: HomeUiState,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onRetry: () -> Unit,
    onNavigateToProfiles: () -> Unit = {},
    onNavigateToConsensus: () -> Unit = {},
    onSelectProfile: (Int) -> Unit = {},
    onToggleLike: (Movie) -> Unit = {},
    onMovieClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QueVemos 🎬",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            FilledTonalButton(
                onClick = onNavigateToProfiles,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorScheme.surfaceVariant,
                    contentColor = colorScheme.secondary
                ),
                border = BorderStroke(1.dp, colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Ir a perfiles",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Perfiles",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "¿Qué vamos a ver hoy?",
            fontSize = 16.sp,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Buscador conectado a TMDB (/search/movie)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Buscar películas en TMDB...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar película",
                    tint = colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = onClearSearch) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar búsqueda",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surface,
                unfocusedContainerColor = colorScheme.surface,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.surfaceVariant,
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface,
                cursorColor = colorScheme.primary
            )
        )

        if (uiState is HomeUiState.Success && uiState.profiles.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                items(items = uiState.profiles, key = { it.id }) { profile ->
                    val isActive = profile.id == uiState.activeProfile?.id
                    FilterChip(
                        selected = isActive,
                        onClick = { onSelectProfile(profile.id) },
                        label = {
                            Text(
                                text = "${profile.avatarEmoji} ${profile.name}",
                                fontSize = 12.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colorScheme.surfaceVariant,
                            labelColor = colorScheme.onSurfaceVariant,
                            selectedContainerColor = colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isActive,
                            borderColor = colorScheme.surfaceVariant,
                            selectedBorderColor = colorScheme.primary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (searchQuery.isNotBlank()) {
                "Resultados para \"${searchQuery.trim()}\""
            } else {
                "Películas populares"
            },
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }

                is HomeUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.message,
                            color = colorScheme.error,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            Text(
                                text = "Reintentar",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                is HomeUiState.Success -> {

                    if (state.movies.isEmpty() && searchQuery.isNotBlank()) {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No encontramos películas que coincidan con \"$searchQuery\".",
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                    } else {

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {

                            // Películas populares o resultados de búsqueda
                            item {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 20.dp)
                                ) {
                                    items(
                                        items = state.movies,
                                        key = { it.id }
                                    ) { pelicula ->

                                        MovieItem(
                                            pelicula = pelicula,
                                            isLiked = pelicula.id in state.likedMovieIds,
                                            onToggleLike = {
                                                onToggleLike(pelicula)
                                            },
                                            onClick = {
                                                onMovieClick(pelicula.id)
                                            }
                                        )
                                    }
                                }
                            }

                            // Categorías por género
                            if (searchQuery.isBlank()) {

                                state.moviesByGenre.forEach { (genre, movies) ->

                                    if (movies.isNotEmpty()) {

                                        item(key = genre) {

                                            Column {

                                                Text(
                                                    text = genre,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colorScheme.onBackground,
                                                    modifier = Modifier.padding(
                                                        horizontal = 20.dp
                                                    )
                                                )

                                                Spacer(
                                                    modifier = Modifier.height(12.dp)
                                                )

                                                LazyRow(
                                                    horizontalArrangement =
                                                        Arrangement.spacedBy(12.dp),
                                                    contentPadding =
                                                        PaddingValues(horizontal = 20.dp)
                                                ) {

                                                    items(
                                                        items = movies,
                                                        key = { it.id }
                                                    ) { pelicula ->

                                                        MovieItem(
                                                            pelicula = pelicula,
                                                            isLiked = pelicula.id
                                                                    in state.likedMovieIds,
                                                            onToggleLike = {
                                                                onToggleLike(pelicula)
                                                            },
                                                            onClick = {
                                                                onMovieClick(pelicula.id)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // CTA Principal (10% Acento de marca): Ámbar con texto oscuro de alto contraste
        Button(
            onClick = onNavigateToConsensus,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            )
        ) {
            Text(
                text = "¿Qué vemos en grupo?",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

/**
 * Tarjeta visual para un elemento de película con botón de "Me gusta" ❤️ y navegación al detalle.
 */
@Composable
private fun MovieItem(
    pelicula: Movie,
    isLiked: Boolean,
    onToggleLike: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .width(142.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(205.dp)
        ) {
            AsyncImage(
                model = pelicula.fullPosterUrl.ifEmpty { null },
                contentDescription = "Ver detalle de ${pelicula.title}",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(38.dp),
                shape = CircleShape,
                color = colorScheme.background.copy(alpha = 0.80f)
            ) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isLiked) {
                            "Quitar Me gusta de ${pelicula.title}"
                        } else {
                            "Marcar Me gusta en ${pelicula.title}"
                        },
                        tint = if (isLiked) colorScheme.error else colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = pelicula.title,
            color = colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 2
        )

        Text(
            text = "⭐ ${String.format("%.1f", pelicula.voteAverage)}",
            color = colorScheme.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// PREVIEWS DE JETPACK COMPOSE
// ==========================================

@Preview(showBackground = true)
@Composable
private fun HomeContentLoadingPreview() {
    QuevemosTheme {
        HomeContent(
            uiState = HomeUiState.Loading,
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentSuccessPreview() {
    QuevemosTheme {
        HomeContent(
            uiState = HomeUiState.Success(
                movies = listOf(
                    Movie(
                        id = 1,
                        title = "Sonic 3: La película",
                        overview = "Sonic y sus amigos en una nueva aventura.",
                        fullPosterUrl = "",
                        releaseDate = "2024-12-20",
                        voteAverage = 7.8
                    ),
                    Movie(
                        id = 2,
                        title = "Gladiador II",
                        overview = "Años después de presenciar la muerte del héroe Máximo...",
                        fullPosterUrl = "",
                        releaseDate = "2024-11-15",
                        voteAverage = 6.9
                    )
                ),
                profiles = listOf(
                    UserProfile(
                        id = 1,
                        name = "Tú (Principal)",
                        avatarEmoji = "🍿",
                        isMainUser = true,
                        favoriteGenreIds = listOf(28, 878)
                    ),
                    UserProfile(
                        id = 2,
                        name = "Invitado",
                        avatarEmoji = "😎",
                        isMainUser = false,
                        favoriteGenreIds = listOf(35, 12)
                    )
                ),
                activeProfile = UserProfile(
                    id = 1,
                    name = "Tú (Principal)",
                    avatarEmoji = "🍿",
                    isMainUser = true,
                    favoriteGenreIds = listOf(28, 878)
                ),
                likedMovieIds = setOf(1)
            ),
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentErrorPreview() {
    QuevemosTheme {
        HomeContent(
            uiState = HomeUiState.Error(
                message = "Sin conexión a internet. Por favor, verifica tu red."
            ),
            onRetry = {}
        )
    }
}
