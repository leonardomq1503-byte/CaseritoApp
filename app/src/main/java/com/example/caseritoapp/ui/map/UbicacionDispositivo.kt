package com.example.caseritoapp.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull

internal fun Context.tienePermisoUbicacion(permiso: String): Boolean =
    ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED

internal fun Context.puedeMostrarUbicacion(): Boolean =
    tienePermisoUbicacion(Manifest.permission.ACCESS_FINE_LOCATION) ||
        tienePermisoUbicacion(Manifest.permission.ACCESS_COARSE_LOCATION)

@SuppressLint("MissingPermission")
internal suspend fun Context.buscarUbicacionActual(): Location? {
    if (!puedeMostrarUbicacion()) return null
    val servicio = getSystemService(LocationManager::class.java) ?: return null
    val proveedores = servicio.getProviders(true).filter {
        it == LocationManager.NETWORK_PROVIDER || it == "fused" ||
            (it == LocationManager.GPS_PROVIDER && tienePermisoUbicacion(Manifest.permission.ACCESS_FINE_LOCATION))
    }
    if (proveedores.isEmpty()) return null
    return withTimeoutOrNull(15_000) {
        callbackFlow<Location> {
            val senales = proveedores.associateWith { CancellationSignal() }
            var pendientes = proveedores.size
            fun recibir(ubicacion: Location?) {
                if (ubicacion != null) trySend(ubicacion)
                if (--pendientes == 0) close()
            }
            for ((proveedor, cancelar) in senales) {
                try {
                    LocationManagerCompat.getCurrentLocation(servicio, proveedor, cancelar,
                        ContextCompat.getMainExecutor(this@buscarUbicacionActual), ::recibir)
                } catch (_: IllegalArgumentException) {
                    recibir(null)
                } catch (_: SecurityException) {
                    recibir(null)
                }
            }
            awaitClose { senales.values.forEach { it.cancel() } }
        }.firstOrNull()
    }
}
