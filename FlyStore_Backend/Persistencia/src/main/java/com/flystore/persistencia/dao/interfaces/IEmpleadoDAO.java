package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.Empleado;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interfaz DAO para Empleado
 */
public interface IEmpleadoDAO {

    Optional<Empleado> findByAuthId(UUID authId);

    Empleado save(Empleado empleado);

    // ===== Administrar empleados (solo administrador) =====

    /** Empleados ordenados por nombre. */
    List<Empleado> obtenerTodos();

    Optional<Empleado> obtenerPorId(Long id);

    /** ¿Alguna cuenta (cliente, empleado o administrador) usa ya ese correo? Sin distinguir mayúsculas. */
    boolean existeUsuarioConCorreo(String correo);
}
