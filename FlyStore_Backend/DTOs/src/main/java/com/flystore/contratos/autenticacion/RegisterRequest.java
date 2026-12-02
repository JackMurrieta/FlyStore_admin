package com.flystore.contratos.autenticacion;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO record para solicitud de registro de cliente
 * El frontend solo debe conocer tipos de cliente, no tipos de usuario internos
 */
public record RegisterRequest(
        @JsonProperty("nombre")
        @NotBlank(message = "El nombre es requerido")
        String nombre,

        @JsonProperty("apellidos")
        @NotBlank(message = "Los apellidos son requeridos")
        String apellidos,

        @JsonProperty("email")
        @NotBlank(message = "El email es requerido")
        @Email(message = "Debe ser un email válido")
        String email,

        @JsonProperty("password")
        @NotBlank(message = "La contraseña es requerida")
        @Size(min = ReglasContrasena.MINIMO, max = ReglasContrasena.MAXIMO, message = ReglasContrasena.MENSAJE_LARGO)
        @Pattern(regexp = ReglasContrasena.CARACTERES, message = ReglasContrasena.MENSAJE_CARACTERES)
        String password,

        @JsonProperty("telefono")
        String telefono,

        @JsonProperty("tipo_cliente")
        String tipoCliente
) {
    /**
     * Constructor con valor por defecto para tipo_cliente
     */
    public RegisterRequest {
        // Si no se especifica tipo_cliente, usar BASE por defecto
        if (tipoCliente == null || tipoCliente.isBlank()) {
            tipoCliente = "BASE";
        }
    }
}
