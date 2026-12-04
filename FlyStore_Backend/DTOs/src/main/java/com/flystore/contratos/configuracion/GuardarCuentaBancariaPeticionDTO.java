package com.flystore.contratos.configuracion;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Configuración · Cuerpo de POST /api/admin/configuracion/cuentas-bancarias y PUT …/{id}.
 * Negocio valida los datos (CLABE de 18 dígitos con dígito verificador).
 *
 * @param banco  vacío para tomarlo de los 3 primeros dígitos de la CLABE.
 * @param activa true la deja como la única activa; null al crear la activa solo si no hay otra.
 */
public record GuardarCuentaBancariaPeticionDTO(
        String banco,
        String titular,
        @JsonProperty("numero_cuenta") String numeroCuenta,
        String clabe,
        Boolean activa) {}
