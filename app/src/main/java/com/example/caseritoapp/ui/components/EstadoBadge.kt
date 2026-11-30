package com.example.caseritoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun EstadoBadge(texto: String, fondo: Color, textoColor: Color) {
    Text(
        text = texto,
        color = textoColor,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(vertical = 4.dp)
            .background(fondo, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
