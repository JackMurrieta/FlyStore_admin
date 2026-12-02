package com.flystore.modulos.autenticacion.aplicacion;

import com.flystore.contratos.administrarusuarios.EmpleadoAdminDTO;
import com.flystore.contratos.administrarusuarios.InvitarEmpleadoPeticionDTO;
import com.flystore.persistencia.entidades.Empleado;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interfaz Business Object para Empleado
 * Expone operaciones de negocio relacionadas con empleados
 *
 * SOLID: DIP - API layer depende de esta abstracción, no de DAOs
 */
public interface IEmpleadoBO {

    /**
     * Busca un empleado por su auth_id de Supabase
     * @param authId UUID del usuario en Supabase Auth
     * @return Optional con el empleado si existe
     */
    Optional<Empleado> findByAuthId(UUID authId);

    // ===== Administrar empleados (solo el administrador) =====

    /** Empleados con su estado, último acceso e invitación pendiente. */
    List<EmpleadoAdminDTO> listarEmpleados();

    /**
     * Alta de un empleado: crea su cuenta y le envía por correo la invitación para crear su contraseña.
     * El correo no puede estar registrado en otra cuenta (cliente, empleado o administrador).
     */
    EmpleadoAdminDTO invitarEmpleado(InvitarEmpleadoPeticionDTO peticion);

    /**
     * Baja (false) o reactivación (true) de un empleado: pierde o recupera el acceso al panel y su inicio
     * de sesión queda bloqueado o desbloqueado. Su historial de pedidos atendidos se conserva.
     */
    EmpleadoAdminDTO cambiarEstadoEmpleado(Long empleadoId, boolean activo);
}
