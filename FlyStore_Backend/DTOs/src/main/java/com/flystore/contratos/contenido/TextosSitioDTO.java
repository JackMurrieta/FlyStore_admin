package com.flystore.contratos.contenido;

import java.util.Map;

/**
 * Contenido del sitio · Textos por clave: inicio.lineas.titulo, inicio.lineas.subtitulo, tienda.descripcion,
 * contacto.correo, contacto.whatsapp (lada de país + número, sin «+») y contacto.ciudad.
 * Es la respuesta de GET /api/contenido/sitio y el body de PUT /api/admin/contenido/textos.
 */
public record TextosSitioDTO(Map<String, String> textos) {}
