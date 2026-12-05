package com.flystore.contratos.contenido;

import java.util.List;
import java.util.Map;

/**
 * Contenido del sitio · Respuesta pública de GET /api/contenido/inicio: slides activos del carrusel,
 * tarjetas promocionales, filas de productos con al menos un producto visible, textos y las tarjetas
 * de las líneas (imagen y textos que edita el personal; vacío = la tienda usa los suyos).
 */
public record ContenidoInicioDTO(
        List<BannerDTO> carrusel,
        List<BannerDTO> promociones,
        List<SeccionProductosDTO> secciones,
        Map<String, String> textos,
        List<LineaInicioDTO> lineas) {}
