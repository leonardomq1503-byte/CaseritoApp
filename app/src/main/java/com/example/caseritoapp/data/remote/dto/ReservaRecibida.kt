package com.example.caseritoapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReservaRecibida(
    val id: Long,
    val cliente: String,
    val producto: String,
    val tienda: String,
    val sucursal: String,
    val cantidad: Int,
    val estado: String,
    val plazo: String? = null,
    val vencida: Boolean
)
