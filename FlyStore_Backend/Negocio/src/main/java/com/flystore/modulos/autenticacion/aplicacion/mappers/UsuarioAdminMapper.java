package com.flystore.modulos.autenticacion.aplicacion.mappers;

import com.flystore.contratos.administrarusuarios.ClienteAdminDTO;
import com.flystore.contratos.administrarusuarios.DireccionClienteDTO;
import com.flystore.contratos.administrarusuarios.EmpleadoAdminDTO;
import com.flystore.modulos.autenticacion.aplicacion.modelo.EstadoAcceso;
import com.flystore.persistencia.entidades.Cliente;
import com.flystore.persistencia.entidades.DatosEntrega;
import com.flystore.persistencia.entidades.Empleado;
import java.time.LocalDate;
import java.util.Objects;

/** Administrar clientes y empleados · Entidades → DTOs del panel. */
public final class UsuarioAdminMapper {

    private UsuarioAdminMapper() {}

    public static ClienteAdminDTO aClienteAdminDTO(Cliente cliente, long pedidos) {
        return new ClienteAdminDTO(cliente.getId(), cliente.getNombre(), cliente.getApellidos(), cliente.getEmail(),
                cliente.getTelefono(), cliente.getTipoCliente() == null ? "BASE" : cliente.getTipoCliente().name(),
                activa(cliente.getActivo()), fecha(cliente.getFechaRegistro()), pedidos);
    }

    public static DireccionClienteDTO aDireccionDTO(DatosEntrega datos, DatosEntrega predeterminada) {
        boolean esPredeterminada = predeterminada != null && Objects.equals(predeterminada.getId(), datos.getId());
        return new DireccionClienteDTO(datos.getId(), datos.getNombreCompleto(), datos.getTelefono(), datos.getDireccion(),
                datos.getCiudad(), datos.getEstado(), datos.getReferencias(), esPredeterminada);
    }

    /** @param acceso estado de la cuenta en Supabase; null si no se pudo consultar. */
    public static EmpleadoAdminDTO aEmpleadoAdminDTO(Empleado empleado, EstadoAcceso acceso) {
        return new EmpleadoAdminDTO(empleado.getId(), empleado.getNombre(), empleado.getApellidos(), empleado.getEmail(),
                empleado.getTelefono(), activa(empleado.getActivo()), fecha(empleado.getFechaContratacion()),
                acceso == null || acceso.ultimoAcceso() == null ? null : acceso.ultimoAcceso().toString(),
                acceso != null && !acceso.confirmada());
    }

    /** Las cuentas sin valor en «activo» se consideran activas. */
    public static boolean activa(Boolean activo) {
        return !Boolean.FALSE.equals(activo);
    }

    private static String fecha(LocalDate fecha) {
        return fecha == null ? null : fecha.toString();
    }
}
