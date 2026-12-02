package com.flystore.contratos.perfil;

import jakarta.validation.constraints.NotBlank;
import com.flystore.contratos.autenticacion.ReglasContrasena;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Nueva contraseña después de abrir el enlace «Restablecer contraseña» del correo. */
public record RestablecerContrasenaPeticionDTO(
        @NotBlank(message = "Escribe la nueva contraseña")
        @Size(min = ReglasContrasena.MINIMO, max = ReglasContrasena.MAXIMO, message = ReglasContrasena.MENSAJE_LARGO)
        @Pattern(regexp = ReglasContrasena.CARACTERES, message = ReglasContrasena.MENSAJE_CARACTERES) String nueva) {}
