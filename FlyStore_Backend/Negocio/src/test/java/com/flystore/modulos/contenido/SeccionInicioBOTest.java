package com.flystore.modulos.contenido;

import com.flystore.contratos.catalogo.ProductoTarjetaDTO;
import com.flystore.contratos.contenido.GuardarSeccionInicioPeticionDTO;
import com.flystore.contratos.contenido.SeccionProductosDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ICatalogoBO;
import com.flystore.modulos.contenido.aplicacion.SeccionInicioBO;
import com.flystore.persistencia.dao.interfaces.ISeccionInicioDAO;
import com.flystore.persistencia.entidades.Producto;
import com.flystore.persistencia.entidades.SeccionInicio;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import static com.flystore.modulos.contenido.BannerSitioBOTest.id;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Contenido del sitio · Filas de productos elegidos a mano en el inicio. */
class SeccionInicioBOTest {

    private final List<SeccionInicio> secciones = new ArrayList<>();
    private final Map<Long, List<Producto>> elegidos = new HashMap<>();
    private final List<List<Long>> pedidosDeTarjetas = new ArrayList<>();

    private SeccionInicioBO bo(List<Long> visibles) {
        var dao = puerto(ISeccionInicioDAO.class, (m, a) -> switch (m) {
            case "obtenerTodas" -> List.copyOf(secciones);
            case "obtenerActivas" -> secciones.stream().filter(s -> !Boolean.FALSE.equals(s.getActivo())).toList();
            case "obtenerPorId" -> secciones.stream().filter(s -> s.getId().equals(a[0])).findFirst();
            case "guardar" -> {
                var s = (SeccionInicio) a[0];
                if (s.getId() == null) { id(s, 50L + secciones.size()); secciones.add(s); }
                yield s;
            }
            case "reemplazarProductos" -> {
                @SuppressWarnings("unchecked") var ids = (List<Long>) a[1];
                // Los ids mayores a 900 «ya no existen».
                var productos = ids.stream().filter(i -> i < 900).map(SeccionInicioBOTest::producto).toList();
                elegidos.put(((SeccionInicio) a[0]).getId(), productos);
                yield productos.size();
            }
            case "obtenerProductosPorSeccion" -> elegidos;
            case "eliminar" -> { secciones.remove(a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        var catalogo = puerto(ICatalogoBO.class, (m, a) -> {
            assertEquals("obtenerTarjetas", m);
            @SuppressWarnings("unchecked") var ids = (List<Long>) a[0];
            pedidosDeTarjetas.add(ids);
            return ids.stream().filter(visibles::contains).map(SeccionInicioBOTest::tarjeta).toList();
        });
        return new SeccionInicioBO(dao, catalogo, Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC));
    }

    private static Producto producto(long id) {
        var producto = new Producto();
        id(producto, id);
        producto.setNombre("Producto " + id);
        return producto;
    }

    private static ProductoTarjetaDTO tarjeta(Long id) {
        return new ProductoTarjetaDTO(id, "C" + id, "Producto " + id, "Fly", "Planos", null, null, List.of(), null);
    }

    private SeccionInicio seccion(String titulo, boolean activa, Long... productos) {
        var seccion = new SeccionInicio();
        id(seccion, 10L + secciones.size());
        seccion.setTitulo(titulo);
        seccion.setOrden(secciones.size() + 1);
        seccion.setActivo(activa);
        secciones.add(seccion);
        elegidos.put(seccion.getId(), java.util.Arrays.stream(productos).map(SeccionInicioBOTest::producto).toList());
        return seccion;
    }

    @Test void laTiendaVeSoloProductosVisiblesEnElOrdenElegidoYOcultaFilasVacias() {
        seccion("Productos destacados", true, 4L, 2L, 3L);
        seccion("Nuevos", true, 5L);
        seccion("Ocultos", false, 2L);
        seccion("Mezcla", true, 3L, 6L);
        var filas = bo(List.of(2L, 3L, 4L, 6L)).obtenerSeccionesPublicas(UUID.randomUUID());
        assertEquals(List.of("Productos destacados", "Mezcla"), filas.stream().map(SeccionProductosDTO::titulo).toList());
        assertEquals(List.of(4L, 2L, 3L), filas.getFirst().productos().stream().map(ProductoTarjetaDTO::idProducto).toList());
        assertEquals(List.of(3L, 6L), filas.get(1).productos().stream().map(ProductoTarjetaDTO::idProducto).toList(),
                "un producto puede estar en varias filas");
        assertEquals(1, pedidosDeTarjetas.size(), "una sola consulta de tarjetas para todas las filas");
    }

    @Test void altaAlFinalSinRepetidosYConTopeDeProductos() {
        seccion("Productos destacados", true, 1L);
        var bo = bo(List.of());
        var creada = bo.crearSeccion(new GuardarSeccionInicioPeticionDTO("  Gorras   de temporada ", null, null, List.of(7L, 8L, 7L)));
        assertEquals("Gorras de temporada", creada.titulo());
        assertEquals(2, creada.orden());
        assertTrue(creada.activo());
        assertEquals(List.of(7L, 8L), creada.productos().stream().map(p -> p.id()).toList());

        var trece = LongStream.rangeClosed(1, 13).boxed().toList();
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearSeccion(new GuardarSeccionInicioPeticionDTO("Muchos", null, true, trece))).getTipoError());
        assertEquals(TipoError.CONFLICTO_DE_DATOS, assertThrows(NegocioException.class,
                () -> bo.editarSeccion(creada.id(), new GuardarSeccionInicioPeticionDTO("Gorras", null, true, List.of(7L, 999L)))).getTipoError(),
                "si un producto ya no existe se avisa en lugar de guardar la fila incompleta");
    }

    @Test void editarSinListaConservaLosProductosYHayTopeDeFilas() {
        var destacados = seccion("Productos destacados", true, 1L, 2L);
        var bo = bo(List.of());
        var editada = bo.editarSeccion(destacados.getId(), new GuardarSeccionInicioPeticionDTO("Destacados", "Lo mejor", false, null));
        assertEquals(List.of(1L, 2L), editada.productos().stream().map(p -> p.id()).toList());
        assertFalse(editada.activo());
        assertEquals("Lo mejor", editada.subtitulo());
        for (int i = 0; i < 9; i++) seccion("Fila " + i, true);
        assertEquals(TipoError.CONFLICTO_DE_DATOS, assertThrows(NegocioException.class,
                () -> bo.crearSeccion(new GuardarSeccionInicioPeticionDTO("Once", null, true, List.of()))).getTipoError());
    }
}
