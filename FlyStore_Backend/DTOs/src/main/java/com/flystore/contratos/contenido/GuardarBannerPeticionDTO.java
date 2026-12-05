package com.flystore.contratos.contenido;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Contenido del sitio · Parte «banner» (JSON) de POST /api/admin/contenido/banners y PUT .../banners/{id}.
 * La foto nueva viaja en la parte «imagen» y la de celular en «imagen_movil» (JPG, PNG o WEBP de hasta 5 MB).
 * Negocio valida los datos.
 *
 * @param ubicacion CARRUSEL o PROMOCION (solo al crear; al editar se conserva la del banner).
 * @param quitarImagenMovil true = se borra la foto de celular y la tienda vuelve a usar la foto completa.
 */
public record GuardarBannerPeticionDTO(
        String ubicacion,
        String titulo,
        String subtitulo,
        @JsonProperty("texto_boton") String textoBoton,
        String enlace,
        Boolean activo,
        @JsonProperty("quitar_imagen_movil") Boolean quitarImagenMovil) {

    /** Petición sin cambios en la foto de celular. */
    public GuardarBannerPeticionDTO(String ubicacion, String titulo, String subtitulo, String textoBoton, String enlace, Boolean activo) {
        this(ubicacion, titulo, subtitulo, textoBoton, enlace, activo, null);
    }
}
