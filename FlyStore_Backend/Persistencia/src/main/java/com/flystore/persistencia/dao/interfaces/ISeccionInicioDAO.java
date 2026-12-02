package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.Producto;
import com.flystore.persistencia.entidades.SeccionInicio;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Filas de productos del inicio y los productos elegidos para cada una. */
public interface ISeccionInicioDAO {

    /** Todas las filas en su orden, activas o no. */
    List<SeccionInicio> obtenerTodas();

    /** Solo las activas, en su orden (lo que ve la tienda). */
    List<SeccionInicio> obtenerActivas();

    Optional<SeccionInicio> obtenerPorId(Long id);

    /** Alta (sin id) o cambios. */
    SeccionInicio guardar(SeccionInicio seccion);

    /** Borra la fila y sus productos elegidos (los productos del catálogo no se tocan). */
    void eliminar(SeccionInicio seccion);

    /** Cambia los productos de la fila por estos, en este orden (los ids que no existen se ignoran). @return cuántos quedaron. */
    int reemplazarProductos(SeccionInicio seccion, List<Long> idsProducto);

    /** Productos de cada fila en el orden elegido. */
    Map<Long, List<Producto>> obtenerProductosPorSeccion(Collection<Long> seccionIds);
}
