package com.flystore.contratos.administrarusuarios;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Administrar empleados · Cuenta de un empleado.
 *
 * @param fechaContratacion   fecha ISO (AAAA-MM-DD) del alta.
 * @param ultimoAcceso        último inicio de sesión (ISO-8601 con zona); null si nunca entró o no se pudo consultar.
 * @param invitacionPendiente true si todavía no acepta la invitación (no ha creado su contraseña).
 */
public record EmpleadoAdminDTO(
        Long id,
        String nombre,
        String apellidos,
        String correo,
        String telefono,
        boolean activo,
        @JsonProperty("fecha_contratacion") String fechaContratacion,
        @JsonProperty("ultimo_acceso") String ultimoAcceso,
        @JsonProperty("invitacion_pendiente") boolean invitacionPendiente) {}
