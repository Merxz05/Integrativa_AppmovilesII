package com.example.quevemos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File

/**
 * Convierte un color hexadecimal `#RRGGBB` en [Color] de Compose con fallback seguro.
 */
fun parseAccentColor(hex: String, fallback: Color): Color {
    return runCatching {
        val clean = hex.removePrefix("#")
        val colorInt = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000 or colorInt)
            8 -> Color(colorInt)
            else -> fallback
        }
    }.getOrDefault(fallback)
}

/**
 * Avatar reutilizable de perfil: muestra la foto personalizada de galería si existe,
 * o el emoji elegido como respaldo, enmarcado con el color de acento del perfil.
 */
@Composable
fun ProfileAvatar(
    avatarEmoji: String,
    avatarImagePath: String?,
    accentColorHex: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    borderWidth: Dp = 2.dp
) {
    val colorScheme = MaterialTheme.colorScheme
    val borderColor = remember(accentColorHex) {
        parseAccentColor(accentColorHex, colorScheme.primary)
    }
    val imageFile = remember(avatarImagePath) {
        avatarImagePath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colorScheme.surfaceVariant)
            .border(width = borderWidth, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (imageFile != null) {
            AsyncImage(
                model = imageFile,
                contentDescription = "Foto de perfil",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = avatarEmoji.ifBlank { "🎬" },
                fontSize = (size.value * 0.45f).sp
            )
        }
    }
}
