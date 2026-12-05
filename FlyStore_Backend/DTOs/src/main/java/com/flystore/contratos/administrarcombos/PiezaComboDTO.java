package com.flystore.contratos.administrarcombos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * Combos · Pieza de un combo: una variante exacta (producto, color y talla) y cuántas lleva el combo.
 *
 * @param existencia  stock actual de la variante.
 * @param enVenta     false si el producto no está publicado o su marca está desactivada (el combo no se muestra).
 * @param precioBase  precio BASE del producto por pieza; sirve para mostrar cuánto se ahorra con el combo.
 */
public record PiezaComboDTO(
        @JsonProperty("variante_producto_id") Long varianteProductoId,
        @JsonProperty("id_producto") Long idProducto,
        String clave,
        String producto,
        String marca,
        String color,
        @JsonProperty("tipo_talla") String tipoTalla,
        String talla,
        @JsonProperty("imagen_url") String imagenUrl,
        int cantidad,
        int existencia,
        @JsonProperty("en_venta") boolean enVenta,
        @JsonProperty("precio_base") BigDecimal precioBase) {}
