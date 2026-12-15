package com.example.caseritoapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.caseritoapp.data.local.entity.FavoritoEntity
import com.example.caseritoapp.data.local.entity.TiendaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {

    @Query("SELECT * FROM favoritos WHERE id_usuario = :idUsuario ORDER BY fecha_creacion DESC")
    fun getFavoritosPorUsuario(idUsuario: Long): Flow<List<FavoritoEntity>>

    @Query("SELECT * FROM favoritos WHERE id_usuario = :idUsuario AND tipo IN ('producto', 'tienda')")
    suspend fun getFavoritosSincronizables(idUsuario: Long): List<FavoritoEntity>

    @Query("SELECT * FROM favoritos WHERE id_usuario = :idUsuario AND tipo = :tipo ORDER BY fecha_creacion DESC")
    fun getFavoritosPorTipo(idUsuario: Long, tipo: String): Flow<List<FavoritoEntity>>

    @Query("SELECT id_objeto FROM favoritos WHERE id_usuario = :idUsuario AND tipo = :tipo")
    fun getIdsFavoritos(idUsuario: Long, tipo: String): Flow<List<Long>>

    // Consulta Flow para obtener IDs de ofertas favoritas filtradas por nombre de categoría en Room
    @Query("""
        SELECT f.id_objeto FROM favoritos f
        INNER JOIN productos_oferta p ON f.id_objeto = p.id
        INNER JOIN categorias c ON p.id_categoria = c.id
        WHERE f.id_usuario = :idUsuario
          AND f.tipo = 'producto'
          AND LOWER(c.nombre) = LOWER(:categoria)
        ORDER BY f.fecha_creacion DESC
    """)
    fun getIdsFavoritosProductosPorCategoria(idUsuario: Long, categoria: String): Flow<List<Long>>

    // Consulta Flow para obtener tiendas favoritas filtradas por categoría en Room
    @Query("""
        SELECT t.* FROM tiendas t
        INNER JOIN favoritos f ON f.id_objeto = t.id
        WHERE f.id_usuario = :idUsuario
          AND f.tipo = 'tienda'
          AND LOWER(t.categoria_principal) = LOWER(:categoria)
        ORDER BY f.fecha_creacion DESC
    """)
    fun getTiendasFavoritasPorCategoria(idUsuario: Long, categoria: String): Flow<List<TiendaEntity>>

    @Query("SELECT COUNT(*) FROM favoritos WHERE id_usuario = :idUsuario")
    fun contarFavoritos(idUsuario: Long): Flow<Int>

    @Query("SELECT * FROM favoritos WHERE id_usuario = :idUsuario AND tipo = :tipo AND id_objeto = :idObjeto LIMIT 1")
    suspend fun getFavorito(idUsuario: Long, tipo: String, idObjeto: Long): FavoritoEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE id_usuario = :idUsuario AND tipo = :tipo AND id_objeto = :idObjeto)")
    fun esFavorito(idUsuario: Long, tipo: String, idObjeto: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorito(favorito: FavoritoEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavoritoSiNoExiste(favorito: FavoritoEntity): Long

    @Query("DELETE FROM favoritos WHERE id_usuario = :idUsuario AND tipo = :tipo AND id_objeto = :idObjeto")
    suspend fun deleteFavorito(idUsuario: Long, tipo: String, idObjeto: Long)

    @Query("DELETE FROM favoritos WHERE id = :id")
    suspend fun deleteFavoritoPorId(id: Long)
}