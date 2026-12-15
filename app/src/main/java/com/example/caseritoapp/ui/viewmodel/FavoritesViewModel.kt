package com.example.caseritoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caseritoapp.data.local.dao.OfertaConDetalle
import com.example.caseritoapp.data.local.entity.CategoriaEntity
import com.example.caseritoapp.data.local.entity.TiendaEntity
import com.example.caseritoapp.data.repository.AuthRepository
import com.example.caseritoapp.data.repository.FavoritoRepository
import com.example.caseritoapp.data.repository.OfertaRepository
import com.example.caseritoapp.data.repository.TiendaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val authenticated: Boolean = false,
    val categoriaSeleccionada: String = "Todas",
    val categorias: List<CategoriaEntity> = emptyList(),
    val products: List<OfertaConDetalle> = emptyList(),
    val stores: List<TiendaEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModel(
    private val ofertaRepository: OfertaRepository,
    private val tiendaRepository: TiendaRepository,
    private val favoritoRepository: FavoritoRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _categoriaSeleccionada = MutableStateFlow("Todas")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    private val productIds = combine(
        authRepository.localUserId,
        _categoriaSeleccionada
    ) { id, categoria -> id to categoria }.flatMapLatest { (id, categoria) ->
        when {
            id == null -> flowOf(emptyList())
            categoria == "Todas" -> favoritoRepository.getIdsFavoritos(id, "producto")
            else -> favoritoRepository.getIdsFavoritosProductosPorCategoria(id, categoria)
        }
    }.map { it.toSet() }

    private val filteredStores = combine(
        authRepository.localUserId,
        _categoriaSeleccionada,
        tiendaRepository.todasLasTiendas
    ) { id, categoria, allStores -> Triple(id, categoria, allStores) }
        .flatMapLatest { (id, categoria, allStores) ->
            when {
                id == null -> flowOf(emptyList())
                categoria == "Todas" -> favoritoRepository.getIdsFavoritos(id, "tienda").map { ids ->
                    val set = ids.toSet()
                    allStores.filter { it.id in set }
                }
                else -> favoritoRepository.getTiendasFavoritasPorCategoria(id, categoria)
            }
        }

    val uiState: StateFlow<FavoritesUiState> = combine(
        authRepository.localUserId,
        _categoriaSeleccionada,
        ofertaRepository.categorias,
        ofertaRepository.ofertasConDetalle,
        productIds,
        filteredStores
    ) { values ->
        val userId = values[0] as Long?
        val catSel = values[1] as String
        @Suppress("UNCHECKED_CAST")
        val categorias = values[2] as List<CategoriaEntity>
        @Suppress("UNCHECKED_CAST")
        val offers = values[3] as List<OfertaConDetalle>
        @Suppress("UNCHECKED_CAST")
        val savedProductIds = values[4] as Set<Long>
        @Suppress("UNCHECKED_CAST")
        val stores = values[5] as List<TiendaEntity>

        FavoritesUiState(
            authenticated = userId != null,
            categoriaSeleccionada = catSel,
            categorias = categorias,
            products = offers.filter { it.oferta.id in savedProductIds },
            stores = stores
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FavoritesUiState())

    fun onCategoriaChange(categoria: String) {
        _categoriaSeleccionada.value = categoria
    }

    fun quitarProducto(id: Long) = quitar("producto", id)
    fun quitarTienda(id: Long) = quitar("tienda", id)

    private fun quitar(tipo: String, id: Long) {
        viewModelScope.launch {
            val identity = authRepository.getOrSyncCurrentIdentity() ?: return@launch
            favoritoRepository.toggleFavorito(identity.localUserId, identity.authUserId, tipo, id)
        }
    }
}