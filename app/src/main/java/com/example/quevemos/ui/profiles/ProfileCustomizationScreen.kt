package com.example.quevemos.ui.profiles

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.quevemos.domain.model.Movie
import com.example.quevemos.domain.model.MovieInteraction
import com.example.quevemos.domain.model.MovieSentiment
import com.example.quevemos.domain.model.ProfileAccentColors
import com.example.quevemos.domain.model.TmdbGenres
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.ui.components.ProfileAvatar
import com.example.quevemos.ui.components.parseAccentColor
import com.example.quevemos.ui.theme.SemanticSuccess

private val CUSTOMIZATION_AVATARS = listOf("🍿", "🎬", "😎", "🦊", "👽", "🤖", "🎭", "🚀", "🐱", "🎮")

/**
 * Pantalla completa de personalización para el usuario principal y cualquier invitado:
 * - Pestaña 1 ("Identidad"): foto de galería, emoji, color de acento, nombre y géneros favoritos.
 * - Pestaña 2 ("Películas"): marcar ❤️ Me gusta, 👎 No me gusta y 👁️ Ya vistas (excluidas del algoritmo).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileCustomizationScreen(
    profileId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileCustomizationViewModel = viewModel(
        key = "profile_custom_$profileId",
        factory = ProfileCustomizationViewModel.provideFactory(LocalContext.current, profileId)
    )
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val colorScheme = MaterialTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(0) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.updateAvatarPhotoFromGallery(context, uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.profile?.let { "Personalizar: ${it.name}" } ?: "Personalizar perfil",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background)
            )
        }
    ) { innerPadding ->
        val profile = uiState.profile
        if (uiState.isLoadingProfile || profile == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colorScheme.primary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = colorScheme.background,
                contentColor = colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Identidad y Géneros",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    selectedContentColor = colorScheme.primary,
                    unselectedContentColor = colorScheme.onSurfaceVariant
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "Películas (${uiState.interactions.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    selectedContentColor = colorScheme.primary,
                    unselectedContentColor = colorScheme.onSurfaceVariant
                )
            }

            if (selectedTab == 0) {
                IdentityCustomizationTab(
                    profile = profile,
                    savedNotice = uiState.profileSavedNotice,
                    onPickGalleryPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemovePhoto = viewModel::removeAvatarPhoto,
                    onAnyFieldEdited = viewModel::clearSavedNotice,
                    onSaveIdentity = viewModel::updateIdentity
                )
            } else {
                MoviesCustomizationTab(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onSelectFilter = viewModel::selectMovieFilter,
                    onRetryMovies = viewModel::loadCatalogMovies,
                    onToggleLike = viewModel::toggleLike,
                    onToggleDislike = viewModel::toggleDislike,
                    onToggleWatched = viewModel::toggleWatched
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdentityCustomizationTab(
    profile: UserProfile,
    savedNotice: Boolean,
    onPickGalleryPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onAnyFieldEdited: () -> Unit,
    onSaveIdentity: (name: String, avatarEmoji: String, accentColorHex: String, genres: List<Int>) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var name by remember(profile.id, profile.name) { mutableStateOf(profile.name) }
    var selectedEmoji by remember(profile.id, profile.avatarEmoji) { mutableStateOf(profile.avatarEmoji) }
    var selectedColorHex by remember(profile.id, profile.accentColorHex) { mutableStateOf(profile.accentColorHex) }
    val selectedGenres = remember(profile.id, profile.favoriteGenreIds) {
        mutableStateListOf<Int>().apply { addAll(profile.favoriteGenreIds) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar grande + Botones de foto de galería
        ProfileAvatar(
            avatarEmoji = selectedEmoji,
            avatarImagePath = profile.avatarImagePath,
            accentColorHex = selectedColorHex,
            size = 92.dp,
            borderWidth = 3.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onPickGalleryPhoto,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorScheme.surfaceVariant,
                    contentColor = colorScheme.secondary
                )
            ) {
                Text("📷 Elegir foto de galería", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            if (!profile.avatarImagePath.isNullOrBlank()) {
                TextButton(onClick = onRemovePhoto) {
                    Text("Quitar foto", color = colorScheme.error, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Nombre del perfil
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                onAnyFieldEdited()
            },
            label = { Text("Nombre del perfil") },
            singleLine = true,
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

        Spacer(modifier = Modifier.height(20.dp))

        // Selector de Color de perfil
        Text(
            text = "Color de perfil",
            color = colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileAccentColors.options.forEach { (hex, label) ->
                val color = parseAccentColor(hex, colorScheme.primary)
                val isSelected = hex.equals(selectedColorHex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) colorScheme.onBackground else colorScheme.surfaceVariant,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedColorHex = hex
                            onAnyFieldEdited()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Color $label seleccionado",
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Selector de Emoji avatar (alternativa o respaldo si no usa foto)
        Text(
            text = "Avatar emoji",
            color = colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(CUSTOMIZATION_AVATARS) { emoji ->
                val isSelected = emoji == selectedEmoji
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) colorScheme.primary.copy(alpha = 0.22f)
                            else colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) colorScheme.primary else colorScheme.surfaceVariant,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedEmoji = emoji
                            onAnyFieldEdited()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Selector de géneros favoritos
        Text(
            text = "Géneros favoritos (${selectedGenres.size})",
            color = colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TmdbGenres.all.forEach { genre ->
                val isSelected = genre.id in selectedGenres
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedGenres.remove(genre.id) else selectedGenres.add(genre.id)
                        onAnyFieldEdited()
                    },
                    label = { Text(genre.name, fontSize = 13.sp) },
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

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onSaveIdentity(name, selectedEmoji, selectedColorHex, selectedGenres.toList())
            },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Guardar cambios del perfil",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (savedNotice) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "✓ Personalización guardada en el dispositivo",
                color = SemanticSuccess,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MoviesCustomizationTab(
    uiState: ProfileCustomizationUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ProfileMovieFilter) -> Unit,
    onRetryMovies: () -> Unit,
    onToggleLike: (Movie) -> Unit,
    onToggleDislike: (Movie) -> Unit,
    onToggleWatched: (Movie) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionsById = uiState.interactionsByMovieId

    val displayedMovies: List<Movie> = when (uiState.activeFilter) {
        ProfileMovieFilter.DISCOVER -> uiState.catalogMovies
        ProfileMovieFilter.LIKED -> uiState.interactions
            .filter { it.sentiment == MovieSentiment.LIKED }
            .map { it.toMovieStub() }
        ProfileMovieFilter.DISLIKED -> uiState.interactions
            .filter { it.sentiment == MovieSentiment.DISLIKED }
            .map { it.toMovieStub() }
        ProfileMovieFilter.WATCHED -> uiState.interactions
            .filter { it.isWatched }
            .map { it.toMovieStub() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Buscador TMDB para elegir películas rápidamente
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Buscar películas para marcar...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar película",
                    tint = colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { onSearchQueryChange("") }) {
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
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

        // Sub-filtros de categorías
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            item {
                MovieCategoryChip(
                    label = "Explorar",
                    selected = uiState.activeFilter == ProfileMovieFilter.DISCOVER,
                    onClick = { onSelectFilter(ProfileMovieFilter.DISCOVER) }
                )
            }
            item {
                MovieCategoryChip(
                    label = "❤️ Me gusta (${uiState.likedCount})",
                    selected = uiState.activeFilter == ProfileMovieFilter.LIKED,
                    onClick = { onSelectFilter(ProfileMovieFilter.LIKED) }
                )
            }
            item {
                MovieCategoryChip(
                    label = "👎 No me gusta (${uiState.dislikedCount})",
                    selected = uiState.activeFilter == ProfileMovieFilter.DISLIKED,
                    onClick = { onSelectFilter(ProfileMovieFilter.DISLIKED) }
                )
            }
            item {
                MovieCategoryChip(
                    label = "👁️ Vistas (${uiState.watchedCount})",
                    selected = uiState.activeFilter == ProfileMovieFilter.WATCHED,
                    onClick = { onSelectFilter(ProfileMovieFilter.WATCHED) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Nota explicativa de exclusión del algoritmo
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(10.dp),
            color = colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Text(
                text = "💡 Las películas marcadas como 👁️ Vista o 👎 No me gusta se excluyen automáticamente del algoritmo grupal.",
                color = colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                uiState.activeFilter == ProfileMovieFilter.DISCOVER && uiState.isLoadingMovies -> {
                    CircularProgressIndicator(
                        color = colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.activeFilter == ProfileMovieFilter.DISCOVER && uiState.moviesError != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.moviesError,
                            color = colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = onRetryMovies) {
                            Text("Reintentar")
                        }
                    }
                }

                displayedMovies.isEmpty() -> {
                    Text(
                        text = when (uiState.activeFilter) {
                            ProfileMovieFilter.DISCOVER -> "No se encontraron películas para esa búsqueda."
                            ProfileMovieFilter.LIKED -> "Aún no hay películas marcadas con ❤️ Me gusta."
                            ProfileMovieFilter.DISLIKED -> "Aún no hay películas marcadas con 👎 No me gusta."
                            ProfileMovieFilter.WATCHED -> "Aún no hay películas marcadas como 👁️ Vistas."
                        },
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = displayedMovies, key = { it.id }) { movie ->
                            val interaction = interactionsById[movie.id]
                            ProfileMovieActionCard(
                                movie = movie,
                                isLiked = interaction?.sentiment == MovieSentiment.LIKED,
                                isDisliked = interaction?.sentiment == MovieSentiment.DISLIKED,
                                isWatched = interaction?.isWatched == true,
                                onToggleLike = { onToggleLike(movie) },
                                onToggleDislike = { onToggleDislike(movie) },
                                onToggleWatched = { onToggleWatched(movie) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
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
            selected = selected,
            borderColor = colorScheme.surfaceVariant,
            selectedBorderColor = colorScheme.primary
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileMovieActionCard(
    movie: Movie,
    isLiked: Boolean,
    isDisliked: Boolean,
    isWatched: Boolean,
    onToggleLike: () -> Unit,
    onToggleDislike: () -> Unit,
    onToggleWatched: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val genreNames = movie.genreIds.mapNotNull { TmdbGenres.getName(it) }.take(2).joinToString(" • ")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = movie.fullPosterUrl.ifEmpty { null },
                contentDescription = movie.title,
                modifier = Modifier
                    .width(56.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    color = colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (genreNames.isNotBlank()) {
                    Text(
                        text = genreNames,
                        color = colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ActionPill(
                        text = "❤️ Me gusta",
                        active = isLiked,
                        activeColor = colorScheme.error,
                        onClick = onToggleLike
                    )
                    ActionPill(
                        text = "👎 No me gusta",
                        active = isDisliked,
                        activeColor = colorScheme.primary,
                        onClick = onToggleDislike
                    )
                    ActionPill(
                        text = "👁️ Vista",
                        active = isWatched,
                        activeColor = colorScheme.secondary,
                        onClick = onToggleWatched
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionPill(
    text: String,
    active: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) activeColor.copy(alpha = 0.22f) else colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) activeColor else colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = text,
            color = if (active) activeColor else colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

private fun MovieInteraction.toMovieStub(): Movie = Movie(
    id = movieId,
    title = title,
    overview = "",
    fullPosterUrl = posterUrl,
    releaseDate = "",
    voteAverage = 0.0,
    genreIds = genreIds
)
