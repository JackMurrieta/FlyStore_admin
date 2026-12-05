package com.flystore.contratos.gestionarventa;

/**
 * Pieza de un combo dentro del pedido: se muestra como producto aparte, pero se cobra con el combo.
 *
 * @param cantidadPorCombo piezas de esta variante en un combo; el total es cantidadPorCombo × cantidad del combo.
 * @param existencia       stock actual de la variante.
 */
public record PiezaEnPedidoDTO(
        Long varianteProductoId,
        String productoNombre,
        String marca,
        String tipoTalla,
        String talla,
        String color,
        String imagenUrl,
        int cantidadPorCombo,
        Integer existencia) {}
