package com.example.caseritoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caseritoapp.data.repository.RegistroTienda
import com.example.caseritoapp.data.repository.TiendaRepository
import com.example.caseritoapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StoreRegistrationUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val registered: Boolean = false
)

class StoreRegistrationViewModel(
    private val tiendaRepository: TiendaRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(StoreRegistrationUiState())
    val uiState = _uiState.asStateFlow()

    fun registrar(datos: RegistroTienda) {
        if (_uiState.value.isLoading || _uiState.value.registered) return
        if (authRepository.getCurrentUserInfo() == null) {
            _uiState.value = StoreRegistrationUiState(error = "Inicia sesión para registrar tu tienda.")
            return
        }
        viewModelScope.launch {
            _uiState.value = StoreRegistrationUiState(isLoading = true)
            runCatching { tiendaRepository.registrarTienda(datos) }
                .onSuccess {
                    runCatching { authRepository.actualizarRolComercianteLocal() }
                    _uiState.value = StoreRegistrationUiState(registered = true)
                }
                .onFailure { error ->
                    if (error is kotlinx.coroutines.CancellationException) throw error
                    val detalle = error.message.orEmpty()
                    _uiState.value = StoreRegistrationUiState(
                        error = when {
                            detalle.contains("schema cache", ignoreCase = true) ||
                                detalle.contains("PGRST202", ignoreCase = true) ->
                                "El registro de tiendas aún no está disponible. Intenta más tarde."
                            detalle.contains("perfil asociado", ignoreCase = true) ->
                                "No encontramos el perfil de tu cuenta. Contacta con soporte."
                            else -> "No pudimos confirmar el envío. Revisa tus tiendas antes de volver a enviar la solicitud."
                        }
                    )
                }
        }
    }
}
