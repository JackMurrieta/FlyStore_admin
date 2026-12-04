package com.flystore.contratos.administrarsubcategorias;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Administrar subcategorías · Cuerpo de POST /api/admin/subcategorias y PUT /api/admin/subcategorias/{id}.
 * Negocio valida los datos.
 *
 * @param idCategoria línea a la que pertenece; solo cambia si la subcategoría no tiene productos.
 */
public record GuardarSubcategoriaPeticionDTO(
        String nombre,
        String descripcion,
        @JsonProperty("id_categoria") Long idCategoria) {}
