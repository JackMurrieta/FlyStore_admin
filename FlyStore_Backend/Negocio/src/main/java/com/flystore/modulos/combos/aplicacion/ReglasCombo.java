package com.flystore.modulos.combos.aplicacion;

import com.flystore.persistencia.entidades.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Reglas de un combo (plantilla = DetallePedido sin pedido): vigencia, si está a la venta y su stock.
 * Funciones puras, sin acceso a la base, para que el carrito y el panel decidan igual.
 */
public final class ReglasCombo {

    public static final String VIGENTE = "VIGENTE";
    public static final String PROGRAMADO = "PROGRAMADO";
    public static final String VENCIDO = "VENCIDO";

    /** Mismos estados en los que un producto suelto se puede comprar. */
    static final Set<EstadoProducto> EN_VENTA = Set.of(EstadoProducto.PUBLICADO, EstadoProducto.STOCK_BAJO);

    private ReglasCombo() {}

    /** VIGENTE, PROGRAMADO (aún no empieza) o VENCIDO (ya terminó). Fechas inclusivas; sin fechas no vence. */
    public static String vigencia(DetallePedido combo, LocalDate hoy) {
        if (combo.getFechaInicio() != null && hoy.isBefore(combo.getFechaInicio())) return PROGRAMADO;
        if (combo.getFechaFin() != null && hoy.isAfter(combo.getFechaFin())) return VENCIDO;
        return VIGENTE;
    }

    /** La pieza se puede vender: producto publicado y marca no desactivada. */
    public static boolean piezaEnVenta(DetallePedidoVarianteProducto pieza) {
        var producto = pieza.getVarianteProducto().getProducto();
        return EN_VENTA.contains(producto.getEstadoProducto())
                && (producto.getMarca() == null || !Boolean.FALSE.equals(producto.getMarca().getActivo()));
    }

    /** Lo ve el cliente y lo puede agregar: activo, vigente, con piezas y todas a la venta. */
    public static boolean estaEnVenta(DetallePedido combo, LocalDate hoy) {
        return combo != null && combo.esPlantillaCombo() && Boolean.TRUE.equals(combo.getActivo())
                && VIGENTE.equals(vigencia(combo, hoy)) && !piezas(combo).isEmpty()
                && piezas(combo).stream().allMatch(ReglasCombo::piezaEnVenta);
    }

    /** Combos completos que se pueden armar con el stock actual. */
    public static int disponibles(DetallePedido combo) {
        return piezas(combo).stream()
                .mapToInt(p -> stock(p.getVarianteProducto()) / Math.max(1, cantidad(p)))
                .min().orElse(0);
    }

    /** Suma de los precios BASE de las piezas (cantidad incluida). */
    public static BigDecimal precioRegular(DetallePedido combo) {
        return piezas(combo).stream()
                .map(p -> precioBase(p.getVarianteProducto().getProducto()).multiply(BigDecimal.valueOf(cantidad(p))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Precio BASE por pieza del producto (el de menor mínimo de piezas); 0 si no tiene. */
    public static BigDecimal precioBase(Producto producto) {
        return producto.getPrecios() == null ? BigDecimal.ZERO : producto.getPrecios().stream()
                .filter(p -> p.getTipoPrecio() == TipoPrecio.BASE && p.getPrecio() != null)
                .min(Comparator.comparing(PrecioProducto::getMinPiezas, Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(PrecioProducto::getPrecio).orElse(BigDecimal.ZERO);
    }

    /** Primera imagen del color de la variante; si no hay, la primera del producto. */
    public static String imagen(VarianteProducto variante) {
        var imagenes = variante.getProducto().getImagenes();
        if (imagenes == null || imagenes.isEmpty()) return null;
        var porOrden = Comparator.comparing(ImagenProducto::getOrden, Comparator.nullsLast(Comparator.naturalOrder()));
        var colorId = variante.getColor() == null ? null : variante.getColor().getId();
        return imagenes.stream()
                .filter(i -> colorId != null && i.getColor() != null && colorId.equals(i.getColor().getId()))
                .min(porOrden)
                .or(() -> imagenes.stream().min(porOrden))
                .map(ImagenProducto::getUrlImagen)
                .orElse(null);
    }

    /** Imagen propia del combo o, si no tiene, la de su primera pieza. */
    public static String imagenCombo(DetallePedido combo) {
        if (combo.getImagenUrl() != null) return combo.getImagenUrl();
        return piezas(combo).stream().map(p -> imagen(p.getVarianteProducto())).filter(i -> i != null).findFirst().orElse(null);
    }

    public static List<DetallePedidoVarianteProducto> piezas(DetallePedido combo) {
        return combo.getVariantes() == null ? List.of() : combo.getVariantes();
    }

    public static int cantidad(DetallePedidoVarianteProducto pieza) {
        return pieza.getCantidadEnCombo() == null ? 1 : pieza.getCantidadEnCombo();
    }

    private static int stock(VarianteProducto variante) {
        return variante.getStock() == null ? 0 : Math.max(0, variante.getStock());
    }
}
