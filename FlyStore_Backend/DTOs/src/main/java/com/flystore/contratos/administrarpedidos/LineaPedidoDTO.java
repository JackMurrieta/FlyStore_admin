package com.flystore.contratos.administrarpedidos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * CU-04 · Línea del pedido. {@code precioUnitario} ya incluye el descuento por pieza del código
 * aplicado, de modo que subtotal = precioUnitario × cantidad. En un combo, {@code producto} es «Combo: nombre»,
 * el precio es el del combo y {@code piezas} lista lo que hay que preparar; en otras líneas es null.
 */
public record LineaPedidoDTO(
        String producto,
        String talla,
        int cantidad,
        @JsonProperty("precio_unitario") BigDecimal precioUnitario,
        BigDecimal subtotal,
        List<PiezaLineaPedidoDTO> piezas) {

    /** Línea de un solo producto (sin piezas de combo). */
    public LineaPedidoDTO(String producto, String talla, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
        this(producto, talla, cantidad, precioUnitario, subtotal, null);
    }
}
