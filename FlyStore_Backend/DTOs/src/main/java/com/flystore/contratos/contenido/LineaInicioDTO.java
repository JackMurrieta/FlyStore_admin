package com.flystore.contratos.contenido;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Contenido del sitio · Tarjeta de una línea (categoría) en el inicio: Gorras, Perfumes, Tenis, Ropa.
 * La imagen se guarda en categoria.logo_url; título, descripción y foto de celular en contenido_sitio.
 *
 * @param clave          nombre de la categoría en minúsculas (caps, essence, shoes, clothes).
 * @param titulo         "" = la tienda muestra su nombre de siempre.
 * @param descripcion    línea corta debajo del título; "" = sin descripción.
 * @param imagenUrl      null = la tienda usa su imagen de siempre.
 * @param imagenMovilUrl foto para celular (menos de 768 px); null = se usa imagenUrl completa.
 */
public record LineaInicioDTO(
        Long id,
        String clave,
        String nombre,
        String titulo,
        String descripcion,
        @JsonProperty("imagen_url") String imagenUrl,
        @JsonProperty("imagen_movil_url") String imagenMovilUrl) {}
