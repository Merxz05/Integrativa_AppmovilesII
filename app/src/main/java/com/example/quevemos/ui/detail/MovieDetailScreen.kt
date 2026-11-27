package com.example.quevemos.ui.detail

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.quevemos.domain.model.CastMember
import com.example.quevemos.domain.model.MovieDetail
import com.example.quevemos.domain.model.StreamingProvider
import com.example.quevemos.ui.theme.SemanticSuccess

/**
 * Pantalla Stateful de ficha técnica completa de película.
 */
@Composable
fun MovieDetailScreen(
    movieId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = viewModel(
        key = "movie_detail_$movieId",
        factory = MovieDetailViewModel.provideFactory(LocalContext.current, movieId)
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    MovieDetailContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRetry = viewModel::loadMovieDetail,
        onSelectProfile = viewModel::selectActiveProfile,
        onToggleLike = viewModel::toggleLike,
        onToggleDislike = viewModel::toggleDislike,
        onToggleWatched = viewModel::toggleWatched,
        onSaveRating = viewModel::saveRating,
        onDeleteRating = viewModel::deleteActiveRating,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MovieDetailContent(
    uiState: MovieDetailUiState,
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectProfile: (Int) -> Unit,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit = {},
    onToggleWatched: () -> Unit = {},
    onSaveRating: (stars: Int, review: String) -> Unit,
    onDeleteRating: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.detail?.title ?: "Ficha técnica",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                    if (uiState.detail != null) {
                        IconButton(onClick = onToggleLike) {
                            Icon(
                                imageVector = if (uiState.isLikedByActiveProfile) {
                                    Icons.Default.Favorite
                                } else {
                                    Icons.Default.FavoriteBorder
                                },
                                contentDescription = if (uiState.isLikedByActiveProfile) {
                                    "Quitar de Me gusta"
                                } else {
                                    "Agregar a Me gusta"
                                },
                                tint = if (uiState.isLikedByActiveProfile) {
                                    colorScheme.error
                                } else {
                                    colorScheme.onBackground
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        color = colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            Text("Reintentar", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                uiState.detail != null -> {
                    val detail = uiState.detail
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // 1. Cabecera cinematográfica (Backdrop + Póster + Metadatos)
                        item {
                            DetailHeader(detail = detail)
                        }

                        // 1b. Acciones rápidas del perfil activo (Me gusta / No me gusta / Ya vista)
                        if (uiState.activeProfile != null) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DetailPreferenceChip(
                                        text = "❤️ Me gusta",
                                        active = uiState.isLikedByActiveProfile,
                                        activeColor = colorScheme.error,
                                        onClick = onToggleLike,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DetailPreferenceChip(
                                        text = "👎 No me gusta",
                                        active = uiState.isDislikedByActiveProfile,
                                        activeColor = colorScheme.primary,
                                        onClick = onToggleDislike,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DetailPreferenceChip(
                                        text = "👁️ Vista",
                                        active = uiState.isWatchedByActiveProfile,
                                        activeColor = colorScheme.secondary,
                                        onClick = onToggleWatched,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // 2. Géneros
                        if (detail.genres.isNotEmpty()) {
                            item {
                                FlowRow(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    detail.genres.forEach { genre ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = genre.name,
                                                color = colorScheme.onSurface,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Plataformas de streaming ("¿Dónde verla?")
                        item {
                            WatchProvidersSection(detail = detail)
                        }

                        // 4. Sinopsis
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    text = "Sinopsis",
                                    color = colorScheme.onBackground,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = detail.overview.ifBlank { "Sin sinopsis disponible en español." },
                                    color = colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            }
                        }

                        // 5. Reparto principal
                        if (detail.cast.isNotEmpty()) {
                            item {
                                CastSection(cast = detail.cast)
                            }
                        }

                        // 6. Calificación y reseña breve por perfil (Room)
                        if (uiState.profiles.isNotEmpty()) {
                            item {
                                ProfileRatingSection(
                                    uiState = uiState,
                                    onSelectProfile = onSelectProfile,
                                    onSaveRating = onSaveRating,
                                    onDeleteRating = onDeleteRating
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailPreferenceChip(
    text: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (active) activeColor.copy(alpha = 0.22f) else colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (active) activeColor else colorScheme.surfaceVariant)
    ) {
        Text(
            text = text,
            color = if (active) activeColor else colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DetailHeader(detail: MovieDetail) {
    val colorScheme = MaterialTheme.colorScheme
    val year = detail.releaseDate.take(4).ifBlank { "—" }
    val runtimeText = detail.runtimeMinutes?.let { "${it} min" } ?: "Duración N/D"

    Box(modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = detail.fullBackdropUrl.ifEmpty { detail.fullPosterUrl.ifEmpty { null } },
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colorScheme.background.copy(alpha = 0.85f),
                            colorScheme.background
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 110.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            AsyncImage(
                model = detail.fullPosterUrl.ifEmpty { null },
                contentDescription = detail.title,
                modifier = Modifier
                    .width(108.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = detail.title,
                    color = colorScheme.onBackground,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$year • $runtimeText",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "⭐ ${String.format("%.1f", detail.voteAverage)} / 10 en TMDB",
                    color = colorScheme.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WatchProvidersSection(detail: MovieDetail) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Dónde verla?",
                    color = colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colorScheme.secondary.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "Región ${detail.providerRegion}",
                        color = colorScheme.secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (detail.streamingProviders.isNotEmpty()) {
                Text(
                    text = "Incluida con suscripción",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                ProvidersRow(providers = detail.streamingProviders)
            }

            if (detail.rentOrBuyProviders.isNotEmpty()) {
                if (detail.streamingProviders.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Text(
                    text = "Arriendo o compra digital",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                ProvidersRow(providers = detail.rentOrBuyProviders)
            }

            if (detail.streamingProviders.isEmpty() && detail.rentOrBuyProviders.isEmpty()) {
                Text(
                    text = "Sin plataformas de streaming registradas para tu región actualmente (datos cortesía de JustWatch / TMDB).",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun ProvidersRow(providers: List<StreamingProvider>) {
    val colorScheme = MaterialTheme.colorScheme
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(items = providers, key = { it.id }) { provider ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp)
            ) {
                AsyncImage(
                    model = provider.fullLogoUrl.ifEmpty { null },
                    contentDescription = provider.name,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = provider.name,
                    color = colorScheme.onSurface,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CastSection(cast: List<CastMember>) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Reparto principal",
            color = colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(items = cast, key = { it.id }) { member ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(84.dp)
                ) {
                    AsyncImage(
                        model = member.fullProfileUrl.ifEmpty { null },
                        contentDescription = member.name,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = member.name,
                        color = colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (member.character.isNotBlank()) {
                        Text(
                            text = member.character,
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileRatingSection(
    uiState: MovieDetailUiState,
    onSelectProfile: (Int) -> Unit,
    onSaveRating: (stars: Int, review: String) -> Unit,
    onDeleteRating: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val activeProfile = uiState.activeProfile
    val existingRating = uiState.activeProfileRating

    var stars by remember(activeProfile?.id, existingRating?.rating) {
        mutableIntStateOf(existingRating?.rating ?: 0)
    }
    var reviewText by remember(activeProfile?.id, existingRating?.review) {
        mutableStateOf(existingRating?.review.orEmpty())
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Calificación y reseña local",
                color = colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            if (uiState.isGuestSessionLocked && activeProfile != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "🔒 Sesión de invitado (${activeProfile.name}): solo puedes editar o borrar tu propia reseña.",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = uiState.profiles, key = { it.id }) { profile ->
                    val isActive = profile.id == activeProfile?.id
                    val isChipEnabled = !uiState.isGuestSessionLocked || isActive
                    FilterChip(
                        selected = isActive,
                        enabled = isChipEnabled,
                        onClick = { onSelectProfile(profile.id) },
                        label = {
                            Text(
                                text = if (isChipEnabled) {
                                    "${profile.avatarEmoji} ${profile.name}"
                                } else {
                                    "🔒 ${profile.name}"
                                },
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
                            enabled = isChipEnabled,
                            selected = isActive,
                            borderColor = colorScheme.surfaceVariant,
                            selectedBorderColor = colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 1..5) {
                    IconButton(
                        onClick = { stars = i },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Calificar con $i estrellas",
                            tint = if (i <= stars) colorScheme.primary else colorScheme.surfaceVariant,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = reviewText,
                onValueChange = { reviewText = it },
                label = { Text("Reseña breve (opcional)") },
                placeholder = { Text("Ej. Excelente fotografía, ideal para ver en grupo") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.surfaceVariant,
                    focusedLabelColor = colorScheme.primary,
                    unfocusedLabelColor = colorScheme.onSurfaceVariant,
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface,
                    cursorColor = colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (existingRating != null && uiState.canEditOrDeleteRating(existingRating)) {
                    TextButton(onClick = onDeleteRating) {
                        Text("Borrar mi reseña", color = colorScheme.error)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Button(
                    onClick = { onSaveRating(stars, reviewText) },
                    enabled = stars in 1..5,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                ) {
                    Text("Guardar reseña", fontWeight = FontWeight.Bold)
                }
            }

            if (uiState.reviewSavedMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.reviewSavedMessage,
                    color = SemanticSuccess,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (uiState.ratings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Reseñas del grupo (${uiState.ratings.size})",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                val profilesById = uiState.profiles.associateBy { it.id }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.ratings.forEach { item ->
                        val author = profilesById[item.profileId]
                        val isOwnReview = uiState.canEditOrDeleteRating(item)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${author?.avatarEmoji ?: "🎬"} ${author?.name ?: "Perfil"}",
                                        color = colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (!isOwnReview) {
                                            Text(
                                                text = "🔒",
                                                fontSize = 11.sp
                                            )
                                        }
                                        Text(
                                            text = "★".repeat(item.rating),
                                            color = colorScheme.primary,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                                if (item.review.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.review,
                                        color = colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp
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
