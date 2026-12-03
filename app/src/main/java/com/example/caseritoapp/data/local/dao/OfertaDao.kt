package com.example.caseritoapp.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import androidx.room.Update
import com.example.caseritoapp.data.local.entity.CategoriaEntity
import com.example.caseritoapp.data.local.entity.ImagenProductoEntity
import com.example.caseritoapp.data.local.entity.ProductoOfertaEntity
import kotlinx.coroutines.flow.Flow

data class OfertaConDetalle(
    @Embedded val oferta: ProductoOfertaEntity,
    @ColumnInfo(name = "nombre_tienda") val nombreTienda: String? = null,
    @ColumnInfo(name = "nombre_sucursal") val nombreSucursal: String? = null,
    @ColumnInfo(name = "nombre_categoria") val nombreCategoria: String? = null,
    @ColumnInfo(name = "id_tienda") val idTienda: Long? = null,
    val direccion: String? = null,
    val ciudad: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val vencida: Boolean = false,
    val horarios: String? = null,
    val telefono: String? = null
)

@Dao
interface OfertaDao {
    @Query("""
        SELECT DISTINCT CAST(ROUND((julianday(fecha_fin) - 2440587.5) * 86400000) AS INTEGER) AS fin
        FROM productos_oferta
        WHERE estado = 'activo' AND julianday(fecha_fin) > julianday('now')
        ORDER BY fin
    """)
    fun observarVencimientos(): Flow<List<Long>>


    @Query("""
        SELECT o.*, (julianday(o.fecha_fin) IS NULL OR julianday(o.fecha_fin) <= julianday('now')) AS vencida,
               t.nombre_comercial AS nombre_tienda, u.nombre_sucursal AS nombre_sucursal,
               c.nombre AS nombre_categoria, u.id_tienda AS id_tienda, u.direccion AS direccion,
               u.ciudad AS ciudad, u.latitud AS latitud, u.longitud AS longitud,
               u.horarios AS horarios, u.telefono AS telefono
        FROM productos_oferta o
        LEFT JOIN ubicaciones u ON o.id_ubicacion = u.id
        LEFT JOIN tiendas t ON u.id_tienda = t.id
        LEFT JOIN categorias c ON o.id_categoria = c.id
        WHERE o.estado = 'activo' AND julianday(o.fecha_fin) > julianday('now')
        ORDER BY o.fecha_inicio DESC
    """)
    fun getOfertasConDetalle(): Flow<List<OfertaConDetalle>>

    @Query("""
        SELECT o.*, (julianday(o.fecha_fin) IS NULL OR julianday(o.fecha_fin) <= julianday('now')) AS vencida,
               t.nombre_comercial AS nombre_tienda, u.nombre_sucursal AS nombre_sucursal,
               c.nombre AS nombre_categoria, u.id_tienda AS id_tienda, u.direccion AS direccion,
               u.ciudad AS ciudad, u.latitud AS latitud, u.longitud AS longitud,
               u.horarios AS horarios, u.telefono AS telefono
        FROM productos_oferta o
        LEFT JOIN ubicaciones u ON o.id_ubicacion = u.id
        LEFT JOIN tiendas t ON u.id_tienda = t.id
        LEFT JOIN categorias c ON o.id_categoria = c.id
        WHERE o.id = :id
        LIMIT 1
    """)
    fun getOfertaConDetallePorId(id: Long): Flow<OfertaConDetalle?>

    @Query("""
        SELECT o.*, (julianday(o.fecha_fin) IS NULL OR julianday(o.fecha_fin) <= julianday('now')) AS vencida,
               t.nombre_comercial AS nombre_tienda, u.nombre_sucursal AS nombre_sucursal,
               c.nombre AS nombre_categoria, u.id_tienda AS id_tienda, u.direccion AS direccion,
               u.ciudad AS ciudad, u.latitud AS latitud, u.longitud AS longitud,
               u.horarios AS horarios, u.telefono AS telefono
        FROM productos_oferta o
        LEFT JOIN ubicaciones u ON o.id_ubicacion = u.id
        LEFT JOIN tiendas t ON u.id_tienda = t.id
        LEFT JOIN categorias c ON o.id_categoria = c.id
        WHERE u.id_tienda = :idTienda AND o.estado = 'activo' AND julianday(o.fecha_fin) > julianday('now')
        ORDER BY o.fecha_inicio DESC
    """)
    fun getOfertasActivasPorTienda(idTienda: Long): Flow<List<OfertaConDetalle>>

    @Query("SELECT * FROM productos_oferta WHERE estado = 'activo' AND julianday(fecha_fin) > julianday('now') ORDER BY fecha_inicio DESC")
    fun getOfertasActivas(): Flow<List<ProductoOfertaEntity>>

    @Query("SELECT * FROM productos_oferta WHERE id_categoria = :categoriaId AND estado = 'activo' AND julianday(fecha_fin) > julianday('now')")
    fun getOfertasPorCategoria(categoriaId: Long): Flow<List<ProductoOfertaEntity>>

    @Query("""
        SELECT * FROM productos_oferta 
        WHERE (nombre LIKE '%' || :query || '%' OR descripcion LIKE '%' || :query || '%')
          AND estado = 'activo' AND julianday(fecha_fin) > julianday('now')
    """)
    fun buscarOfertas(query: String): Flow<List<ProductoOfertaEntity>>

    @Query("SELECT * FROM productos_oferta WHERE id = :id LIMIT 1")
    suspend fun getOfertaPorId(id: Long): ProductoOfertaEntity?

    @Query("UPDATE productos_oferta SET stock_disponible = :stock, estado = :estado WHERE id = :id")
    suspend fun actualizarStock(id: Long, stock: Int, estado: String)

    @Query("SELECT * FROM imagenes_producto WHERE id_producto = :idProducto ORDER BY es_principal DESC, orden ASC")
    fun getImagenesPorProducto(idProducto: Long): Flow<List<ImagenProductoEntity>>

    @Query("SELECT * FROM categorias ORDER BY nombre ASC")
    fun getCategorias(): Flow<List<CategoriaEntity>>

    @Upsert
    suspend fun insertOfertas(ofertas: List<ProductoOfertaEntity>)

    @Upsert
    suspend fun insertOferta(oferta: ProductoOfertaEntity): Long

    @Upsert
    suspend fun insertCategorias(categorias: List<CategoriaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImagenes(imagenes: List<ImagenProductoEntity>)

    @Update
    suspend fun updateOferta(oferta: ProductoOfertaEntity)

    @Delete
    suspend fun deleteOferta(oferta: ProductoOfertaEntity)
}
