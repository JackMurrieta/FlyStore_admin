package com.flystore.contratos.contenido;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Contenido del sitio · Slide del carrusel (ubicacion CARRUSEL) o tarjeta promocional (PROMOCION).
 *
 * @param enlace    ruta de la tienda (/categoria/caps) o URL https; null = la tarjeta no lleva a ningún lado.
 * @param imagenUrl foto del slide; las tarjetas promocionales no llevan.
 * @param imagenMovilUrl foto opcional para celular (menos de 768 px); null = la tienda usa imagenUrl completa.
 */
public record BannerDTO(
        Long id,
        String ubicacion,
        String titulo,
        String subtitulo,
        @JsonProperty("texto_boton") String textoBoton,
        String enlace,
        @JsonProperty("imagen_url") String imagenUrl,
        @JsonProperty("imagen_movil_url") String imagenMovilUrl,
        int orden,
        boolean activo) {}
