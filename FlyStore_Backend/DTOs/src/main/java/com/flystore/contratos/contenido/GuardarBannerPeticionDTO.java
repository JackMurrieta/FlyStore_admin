package com.flystore.contratos.contenido;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Contenido del sitio · Parte «banner» (JSON) de POST /api/admin/contenido/banners y PUT .../banners/{id}.
 * La foto nueva viaja en la parte «imagen» (JPG, PNG o WEBP de hasta 5 MB). Negocio valida los datos.
 *
 * @param ubicacion CARRUSEL o PROMOCION (solo al crear; al editar se conserva la del banner).
 */
public record GuardarBannerPeticionDTO(
        String ubicacion,
        String titulo,
        String subtitulo,
        @JsonProperty("texto_boton") String textoBoton,
        String enlace,
        Boolean activo) {}
