package com.example.caseritoapp

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.caseritoapp.data.local.CaseritoDatabase
import com.example.caseritoapp.data.local.entity.ProductoOfertaEntity
import com.example.caseritoapp.data.local.entity.TiendaEntity
import com.example.caseritoapp.data.local.entity.UbicacionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogoRoomTest {
    @Test
    fun refrescarTiendaYSucursalConservaSuOfertaEnInicioYDetalle() = runBlocking {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(contexto, CaseritoDatabase::class.java).build()
        try {
            val tiendas = db.tiendaDao()
            val ofertas = db.ofertaDao()
            val tienda = TiendaEntity(id = 1, nombreComercial = "Bodega", estado = "verificada", fechaRegistro = "")
            val sucursal = UbicacionEntity(id = 2, idTienda = 1, nombreSucursal = "Centro",
                direccion = "Plaza", ciudad = "Arequipa", pais = "Perú", fechaCreacion = "")
            val producto = ProductoOfertaEntity(id = 3, idUbicacion = 2, nombre = "Arroz",
                precioOriginal = 5.0, precioOferta = 4.0, stockDisponible = 2,
                fechaInicio = "2026-01-01", fechaFin = "2099-01-01", fechaCreacion = "")
            tiendas.insertTiendas(listOf(tienda))
            tiendas.insertUbicaciones(listOf(sucursal))
            ofertas.insertOfertas(listOf(producto))

            tiendas.insertTiendas(listOf(tienda.copy(nombreComercial = "Bodega El Sillar")))
            tiendas.insertUbicaciones(listOf(sucursal.copy(nombreSucursal = "Cercado")))
            assertEquals("Bodega El Sillar", ofertas.getOfertasConDetalle().first().single().nombreTienda)
            val detalle = ofertas.getOfertasActivasPorTienda(1).first().single()
            assertEquals("Cercado", detalle.nombreSucursal)
            assertEquals(producto.id, detalle.oferta.id)
        } finally {
            db.close()
        }
    }
}
