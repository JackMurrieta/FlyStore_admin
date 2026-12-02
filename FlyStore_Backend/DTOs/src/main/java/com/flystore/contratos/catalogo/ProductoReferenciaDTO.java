package com.flystore.contratos.catalogo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Producto elegido en el panel (códigos de descuento y filas del inicio): lo justo para reconocerlo.
 *
 * @param estado    PUBLICADO, STOCK_BAJO, BORRADOR o INACTIVO.
 * @param imagenUrl primera foto del producto; null si no tiene.
 */
public record ProductoReferenciaDTO(
        Long id,
        String clave,
        String nombre,
        String estado,
        @JsonProperty("imagen_url") String imagenUrl) {}
