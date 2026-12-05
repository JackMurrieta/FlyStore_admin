package com.flystore.modulos.combos;

import com.flystore.contratos.administrarcombos.GuardarComboPeticionDTO;
import com.flystore.contratos.administrarcombos.PiezaComboPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.puertos.IAlmacenImagenes;
import com.flystore.modulos.combos.aplicacion.ComboBO;
import com.flystore.modulos.combos.aplicacion.ReglasCombo;
import com.flystore.modulos.combos.aplicacion.mappers.ComboMapper;
import com.flystore.persistencia.dao.interfaces.IDetallePedidoDAO;
import com.flystore.persistencia.dao.interfaces.IVarianteProductoDAO;
import com.flystore.persistencia.entidades.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Combos: validación, piezas, baja (borrar o desactivar) y qué ve la tienda. */
class ComboBOTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-05T18:00:00Z"), ZoneId.of("America/Hermosillo"));

    private final Marca newEra = marca("New Era");
    private final Producto gorra = producto(1, "Gorra 9FORTY", "150.00", newEra);
    private final Producto sudadera = producto(2, "Sudadera Fly", "600.00", newEra);
    private final VarianteProducto gorraRoja = variante(10, gorra, "Rojo", 8);
    private final VarianteProducto sudaderaM = variante(20, sudadera, "Negro", 3);

    private final List<DetallePedido> combos = new ArrayList<>();
    private final Map<Long, Long> pedidos = new HashMap<>();
    private final List<String> acciones = new ArrayList<>();
    private long siguienteId = 500;

    private ComboBO bo() {
        var dao = puerto(IDetallePedidoDAO.class, (m, a) -> switch (m) {
            case "obtenerCombos" -> List.copyOf(combos);
            case "obtenerCombo" -> combos.stream().filter(c -> c.getId().equals(a[0])).findFirst();
            case "existeOtroComboConNombre" -> combos.stream().anyMatch(c -> c.getNombre().equalsIgnoreCase(((String) a[0]).trim())
                    && !c.getId().equals(a[1]));
            case "guardarCombo" -> { var c = (DetallePedido) a[0]; if (c.getId() == null) { c.setId(siguienteId++); combos.add(c); } yield c; }
            case "contarPedidosRegistradosPorCombo" -> pedidos;
            case "quitarComboDeCarritos" -> { acciones.add("quitar de carritos " + a[0]); yield 2; }
            case "eliminarCombo" -> { acciones.add("eliminar " + ((DetallePedido) a[0]).getId()); combos.remove(a[0]); yield null; }
            default -> throw new AssertionError("IDetallePedidoDAO." + m);
        });
        var variantes = puerto(IVarianteProductoDAO.class, (m, a) -> Stream.of(gorraRoja, sudaderaM).filter(v -> v.getId().equals(a[0])).findFirst());
        var imagenes = new ImagenesPublicas(puerto(IAlmacenImagenes.class, (m, a) -> switch (m) {
            case "rutaDe" -> Optional.empty();
            default -> throw new AssertionError("IAlmacenImagenes." + m);
        }));
        return new ComboBO(dao, variantes, imagenes, new ComboMapper(), RELOJ);
    }

    private static GuardarComboPeticionDTO peticion(String nombre, String precio, PiezaComboPeticionDTO... piezas) {
        return new GuardarComboPeticionDTO(nombre, "  Gorra + sudadera  ", precio == null ? null : new BigDecimal(precio),
                null, null, null, null, List.of(piezas));
    }

    private static PiezaComboPeticionDTO pieza(long variante, int cantidad) {
        return new PiezaComboPeticionDTO(variante, cantidad);
    }

    @Test void creaElComboConSusPiezasYPrecioRegular() {
        var combo = bo().crearCombo(peticion("  Kit  invierno ", "650", pieza(10, 1), pieza(20, 1), pieza(10, 1)), null);
        assertEquals("Kit invierno", combo.nombre());
        assertEquals("Gorra + sudadera", combo.descripcion());
        assertEquals(new BigDecimal("650.00"), combo.precio());
        assertEquals(new BigDecimal("900.00"), combo.precioRegular(), "2 gorras de 150 + 1 sudadera de 600");
        assertTrue(combo.activo());
        assertTrue(combo.enVenta());
        assertEquals(ReglasCombo.VIGENTE, combo.vigencia());
        assertEquals(List.of(1L, 2L), combo.piezas().stream().map(p -> p.idProducto()).toList());
        assertEquals(2, combo.piezas().get(0).cantidad(), "la misma variante repetida se junta");
        var plantilla = combos.get(0);
        assertNull(plantilla.getPedidoVenta(), "la plantilla no pertenece a ningún pedido");
        assertEquals(1, plantilla.getCantidad());
    }

    @Test void validaNombrePrecioPiezasYFechas() {
        var bo = bo();
        assertEquals("Escribe el nombre del combo", error(() -> bo.crearCombo(peticion(" ", "100", pieza(10, 2)), null)));
        assertEquals("Escribe el precio del combo", error(() -> bo.crearCombo(peticion("Kit", null, pieza(10, 2)), null)));
        assertEquals("El precio solo puede tener centavos (2 decimales)", error(() -> bo.crearCombo(peticion("Kit", "10.999", pieza(10, 2)), null)));
        assertEquals("Agrega las piezas del combo", error(() -> bo.crearCombo(peticion("Kit", "100"), null)));
        assertEquals("Un combo lleva al menos 2 piezas", error(() -> bo.crearCombo(peticion("Kit", "100", pieza(10, 1)), null)));
        assertEquals("Una de las piezas ya no existe; vuelve a elegirla", error(() -> bo.crearCombo(peticion("Kit", "100", pieza(99, 2)), null)));
        assertEquals("La fecha de fin no puede ser anterior a la de inicio", error(() -> bo.crearCombo(new GuardarComboPeticionDTO("Kit", null,
                BigDecimal.TEN, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1), null, null, List.of(pieza(10, 2))), null)));
        bo.crearCombo(peticion("Kit", "100", pieza(10, 2)), null);
        var repetido = assertThrows(NegocioException.class, () -> bo.crearCombo(peticion("kit", "100", pieza(10, 2)), null));
        assertEquals(TipoError.RECURSO_YA_EXISTE, repetido.getTipoError());
    }

    @Test void editarCambiaPiezasYConservaLasQueSiguen() {
        var bo = bo();
        var creado = bo.crearCombo(peticion("Kit", "650", pieza(10, 1), pieza(20, 1)), null);
        var filaGorra = combos.get(0).getVariantes().get(0);
        var editado = bo.editarCombo(creado.id(), peticion("Kit", "300", pieza(10, 3)), null);
        assertEquals(1, editado.piezas().size());
        assertEquals(3, editado.piezas().get(0).cantidad());
        assertTrue(filaGorra == combos.get(0).getVariantes().get(0), "la fila de la gorra se reutiliza");
        assertEquals(new BigDecimal("300.00"), editado.precio());
    }

    @Test void sinPedidosRegistradosSeBorraYSeQuitaDeLosCarritos() {
        var bo = bo();
        var creado = bo.crearCombo(peticion("Kit", "650", pieza(10, 1), pieza(20, 1)), null);
        var baja = bo.darDeBajaCombo(creado.id());
        assertTrue(baja.eliminado());
        assertNull(baja.combo());
        assertEquals("Combo eliminado. También se quitó de 2 carritos.", baja.mensaje());
        assertEquals(List.of("quitar de carritos " + creado.id(), "eliminar " + creado.id()), acciones);
    }

    @Test void conPedidosRegistradosSoloSeDesactiva() {
        var bo = bo();
        var creado = bo.crearCombo(peticion("Kit", "650", pieza(10, 1), pieza(20, 1)), null);
        pedidos.put(creado.id(), 3L);
        var baja = bo.darDeBajaCombo(creado.id());
        assertFalse(baja.eliminado());
        assertFalse(baja.combo().activo());
        assertEquals(3, baja.combo().pedidos());
        assertTrue(acciones.isEmpty(), "no se borra ni se toca ningún carrito");
        assertTrue(bo.listarCombosTienda().isEmpty());
    }

    @Test void laTiendaSoloVeCombosActivosVigentesYConPiezasALaVenta() {
        var bo = bo();
        var vigente = bo.crearCombo(peticion("Vigente", "650", pieza(10, 1), pieza(20, 1)), null);
        bo.crearCombo(new GuardarComboPeticionDTO("Navidad", null, new BigDecimal("500"), LocalDate.of(2026, 12, 20), null, null, null,
                List.of(pieza(10, 1), pieza(20, 1))), null);
        bo.crearCombo(new GuardarComboPeticionDTO("Apagado", null, new BigDecimal("500"), null, null, false, null,
                List.of(pieza(10, 2))), null);
        var tienda = bo.listarCombosTienda();
        assertEquals(List.of("Vigente"), tienda.stream().map(c -> c.nombre()).toList());
        assertEquals(new BigDecimal("100.00"), tienda.get(0).ahorro());
        assertEquals(3, tienda.get(0).disponibles(), "3 sudaderas alcanzan para 3 combos");
        assertEquals(ReglasCombo.PROGRAMADO, bo.listarCombos().stream().filter(c -> c.nombre().equals("Navidad")).findFirst().orElseThrow().vigencia());

        sudadera.setEstadoProducto(EstadoProducto.INACTIVO);
        assertTrue(bo.listarCombosTienda().isEmpty(), "si una pieza deja de venderse, el combo se oculta");
        var error = assertThrows(NegocioException.class, () -> bo.obtenerComboEnVenta(vigente.id()));
        assertEquals("El combo «Vigente» ya no está disponible", error.getMessage());
        sudadera.setEstadoProducto(EstadoProducto.PUBLICADO);
        newEra.setActivo(false);
        assertTrue(bo.listarCombosTienda().isEmpty(), "ni si su marca está desactivada");
    }

    /** Las entidades no exponen setId: se asigna como lo haría JPA. */
    private static <T> T conId(T entidad, long id) {
        try {
            var campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
            return entidad;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String error(Runnable accion) {
        return assertThrows(NegocioException.class, accion::run).getMessage();
    }

    private static Marca marca(String nombre) {
        var marca = new Marca();
        marca.setId(1L);
        marca.setNombre(nombre);
        return marca;
    }

    private static Producto producto(long id, String nombre, String precioBase, Marca marca) {
        var producto = new Producto();
        conId(producto, id);
        producto.setNombre(nombre);
        producto.setEstadoProducto(EstadoProducto.PUBLICADO);
        producto.setMarca(marca);
        var precio = new PrecioProducto();
        precio.setTipoPrecio(TipoPrecio.BASE);
        precio.setMinPiezas(1);
        precio.setPrecio(new BigDecimal(precioBase));
        producto.setPrecios(new ArrayList<>(List.of(precio)));
        producto.setImagenes(new ArrayList<>());
        producto.setVariantes(new ArrayList<>());
        return producto;
    }

    private static VarianteProducto variante(long id, Producto producto, String color, int stock) {
        var variante = new VarianteProducto();
        conId(variante, id);
        variante.setProducto(producto);
        var c = new Color();
        conId(c, id);
        c.setNombreColor(color);
        variante.setColor(c);
        variante.setStock(stock);
        producto.getVariantes().add(variante);
        return variante;
    }
}
