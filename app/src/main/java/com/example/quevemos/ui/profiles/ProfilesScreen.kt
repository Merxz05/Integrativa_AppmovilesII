package com.example.quevemos.ui.profiles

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quevemos.domain.model.ProfileAccentColors
import com.example.quevemos.domain.model.TmdbGenres
import com.example.quevemos.domain.model.UserProfile
import com.example.quevemos.ui.components.ProfileAvatar
import com.example.quevemos.ui.components.parseAccentColor
import com.example.quevemos.ui.theme.QuevemosTheme

private val AVAILABLE_AVATARS = listOf("🍿", "🎬", "😎", "🦊", "👽", "🤖", "🎭", "🚀", "🐱", "🎮")

/**
 * Pantalla Stateful de gestión de perfiles locales (usuario principal e invitados).
 */
@Composable
fun ProfilesScreen(
    onNavigateBack: () -> Unit,
    onCustomizeProfile: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfilesViewModel = viewModel(
        factory = ProfilesViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfilesContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onAddProfileClick = viewModel::openCreateDialog,
        onCustomizeProfile = onCustomizeProfile,
        onDeleteProfileRequest = viewModel::requestDeleteProfile,
        onDismissCreateDialog = viewModel::dismissCreateDialog,
        onCreateProfile = { name, emoji, colorHex, genres ->
            viewModel.createProfile(
                name = name,
                avatarEmoji = emoji,
                accentColorHex = colorHex,
                favoriteGenreIds = genres,
                onCreated = { newId -> onCustomizeProfile(newId) }
            )
        },
        onCancelDelete = viewModel::cancelDeleteProfile,
        onConfirmDelete = viewModel::confirmDeleteProfile,
        modifier = modifier
    )
}

/**
 * Pantalla Stateless de perfiles locales en Material Design 3.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesContent(
    uiState: ProfilesUiState,
    onNavigateBack: () -> Unit,
    onAddProfileClick: () -> Unit,
    onCustomizeProfile: (Int) -> Unit,
    onDeleteProfileRequest: (UserProfile) -> Unit,
    onDismissCreateDialog: () -> Unit,
    onCreateProfile: (name: String, avatarEmoji: String, accentColorHex: String, favoriteGenreIds: List<Int>) -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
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
                        text = "Perfiles Locales",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.background,
                    titleContentColor = colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProfileClick,
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar perfil invitado"
                )
            }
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
                    Text(
                        text = uiState.errorMessage,
                        color = colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                uiState.profiles.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No hay perfiles creados aún",
                            color = colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Toca el botón + para añadir tu perfil principal o invitados.",
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Toca cualquier perfil (principal o invitado) para cambiar su foto, color, géneros, películas que le gustan ❤️, no le gustan 👎 y vistas 👁️.",
                                color = colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        items(items = uiState.profiles, key = { it.id }) { profile ->
                            ProfileCard(
                                profile = profile,
                                stats = uiState.statsByProfileId[profile.id] ?: ProfileStats(),
                                onCustomize = { onCustomizeProfile(profile.id) },
                                onDelete = { onDeleteProfileRequest(profile) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isCreateDialogOpen) {
        CreateGuestDialog(
            onDismiss = onDismissCreateDialog,
            onCreate = onCreateProfile
        )
    }

    uiState.profilePendingDelete?.let { profileToDelete ->
        AlertDialog(
            onDismissRequest = onCancelDelete,
            containerColor = colorScheme.surface,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = "Eliminar perfil",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("¿Deseas eliminar el perfil de \"${profileToDelete.name}\" y todas sus preferencias guardadas?")
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    )
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDelete) {
                    Text("Cancelar", color = colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileCard(
    profile: UserProfile,
    stats: ProfileStats,
    onCustomize: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val accentColor = remember(profile.accentColorHex) {
        parseAccentColor(profile.accentColorHex, colorScheme.primary)
    }

    Card(
        onClick = onCustomize,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (profile.isMainUser) accentColor.copy(alpha = 0.7f) else colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatar(
                    avatarEmoji = profile.avatarEmoji,
                    avatarImagePath = profile.avatarImagePath,
                    accentColorHex = profile.accentColorHex,
                    size = 56.dp,
                    borderWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        color = colorScheme.onSurface,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (profile.isMainUser) "Principal" else "Invitado",
                                color = accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = "${stats.likedCount} ❤️  ${stats.dislikedCount} 👎  ${stats.watchedCount} 👁️",
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }

                if (!profile.isMainUser) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar perfil ${profile.name}",
                            tint = colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (profile.favoriteGenreIds.isEmpty()) {
                Text(
                    text = "Sin géneros favoritos seleccionados",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    profile.favoriteGenreIds.forEach { genreId ->
                        val genreName = TmdbGenres.getName(genreId)
                        if (genreName != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = genreName,
                                    color = colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onCustomize,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = colorScheme.surfaceVariant,
                    contentColor = accentColor
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Personalizar foto, géneros y películas",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateGuestDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, avatarEmoji: String, accentColorHex: String, favoriteGenreIds: List<Int>) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var name by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf(AVAILABLE_AVATARS[2]) }
    var selectedColorHex by remember { mutableStateOf(ProfileAccentColors.options[1].first) }
    val selectedGenres = remember { mutableStateListOf<Int>() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "Nuevo perfil invitado",
                    color = colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del invitado") },
                    placeholder = { Text("Ej. Sofía, Lucas...") },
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

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Color de perfil",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileAccentColors.options.forEach { (hex, _) ->
                        val color = parseAccentColor(hex, colorScheme.primary)
                        val isSelected = hex == selectedColorHex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) colorScheme.onBackground else colorScheme.surfaceVariant,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Elige un avatar (luego podrás subir foto de galería)",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AVAILABLE_AVATARS) { emoji ->
                        val isSelected = emoji == selectedAvatar
                        Box(
                            modifier = Modifier
                                .size(46.dp)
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
                                .clickable { selectedAvatar = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Géneros favoritos (${selectedGenres.size})",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TmdbGenres.all.forEach { genre ->
                        val isSelected = genre.id in selectedGenres
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedGenres.remove(genre.id) else selectedGenres.add(genre.id)
                            },
                            label = { Text(genre.name, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colorScheme.surfaceVariant,
                                labelColor = colorScheme.onSurfaceVariant,
                                selectedContainerColor = colorScheme.primary.copy(alpha = 0.22f),
                                selectedLabelColor = colorScheme.primary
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

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", color = colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onCreate(name, selectedAvatar, selectedColorHex, selectedGenres.toList())
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        )
                    ) {
                        Text("Crear y personalizar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilesContentPreview() {
    QuevemosTheme {
        ProfilesContent(
            uiState = ProfilesUiState(
                isLoading = false,
                profiles = listOf(
                    UserProfile(1, "Tú (Principal)", "🍿", null, "#F59E0B", true, listOf(28, 878, 53)),
                    UserProfile(2, "Invitado", "😎", null, "#38BDF8", false, listOf(35, 12, 16))
                ),
                statsByProfileId = mapOf(
                    1 to ProfileStats(likedCount = 4, dislikedCount = 1, watchedCount = 5),
                    2 to ProfileStats(likedCount = 2, dislikedCount = 0, watchedCount = 2)
                )
            ),
            onNavigateBack = {},
            onAddProfileClick = {},
            onCustomizeProfile = {},
            onDeleteProfileRequest = {},
            onDismissCreateDialog = {},
            onCreateProfile = { _, _, _, _ -> },
            onCancelDelete = {},
            onConfirmDelete = {}
        )
    }
}
