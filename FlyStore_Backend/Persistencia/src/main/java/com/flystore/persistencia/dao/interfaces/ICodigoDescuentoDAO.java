package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.CodigoDescuento;
import com.flystore.persistencia.entidades.Producto;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Consultas de CodigoDescuento. */
public interface ICodigoDescuentoDAO {

    /** Código por su texto, sin distinguir mayúsculas ni espacios exteriores. */
    Optional<CodigoDescuento> obtenerPorCodigo(String codigo);

    /** Código con bloqueo de escritura, para contar sus usos sin carreras. */
    Optional<CodigoDescuento> bloquearPorId(Long id);

    /** IDs de los productos a los que se puede aplicar el código. */
    List<Long> obtenerIdsProductosAplicables(Long codigoDescuentoId);

    // ===== Administrar códigos de descuento =====

    /** Todos los códigos, del más reciente al más antiguo. */
    List<CodigoDescuento> obtenerTodos();

    Optional<CodigoDescuento> obtenerPorId(Long id);

    /** ¿Otro código ya usa ese texto? Sin distinguir mayúsculas ni espacios exteriores. */
    boolean existeOtroConCodigo(String codigo, Long excluirId);

    /** Alta (sin id) o cambios de un código. */
    CodigoDescuento guardar(CodigoDescuento codigo);

    /** Cambia los productos ligados al código por estos (los ids que no existen se ignoran). @return cuántos quedaron. */
    int reemplazarProductos(CodigoDescuento codigo, Collection<Long> idsProducto);

    /** Productos ligados a cada código, ordenados por nombre. */
    Map<Long, List<Producto>> obtenerProductosPorCodigo(Collection<Long> codigoIds);
}
