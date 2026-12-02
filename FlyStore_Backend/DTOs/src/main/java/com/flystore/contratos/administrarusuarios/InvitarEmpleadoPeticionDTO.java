package com.flystore.contratos.administrarusuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Administrar empleados · Body de POST /api/admin/empleados. El correo recibe una invitación para crear
 * su contraseña; no puede estar registrado en otra cuenta.
 */
public record InvitarEmpleadoPeticionDTO(
        @NotBlank(message = "Escribe el nombre") @Size(max = 80, message = "El nombre es demasiado largo") String nombre,
        @Size(max = 120, message = "Los apellidos son demasiado largos") String apellidos,
        @NotBlank(message = "Escribe el correo") @Email(message = "Revisa el correo; no es válido")
        @Size(max = 120, message = "El correo es demasiado largo") String correo,
        @Pattern(regexp = "^$|^[0-9 +()-]{10,20}$", message = "Escribe un teléfono de 10 dígitos") String telefono) {}
