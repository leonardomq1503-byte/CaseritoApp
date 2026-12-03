package com.example.caseritoapp

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.caseritoapp.data.local.CaseritoDatabase
import com.example.caseritoapp.data.local.entity.ProductoOfertaEntity
import com.example.caseritoapp.data.local.entity.TiendaEntity
import com.example.caseritoapp.data.local.entity.UbicacionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withTimeout
import com.example.caseritoapp.data.repository.OfertaRepository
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
            val vencido = producto.copy(id = 4, fechaFin = "2020-01-01T23:59:59-05:00")
            ofertas.insertOfertas(listOf(producto, vencido))

            tiendas.insertTiendas(listOf(tienda.copy(nombreComercial = "Bodega El Sillar")))
            tiendas.insertUbicaciones(listOf(sucursal.copy(nombreSucursal = "Cercado")))
            assertEquals("Bodega El Sillar", ofertas.getOfertasConDetalle().first().single().nombreTienda)
            val detalle = ofertas.getOfertasActivasPorTienda(1).first().single()
            assertEquals("Cercado", detalle.nombreSucursal)
            assertEquals(producto.id, detalle.oferta.id)
            assertEquals(producto.id, ofertas.buscarOfertas("Arroz").first().single().id)
            assertEquals(true, ofertas.getOfertaConDetallePorId(vencido.id).first()?.vencida)

            val formato = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", java.util.Locale.US)
            formato.timeZone = java.util.TimeZone.getTimeZone("America/Lima")
            val repo = OfertaRepository(ofertas)
            val fin = formato.format(java.util.Date(System.currentTimeMillis() + 2500))
            ofertas.insertOfertas(listOf(producto.copy(fechaFin = fin)))
            val emisiones = withTimeout(8000) { repo.ofertasConDetalle.take(2).toList() }
            assertEquals(listOf(producto.id), emisiones.first().map { it.oferta.id })
            assertEquals(emptyList<Long>(), emisiones.last().map { it.oferta.id })
        } finally {
            db.close()
        }
    }
}
