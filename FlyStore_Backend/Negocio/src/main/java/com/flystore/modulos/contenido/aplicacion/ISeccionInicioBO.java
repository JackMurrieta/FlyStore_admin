package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.GuardarSeccionInicioPeticionDTO;
import com.flystore.contratos.contenido.SeccionInicioAdminDTO;
import com.flystore.contratos.contenido.SeccionProductosDTO;
import java.util.List;
import java.util.UUID;

/**
 * Contenido del sitio · Filas de productos del inicio («Productos destacados» y las que agregue el
 * personal). Los productos de cada fila se eligen a mano y se muestran en ese orden.
 */
public interface ISeccionInicioBO {

    /** Todas las filas en su orden, con sus productos elegidos (panel). */
    List<SeccionInicioAdminDTO> listarSecciones();

    /** Alta al final del inicio. */
    SeccionInicioAdminDTO crearSeccion(GuardarSeccionInicioPeticionDTO peticion);

    /** Cambia título, subtítulo, estado y productos (si vienen; la lista reemplaza a la anterior). */
    SeccionInicioAdminDTO editarSeccion(Long idSeccion, GuardarSeccionInicioPeticionDTO peticion);

    /** Borra la fila; los productos del catálogo no se tocan. */
    void eliminarSeccion(Long idSeccion);

    /** Nuevo orden: deben venir todas las filas, cada una una vez. */
    List<SeccionInicioAdminDTO> ordenarSecciones(List<Long> ids);

    /**
     * Filas activas como las ve la tienda: solo los productos que hoy se ven (publicados, con existencia y
     * de marca visible) y solo las filas que tienen al menos uno. El precio depende del tipo de cliente.
     */
    List<SeccionProductosDTO> obtenerSeccionesPublicas(UUID authId);
}
