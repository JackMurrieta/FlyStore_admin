package com.flystore.contratos.administrarmarcas;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Administrar marcas · Parte «marca» (JSON) de POST /api/admin/marcas y PUT /api/admin/marcas/{id}.
 * El logo nuevo viaja en la parte «logo» (JPG, PNG o WEBP de hasta 5 MB). Negocio valida los datos.
 *
 * @param quitarLogo true para quitar el logo actual sin subir otro.
 */
public record GuardarMarcaPeticionDTO(
        String nombre,
        Boolean activo,
        @JsonProperty("quitar_logo") Boolean quitarLogo) {}
