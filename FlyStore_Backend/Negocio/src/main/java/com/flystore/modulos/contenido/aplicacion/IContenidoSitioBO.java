package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.TextosSitioDTO;
import java.util.Map;

/**
 * Contenido del sitio · Textos editables por clave: títulos del inicio, descripción de la tienda y
 * datos de contacto del pie de página. Una clave sin texto se oculta en la tienda.
 */
public interface IContenidoSitioBO {

    /** Todas las claves conocidas con su texto ("" si no tiene). */
    TextosSitioDTO obtenerTextos();

    /** Cambia solo las claves que vienen; las demás se conservan. Una clave desconocida es un error. */
    TextosSitioDTO guardarTextos(TextosSitioDTO textos);

    /**
     * Valores guardados cuya clave empieza con el prefijo (p. ej. «linea.»), para otros contenidos del
     * sitio que viven en contenido_sitio pero no son textos sueltos (las tarjetas de las líneas).
     */
    Map<String, String> obtenerValores(String prefijo);

    /** Alta o cambio de un valor ya validado por quien llama; null o "" lo deja vacío. */
    void guardarValor(String clave, String valor);
}
