package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
public interface ISubcategoriaDAO {
    List<Subcategoria> obtenerTodas();

    // ===== Administrar subcategorías =====

    Optional<Subcategoria> obtenerPorId(Long id);

    /** ¿Otra subcategoría de la misma línea ya se llama así? Sin distinguir mayúsculas ni espacios exteriores. */
    boolean existeOtraConNombre(String nombre, Long idCategoria, Long excluirId);

    /** Alta (sin id) o cambios de una subcategoría. */
    Subcategoria guardar(Subcategoria subcategoria);

    /** Productos de cada subcategoría, con cualquier estado. */
    Map<Long, Long> contarProductosPorSubcategoria();

    /** Borra la subcategoría; el BO solo lo permite si no tiene productos. */
    void eliminar(Subcategoria subcategoria);
}
