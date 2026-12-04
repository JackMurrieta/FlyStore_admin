package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.DatoBancario;
import java.util.List;
import java.util.Optional;

/** Consultas de los datos bancarios del administrador. */
public interface IDatoBancarioDAO {

    /** Cuenta activa para recibir transferencias; si hay varias, la de menor id. */
    Optional<DatoBancario> obtenerDatoBancarioActivo();

    // ===== Configuración (ADMIN) =====

    List<DatoBancario> obtenerTodos();

    Optional<DatoBancario> obtenerPorId(Long id);

    /** ¿Otra cuenta ya tiene esa CLABE? */
    boolean existeOtraConClabe(String clabe, Long excluirId);

    /** Alta (sin id) o cambios de una cuenta. */
    DatoBancario guardar(DatoBancario cuenta);

    /** Deja inactivas todas las cuentas menos la indicada. */
    void desactivarOtras(Long idActiva);

    void eliminar(DatoBancario cuenta);
}
