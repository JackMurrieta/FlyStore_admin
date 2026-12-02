package com.flystore.modulos.gestionarventa;

import com.flystore.contratos.administrardescuentos.GuardarCodigoDescuentoPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.gestionarventa.aplicacion.CodigoDescuentoBO;
import com.flystore.persistencia.dao.interfaces.ICodigoDescuentoDAO;
import com.flystore.persistencia.entidades.CodigoDescuento;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Administrar códigos de descuento: monto fijo por pieza, vigencia, límite de usos y productos. */
class CodigoDescuentoAdminTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T18:00:00Z"), ZoneId.of("America/Hermosillo"));
    private final List<CodigoDescuento> codigos = new ArrayList<>();
    private final List<Collection<?>> ligados = new ArrayList<>();

    private CodigoDescuentoBO bo() {
        return new CodigoDescuentoBO(puerto(ICodigoDescuentoDAO.class, (m, a) -> switch (m) {
            case "existeOtroConCodigo" -> codigos.stream().anyMatch(c -> c.getCodigo().equals(a[0]) && !c.getId().equals(a[1]));
            case "guardar" -> { var c = (CodigoDescuento) a[0]; if (c.getId() == null) { id(c, 30L); codigos.add(c); } yield c; }
            case "reemplazarProductos" -> { var ids = (Collection<?>) a[1]; ligados.add(ids); yield (int) ids.stream().filter(i -> (Long) i < 900).count(); }
            case "obtenerProductosPorCodigo" -> Map.of();
            case "obtenerPorId" -> codigos.stream().filter(c -> c.getId().equals(a[0])).findFirst();
            default -> throw new AssertionError(m);
        }), RELOJ);
    }

    private static GuardarCodigoDescuentoPeticionDTO peticion(String codigo, String monto, String inicio, String fin, Integer limite,
            List<Long> productos) {
        return new GuardarCodigoDescuentoPeticionDTO(codigo, monto == null ? null : new BigDecimal(monto), inicio, fin, limite, null, productos);
    }

    private static TipoError error(Runnable accion) {
        return assertThrows(NegocioException.class, accion::run).getTipoError();
    }

    @Test void altaEnMayusculasVigenteDesdeHoyYConSusProductos() {
        var creado = bo().crearCodigo(peticion(" buenfin-26 ", "25.5", null, "2026-12-31", 100, List.of(5L, 6L, 5L)));
        assertEquals("BUENFIN-26", creado.codigo());
        assertEquals(new BigDecimal("25.50"), creado.montoPorPieza());
        assertEquals("2026-12-01", creado.fechaInicio(), "sin fecha de inicio empieza hoy (hora de Sonora)");
        assertEquals("VIGENTE", creado.vigencia());
        assertEquals(0, creado.usosActuales());
        assertEquals(List.of(5L, 6L), List.copyOf(ligados.getFirst()));
    }

    @Test void validaTextoMontoFechasLimiteYProductos() {
        var bo = bo();
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("A B", "10", null, null, null, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("PROMO", "0", null, null, null, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("PROMO", "10.123", null, null, null, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("PROMO", "10", "2026-12-10", "2026-12-01", null, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("PROMO", "10", "10/12/2026", null, null, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("PROMO", "10", null, null, 0, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearCodigo(peticion("PROMO", "10", null, null, null, List.of()))));
        assertEquals(TipoError.CONFLICTO_DE_DATOS, error(() -> bo.crearCodigo(peticion("PROMO", "10", null, null, null, List.of(1L, 999L)))));
    }

    @Test void codigoRepetidoYLimiteMenorALosUsosSeRechazan() {
        var existente = new CodigoDescuento();
        id(existente, 1L);
        existente.setCodigo("VERANO");
        existente.setUsosActuales(5);
        existente.setActivo(true);
        codigos.add(existente);
        var bo = bo();
        assertEquals(TipoError.RECURSO_YA_EXISTE, error(() -> bo.crearCodigo(peticion("verano", "10", null, null, null, List.of(1L)))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.editarCodigo(1L, peticion("VERANO", "10", null, null, 4, List.of(1L)))));
        var editado = bo.editarCodigo(1L, peticion("VERANO", "10", null, null, 5, List.of(1L)));
        assertEquals("AGOTADO", editado.vigencia());
        assertTrue(editado.activo(), "editar sin indicar el estado lo conserva");
        assertNull(editado.fechaInicio(), "al editar no se inventa una fecha de inicio");
        assertEquals("INACTIVO", bo.cambiarEstadoCodigo(1L, false).vigencia());
    }

    @Test void vigenciaProgramadaYVencida() {
        var bo = bo();
        assertEquals("PROGRAMADO", bo.crearCodigo(peticion("NAVIDAD", "10", "2026-12-20", null, null, List.of(1L))).vigencia());
        var vencido = new CodigoDescuento();
        id(vencido, 2L);
        vencido.setCodigo("PASADO");
        vencido.setActivo(true);
        vencido.setFechaFin(LocalDate.of(2026, 11, 30));
        codigos.add(vencido);
        assertEquals("VENCIDO", bo.cambiarEstadoCodigo(2L, true).vigencia());
    }

    private static void id(Object entidad, long id) {
        try {
            var campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
