package com.flystore.contratos.administrarmarcas;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Administrar marcas · Marca con su logo (el que sale en el mosaico de marcas de cada línea).
 *
 * @param activo    false oculta la marca y sus productos de la tienda sin cambiar el estado de cada producto.
 * @param productos productos de la marca con cualquier estado; con productos no se puede eliminar.
 */
public record MarcaAdminDTO(
        Long id,
        String nombre,
        @JsonProperty("logo_url") String logoUrl,
        boolean activo,
        long productos) {}
