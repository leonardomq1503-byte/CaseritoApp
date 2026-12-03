package com.example.caseritoapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale

@Composable
internal fun CorazonFavorito(
    guardado: Boolean,
    guardar: String,
    quitar: String,
    modifier: Modifier = Modifier
) {
    val escala by animateFloatAsState(
        targetValue = if (guardado) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 550f),
        label = "Selección de favorito"
    )
    val color by animateColorAsState(
        if (guardado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "Color de favorito"
    )
    Icon(
        imageVector = if (guardado) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
        contentDescription = if (guardado) quitar else guardar,
        tint = color,
        modifier = modifier.scale(escala)
    )
}
