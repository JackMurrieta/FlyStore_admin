package com.flystore.persistencia.dao;

import com.flystore.persistencia.cambios.CambiosProducto;
import com.flystore.persistencia.entidades.*;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActualizacionPreciosProductoDAOTest {
    @Test void conservaLasFilasExistentesAlGuardarLosMismosEsquemas() throws Exception {
        var contexto = contexto();
        var anteriores = List.copyOf(contexto.producto().getPrecios());

        contexto.dao().actualizar(82L, cambios(List.of(
                precio(TipoPrecio.BASE, "100", 1),
                precio(TipoPrecio.MAYOREO, "90", 6),
                precio(TipoPrecio.DISTRIBUIDOR, "80", 12))));

        assertEquals(3, contexto.producto().getPrecios().size());
        for (int i = 0; i < anteriores.size(); i++) {
            assertSame(anteriores.get(i), contexto.producto().getPrecios().get(i),
                    "Conservar el precio administrado evita volver a insertar el mismo producto/tipo");
            assertEquals(201L + i, anteriores.get(i).getId());
        }
        assertEquals(1, contexto.flushes().get());
    }

    @Test void actualizaImportesYMinimosSinReemplazarLaIdentidadDelPrecio() throws Exception {
        var contexto = contexto();
        var base = contexto.producto().getPrecios().getFirst();
        var mayoreo = contexto.producto().getPrecios().get(1);

        contexto.dao().actualizar(82L, cambios(List.of(
                precio(TipoPrecio.BASE, "120", 1),
                precio(TipoPrecio.MAYOREO, "105", 8))));

        assertEquals(2, contexto.producto().getPrecios().size());
        assertSame(base, contexto.producto().getPrecios().getFirst());
        assertSame(mayoreo, contexto.producto().getPrecios().get(1));
        assertEquals(new BigDecimal("120"), base.getPrecio());
        assertEquals(new BigDecimal("105"), mayoreo.getPrecio());
        assertEquals(8, mayoreo.getMinPiezas());
    }

    @Test void agregaSoloTiposNuevosYQuitaSoloLosOmitidosInclusoEnGuardadosRepetidos() throws Exception {
        var contexto = contexto();
        var base = contexto.producto().getPrecios().getFirst();
        var nuevo = precio(TipoPrecio.EMPRENDEDOR, "95", 3);
        contexto.dao().actualizar(82L, cambios(List.of(precio(TipoPrecio.BASE, "100", 1), nuevo)));
        assertEquals(List.of(base, nuevo), contexto.producto().getPrecios());
        assertSame(contexto.producto(), nuevo.getProducto());
        assertNull(nuevo.getId());

        contexto.dao().actualizar(82L, cambios(List.of(
                precio(TipoPrecio.BASE, "100", 1), precio(TipoPrecio.EMPRENDEDOR, "90", 4))));
        assertEquals(List.of(base, nuevo), contexto.producto().getPrecios());
        assertEquals(new BigDecimal("90"), nuevo.getPrecio());
        assertEquals(4, nuevo.getMinPiezas());
    }

    private static CambiosProducto cambios(List<PrecioProducto> precios) {
        return new CambiosProducto("91U183J128HA-34SFA", "Prueba ropa", "Descripcion",
                4L, 16L, EstadoProducto.PUBLICADO, Map.of(), List.of(), List.of(), precios);
    }

    private static PrecioProducto precio(TipoPrecio tipo, String importe, int minimo) {
        var precio = new PrecioProducto();
        precio.setTipoPrecio(tipo);
        precio.setPrecio(new BigDecimal(importe));
        precio.setMinPiezas(minimo);
        return precio;
    }

    private static Contexto contexto() throws Exception {
        var categoria = new Categoria();
        id(categoria, 2L);
        var subcategoria = new Subcategoria();
        subcategoria.setId(4L);
        subcategoria.setCategoria(categoria);
        var marca = new Marca();
        marca.setId(16L);
        marca.setActivo(true);
        var producto = new Producto();
        id(producto, 82L);
        producto.setSubcategoria(subcategoria);
        producto.setMarca(marca);
        producto.setVariantes(new ArrayList<>());
        producto.setImagenes(new ArrayList<>());
        producto.setPrecios(new ArrayList<>(List.of(
                precio(TipoPrecio.BASE, "100", 1),
                precio(TipoPrecio.MAYOREO, "90", 6),
                precio(TipoPrecio.DISTRIBUIDOR, "80", 12))));
        for (int i = 0; i < producto.getPrecios().size(); i++) {
            id(producto.getPrecios().get(i), 201L + i);
            producto.getPrecios().get(i).setProducto(producto);
        }
        var flushes = new AtomicInteger();
        var em = (EntityManager) Proxy.newProxyInstance(
                ActualizacionPreciosProductoDAOTest.class.getClassLoader(),
                new Class<?>[]{EntityManager.class}, (proxy, metodo, argumentos) -> {
                    if (metodo.getName().equals("flush")) { flushes.incrementAndGet(); return null; }
                    if (metodo.getName().equals("find")) {
                        if (argumentos[0] == Producto.class) { assertEquals(82L, argumentos[1]); return producto; }
                        if (argumentos[0] == Subcategoria.class) return subcategoria;
                        if (argumentos[0] == Marca.class) return marca;
                    }
                    throw new AssertionError(metodo.getName());
                });
        var dao = new ProductoDAO();
        var campo = ProductoDAO.class.getDeclaredField("entityManager");
        campo.setAccessible(true);
        campo.set(dao, em);
        return new Contexto(dao, producto, flushes);
    }

    private static void id(Object entidad, Long valor) throws Exception {
        var campo = entidad.getClass().getDeclaredField("id");
        campo.setAccessible(true);
        campo.set(entidad, valor);
    }

    private record Contexto(ProductoDAO dao, Producto producto, AtomicInteger flushes) {}
}
