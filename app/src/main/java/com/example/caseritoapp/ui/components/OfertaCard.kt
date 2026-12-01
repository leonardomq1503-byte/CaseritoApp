package com.example.caseritoapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun OfertaCard(
    nombre: String,
    tienda: String,
    precioOriginal: Double,
    precioOferta: Double,
    porcentajeDescuento: Int,
    esFavorito: Boolean,
    onFavoritoClick: () -> Unit,
    onReservarClick: () -> Unit = {},
    reservando: Boolean = false,
    mostrarReservar: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stockRestante: Int? = null,
    imagenPlaceholderColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val scaleFavorito by animateFloatAsState(
        targetValue = if (esFavorito) 1.15f else 1.0f,
        animationSpec = tween(durationMillis = 180),
        label = "fav_scale"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .width(170.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            // Contenedor visual de imagen con badge de descuento y botón de favorito
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(imagenPlaceholderColor),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder de producto hasta integrar Coil/Glide
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(44.dp)
                )

                // Etiqueta de descuento destacada
                if (porcentajeDescuento > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "-$porcentajeDescuento%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                // Botón de favorito con micro-animación de escala
                IconButton(
                    onClick = onFavoritoClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(
                        imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (esFavorito) "Quitar de favoritos" else "Guardar en favoritos",
                        tint = if (esFavorito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .scale(scaleFavorito)
                    )
                }
            }

            // Cuerpo informativo de la oferta
            Column(modifier = Modifier.padding(12.dp)) {
                // Tienda emisora
                Text(
                    text = tienda,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Nombre del producto
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Fila de precios: oferta vs original tachado
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "S/ %.2f".format(precioOferta),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (precioOriginal > precioOferta) {
                        Text(
                            text = "S/ %.2f".format(precioOriginal),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Indicador de disponibilidad o stock si aplica
                if (stockRestante != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (stockRestante <= 3) "¡Solo quedan $stockRestante!" else "En stock",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = if (stockRestante <= 3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                    )
                }

                if (mostrarReservar) {
                    Text(androidx.compose.ui.res.stringResource(com.example.caseritoapp.R.string.plazo_retiro), style = MaterialTheme.typography.labelSmall)
                    TextButton(
                        onClick = onReservarClick,
                        enabled = !reservando && (stockRestante == null || stockRestante > 0),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (reservando) "Reservando…" else "Reservar")
                    }
                }
            }
        }
    }
}
