package com.flystore.contratos.administrarsubcategorias;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Administrar subcategorías · Subcategoría de una línea (categoría) con cuántos productos tiene.
 *
 * @param productos productos con cualquier estado; con productos no se borra ni cambia de línea.
 */
public record SubcategoriaAdminDTO(
        Long id,
        String nombre,
        String descripcion,
        @JsonProperty("id_categoria") Long idCategoria,
        String categoria,
        long productos) {}
