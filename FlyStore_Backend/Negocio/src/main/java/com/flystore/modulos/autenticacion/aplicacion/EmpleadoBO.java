package com.flystore.modulos.autenticacion.aplicacion;

import com.flystore.contratos.administrarusuarios.EmpleadoAdminDTO;
import com.flystore.contratos.administrarusuarios.InvitarEmpleadoPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.autenticacion.aplicacion.mappers.UsuarioAdminMapper;
import com.flystore.modulos.autenticacion.aplicacion.modelo.EstadoAcceso;
import com.flystore.modulos.autenticacion.aplicacion.puertos.IProveedorAutenticacion;
import com.flystore.persistencia.dao.interfaces.IEmpleadoDAO;
import com.flystore.persistencia.entidades.Empleado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Business Object para Empleado
 * Implementa lógica de negocio relacionada con empleados
 *
 * SOLID: SRP - Responsable únicamente de operaciones de negocio de empleados
 * SOLID: DIP - Depende de abstracción IEmpleadoDAO
 */
@Service
@Transactional(readOnly = true)
public class EmpleadoBO implements IEmpleadoBO {

    private static final Logger logger = LoggerFactory.getLogger(EmpleadoBO.class);
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final IEmpleadoDAO empleadoDAO;
    private final IProveedorAutenticacion proveedorAutenticacion;
    private final Clock reloj;

    public EmpleadoBO(IEmpleadoDAO empleadoDAO, IProveedorAutenticacion proveedorAutenticacion, Clock reloj) {
        this.empleadoDAO = empleadoDAO;
        this.proveedorAutenticacion = proveedorAutenticacion;
        this.reloj = reloj;
    }

    @Override
    public Optional<Empleado> findByAuthId(UUID authId) {
        return empleadoDAO.findByAuthId(authId);
    }

    // ===== Administrar empleados =====

    @Override
    public List<EmpleadoAdminDTO> listarEmpleados() {
        var empleados = empleadoDAO.obtenerTodos();
        var accesos = proveedorAutenticacion.consultarAccesos(
                empleados.stream().map(Empleado::getAuthId).filter(Objects::nonNull).toList());
        return empleados.stream().map(e -> UsuarioAdminMapper.aEmpleadoAdminDTO(e, accesos.get(e.getAuthId()))).toList();
    }

    @Override
    @Transactional
    public EmpleadoAdminDTO invitarEmpleado(InvitarEmpleadoPeticionDTO peticion) {
        if (peticion == null) throw invalido("Escribe los datos del empleado");
        var nombre = obligatorio(peticion.nombre(), "Escribe el nombre", 80);
        var apellidos = opcional(peticion.apellidos(), 120, "Los apellidos son demasiado largos");
        var correo = obligatorio(peticion.correo(), "Escribe el correo", 120).toLowerCase(Locale.ROOT);
        if (!CORREO.matcher(correo).matches()) throw invalido("Revisa el correo; no es válido");
        var telefono = telefono(peticion.telefono());
        if (empleadoDAO.existeUsuarioConCorreo(correo))
            throw new NegocioException(TipoError.RECURSO_YA_EXISTE,
                    "Ese correo ya tiene una cuenta en FlyStore. Usa otro correo para el empleado.");

        UUID authId = proveedorAutenticacion.invitarUsuario(correo,
                Map.of("nombre", nombre, "apellidos", apellidos == null ? "" : apellidos, "rol", "EMPLEADO"));
        try {
            var empleado = new Empleado();
            empleado.setAuthId(authId);
            empleado.setNombre(nombre);
            empleado.setApellidos(apellidos);
            empleado.setEmail(correo);
            empleado.setTelefono(telefono);
            empleado.setActivo(true);
            empleado.setFechaRegistro(LocalDate.now(reloj));
            empleado.setFechaContratacion(LocalDate.now(reloj));
            var guardado = empleadoDAO.save(empleado);
            retirarCuentaSiSeRevierte(authId);
            return UsuarioAdminMapper.aEmpleadoAdminDTO(guardado, new EstadoAcceso(null, false));
        } catch (RuntimeException e) {
            // Sin empleado en la base, la cuenta invitada no debe quedar huérfana.
            retirarCuenta(authId);
            throw e;
        }
    }

    @Override
    @Transactional
    public EmpleadoAdminDTO cambiarEstadoEmpleado(Long empleadoId, boolean activo) {
        var empleado = empleadoDAO.obtenerPorId(empleadoId)
                .orElseThrow(() -> new NegocioException(TipoError.NO_ENCONTRADO, "Empleado no encontrado"));
        if (UsuarioAdminMapper.activa(empleado.getActivo()) != activo) {
            empleado.setActivo(activo);
            empleado = empleadoDAO.save(empleado);
            // Dentro de la transacción: si el proveedor falla, el cambio en la base se revierte.
            if (empleado.getAuthId() != null) proveedorAutenticacion.bloquearAcceso(empleado.getAuthId(), !activo);
        }
        var acceso = empleado.getAuthId() == null ? null
                : proveedorAutenticacion.consultarAccesos(List.of(empleado.getAuthId())).get(empleado.getAuthId());
        return UsuarioAdminMapper.aEmpleadoAdminDTO(empleado, acceso);
    }

    /** Si la transacción se revierte después de invitar, la cuenta del proveedor se borra. */
    private void retirarCuentaSiSeRevierte(UUID authId) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int estado) {
                if (estado == STATUS_ROLLED_BACK) retirarCuenta(authId);
            }
        });
    }

    private void retirarCuenta(UUID authId) {
        try {
            proveedorAutenticacion.eliminarUsuario(authId);
        } catch (RuntimeException e) {
            logger.error("No se pudo borrar la cuenta invitada {}; bórrala en Supabase Auth", authId);
        }
    }

    private static String obligatorio(String valor, String mensaje, int maximo) {
        if (valor == null || valor.isBlank()) throw invalido(mensaje);
        var limpio = valor.trim().replaceAll("\\s+", " ");
        if (limpio.length() > maximo) throw invalido(mensaje.replace("Escribe", "Acorta"));
        return limpio;
    }

    private static String opcional(String valor, int maximo, String mensaje) {
        if (valor == null || valor.isBlank()) return null;
        var limpio = valor.trim().replaceAll("\\s+", " ");
        if (limpio.length() > maximo) throw invalido(mensaje);
        return limpio;
    }

    /** Teléfono opcional: solo dígitos, de 10 a 15 (con o sin lada de país). */
    private static String telefono(String valor) {
        if (valor == null || valor.isBlank()) return null;
        var digitos = valor.replaceAll("\\D", "");
        if (digitos.length() < 10 || digitos.length() > 15) throw invalido("Escribe un teléfono de 10 dígitos");
        return digitos;
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }
}
