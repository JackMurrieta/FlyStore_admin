package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.GuardarLineaPeticionDTO;
import com.flystore.contratos.contenido.LineaInicioDTO;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import java.util.List;

/**
 * Contenido del sitio · Tarjetas de las líneas (categorías) en el inicio: imagen, foto de celular,
 * título y descripción. La imagen vive en categoria.logo_url; lo demás en contenido_sitio.
 */
public interface ILineaInicioBO {

    /** Todas las categorías con lo que el personal configuró de su tarjeta. */
    List<LineaInicioDTO> listarLineas();

    /**
     * Cambia los textos y, si llegan, las fotos de la tarjeta de una línea. Con quitar_imagen o
     * quitar_imagen_movil se borra esa foto y la tienda vuelve a su imagen de siempre.
     */
    LineaInicioDTO editarLinea(Long idCategoria, GuardarLineaPeticionDTO peticion, ArchivoImagen imagen, ArchivoImagen imagenMovil);
}
