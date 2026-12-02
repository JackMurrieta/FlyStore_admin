package com.flystore.modulos.autenticacion.aplicacion.modelo;

import java.time.OffsetDateTime;

/**
 * Estado de una cuenta en el proveedor de autenticación (panel de empleados).
 *
 * @param ultimoAcceso último inicio de sesión; null si nunca ha entrado.
 * @param confirmada   true si ya aceptó la invitación o confirmó su correo.
 */
public record EstadoAcceso(OffsetDateTime ultimoAcceso, boolean confirmada) {}
