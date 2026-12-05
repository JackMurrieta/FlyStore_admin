package com.flystore.modulos.gestionarventa.aplicacion;

import com.flystore.persistencia.entidades.CodigoDescuento;
import com.flystore.persistencia.entidades.DetallePedido;
import com.flystore.persistencia.entidades.PedidoVenta;
import com.flystore.persistencia.entidades.VarianteProducto;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;

/** Reglas sobre las líneas (DetallePedido) del pedido en curso. Opera sobre el pedido ya cargado. */
public interface IDetallePedidoBO {

    /** Suma piezas a la línea de la variante o crea la línea si no existe. Devuelve las piezas resultantes. */
    int agregarVariante(PedidoVenta pedido, VarianteProducto variante, int cantidad);

    /** Cambia las piezas de la línea de la variante; con 0 quita la línea. */
    void actualizarCantidad(PedidoVenta pedido, Long varianteProductoId, int cantidad);

    /** Línea suelta (no de combo) que contiene la variante, si está en el pedido. */
    Optional<DetallePedido> buscarPorVariante(PedidoVenta pedido, Long varianteProductoId);

    // ===== Combos =====

    /**
     * Suma combos a la línea del combo o crea la línea copiando nombre, precio y piezas de la plantilla.
     * Devuelve los combos resultantes en la línea.
     */
    int agregarCombo(PedidoVenta pedido, DetallePedido plantilla, int cantidad);

    /** Cambia cuántos combos hay en la línea; con 0 la quita. */
    void actualizarCantidadCombo(PedidoVenta pedido, Long comboId, int cantidad);

    /** Línea del pedido armada desde el combo, si está. */
    Optional<DetallePedido> buscarPorCombo(PedidoVenta pedido, Long comboId);

    /** Piezas de la variante en todo el pedido: líneas sueltas más las que van dentro de combos. */
    int piezasDeVariante(PedidoVenta pedido, Long varianteProductoId);

    /**
     * Recalcula precio unitario y esquema de las líneas sueltas, agrupando sus piezas por producto,
     * y ajusta el descuento por pieza del código aplicado. Las líneas de combo toman el precio, nombre
     * y piezas actuales de su plantilla; no cuentan para el mayoreo ni reciben códigos.
     */
    void recalcularPrecios(PedidoVenta pedido);

    /**
     * Aplica el código a las líneas de los productos indicados; sustituye otro código que tuvieran.
     * Devuelve cuántas líneas lo recibieron.
     */
    int aplicarCodigoDescuento(PedidoVenta pedido, CodigoDescuento codigo, Set<Long> productosAplicables);

    /** Quita el código de todas las líneas que lo tengan. */
    void quitarCodigoDescuento(PedidoVenta pedido, CodigoDescuento codigo);

    /** Códigos distintos aplicados en el pedido. */
    Collection<CodigoDescuento> obtenerCodigosAplicados(PedidoVenta pedido);

    /** (precioUnitario − descuentoUnitario) × cantidad. */
    BigDecimal calcularSubtotal(DetallePedido detalle);
}
