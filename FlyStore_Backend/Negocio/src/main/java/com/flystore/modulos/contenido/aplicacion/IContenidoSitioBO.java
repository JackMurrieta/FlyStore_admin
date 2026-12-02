package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.TextosSitioDTO;

/**
 * Contenido del sitio · Textos editables por clave: títulos del inicio, descripción de la tienda y
 * datos de contacto del pie de página. Una clave sin texto se oculta en la tienda.
 */
public interface IContenidoSitioBO {

    /** Todas las claves conocidas con su texto ("" si no tiene). */
    TextosSitioDTO obtenerTextos();

    /** Cambia solo las claves que vienen; las demás se conservan. Una clave desconocida es un error. */
    TextosSitioDTO guardarTextos(TextosSitioDTO textos);
}
