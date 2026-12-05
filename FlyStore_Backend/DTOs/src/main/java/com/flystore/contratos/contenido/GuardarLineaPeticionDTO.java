package com.flystore.contratos.contenido;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Contenido del sitio · Parte «linea» (JSON) de PUT /api/admin/contenido/lineas/{idCategoria}.
 * La foto nueva viaja en la parte «imagen» y la de celular en «imagen_movil» (JPG, PNG o WEBP de hasta 5 MB).
 *
 * @param titulo            hasta 40 caracteres; vacío = nombre de siempre.
 * @param descripcion       hasta 100 caracteres; vacío = sin descripción.
 * @param quitarImagen      true = la tarjeta vuelve a la imagen de siempre de la tienda.
 * @param quitarImagenMovil true = en celular se usa la imagen completa.
 */
public record GuardarLineaPeticionDTO(
        String titulo,
        String descripcion,
        @JsonProperty("quitar_imagen") Boolean quitarImagen,
        @JsonProperty("quitar_imagen_movil") Boolean quitarImagenMovil) {}
