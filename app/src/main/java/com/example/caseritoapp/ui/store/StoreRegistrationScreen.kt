package com.example.caseritoapp.ui.store

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Surface
import com.example.caseritoapp.ui.viewmodel.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.example.caseritoapp.ui.theme.coloresCampo
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.caseritoapp.CaseritoApplication
import com.example.caseritoapp.data.repository.RegistroTienda
import com.example.caseritoapp.ui.viewmodel.CaseritoViewModelFactory
import com.example.caseritoapp.ui.viewmodel.StoreRegistrationViewModel

@Composable
fun StoreRegistrationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StoreRegistrationViewModel = viewModel(
        factory = CaseritoViewModelFactory(LocalContext.current.applicationContext as CaseritoApplication)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var nombre by rememberSaveable { mutableStateOf("") }
    var sucursal by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var ciudad by rememberSaveable { mutableStateOf("Arequipa") }
    var razonSocial by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var horarios by rememberSaveable { mutableStateOf("") }
    var ubicacion by rememberSaveable { mutableStateOf<LatLng?>(null) }
    var mostrarMapa by rememberSaveable { mutableStateOf(false) }
    var validacion by rememberSaveable { mutableStateOf<String?>(null) }

    if (mostrarMapa) {
        SelectorUbicacion(
            inicial = ubicacion,
            cerrar = { mostrarMapa = false },
            confirmar = { punto ->
                ubicacion = punto
                mostrarMapa = false
            }
        )
    }
    if (state.registered) {
        Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Solicitud enviada", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("Registramos tu comercio con estado pendiente de revisión. Te avisaremos cuando sea verificado.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) { Text("Volver al panel de mi tienda") }
        }
        return
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
            }
            Text("Registrar mi tienda", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, start = 8.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text("Cuéntanos sobre tu negocio y su primera sucursal. La solicitud quedará pendiente de verificación.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        Campo("Nombre comercial *", nombre, { nombre = it })
        Campo("Nombre de la sucursal *", sucursal, { sucursal = it })
        Campo("Dirección *", direccion, { direccion = it })
        Campo("Ciudad *", ciudad, { ciudad = it })
        Campo("Teléfono de la sucursal", telefono, { telefono = it }, KeyboardType.Phone)
        Campo("Categoría (ej. Bodega, Moda)", categoria, { categoria = it })
        Campo("Razón social (opcional)", razonSocial, { razonSocial = it })
        Campo("Horario de atención (opcional)", horarios, { horarios = it })
        Text("Ubicación en el mapa (opcional)", style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
        TextButton(onClick = { mostrarMapa = true }, enabled = !state.isLoading) {
            Text(if (ubicacion == null) "Elegir ubicación en el mapa" else "Cambiar ubicación seleccionada")
        }
        if (ubicacion != null) {
            TextButton(onClick = { ubicacion = null }, enabled = !state.isLoading) { Text("Quitar ubicación") }
        }
        (validacion ?: state.error)?.let { mensaje ->
            Text(mensaje, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                validacion = when {
                    nombre.isBlank() || sucursal.isBlank() || direccion.isBlank() || ciudad.isBlank() -> "Completa los campos marcados con *"
                    else -> null
                }
                if (validacion == null) viewModel.registrar(
                    RegistroTienda(
                        nombreComercial = nombre.trim(), nombreSucursal = sucursal.trim(),
                        direccion = direccion.trim(), ciudad = ciudad.trim(),
                        razonSocial = razonSocial.trim().ifBlank { null },
                        categoriaPrincipal = categoria.trim().ifBlank { null },
                        telefono = telefono.trim().ifBlank { null }, horarios = horarios.trim().ifBlank { null },
                        latitud = ubicacion?.latitude, longitud = ubicacion?.longitude
                    )
                )
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (state.isLoading) CircularProgressIndicator()
            else Text("Enviar solicitud", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    teclado: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor, onValueChange = alCambiar, label = { Text(etiqueta) },
        shape = MaterialTheme.shapes.small, colors = coloresCampo(),
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        singleLine = true, modifier = modifier.fillMaxWidth().padding(vertical = 5.dp)
    )
}

@Composable
internal fun SelectorUbicacion(inicial: LatLng?, cerrar: () -> Unit, confirmar: (LatLng) -> Unit) {
    val camara = rememberCameraPositionState {
        val arequipa = LatLng(MapViewModel.AREQUIPA_LATITUDE, MapViewModel.AREQUIPA_LONGITUDE)
        position = CameraPosition.fromLatLngZoom(inicial ?: arequipa, if (inicial == null) 14f else 17f)
    }
    Dialog(onDismissRequest = cerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column {
                Text("Ubicación de la sucursal", style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 20.dp, top = 16.dp))
                Text("Mueve el mapa hasta que la punta del marcador señale la entrada de tu negocio.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    GoogleMap(modifier = Modifier.fillMaxSize(), cameraPositionState = camara)
                    Icon(Icons.Filled.LocationOn, contentDescription = "Ubicación seleccionada",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center).offset(y = (-20).dp).size(40.dp))
                }
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = cerrar) { Text("Cancelar") }
                    Button(onClick = { confirmar(camara.position.target) }, enabled = !camara.isMoving) {
                        Text("Usar esta ubicación")
                    }
                }
            }
        }
    }
}