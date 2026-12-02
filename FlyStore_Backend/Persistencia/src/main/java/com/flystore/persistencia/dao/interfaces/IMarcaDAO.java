package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
public interface IMarcaDAO {
    List<Marca> obtenerTodas();

    // ===== Administrar marcas =====

    Optional<Marca> obtenerPorId(Long id);

    /** ¿Otra marca ya se llama así? Sin distinguir mayúsculas ni espacios exteriores. */
    boolean existeOtraConNombre(String nombre, Long excluirId);

    /** Alta (sin id) o cambios de una marca. */
    Marca guardar(Marca marca);

    /** Productos de cada marca, con cualquier estado. */
    Map<Long, Long> contarProductosPorMarca();

    /** Borra la marca; el BO solo lo permite si no tiene productos. */
    void eliminar(Marca marca);
}
