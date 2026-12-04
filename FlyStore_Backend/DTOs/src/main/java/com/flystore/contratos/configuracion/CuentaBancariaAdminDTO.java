package com.flystore.contratos.configuracion;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Configuración · Cuenta bancaria de la tienda para pagos por transferencia.
 *
 * @param activa la que ve el cliente en el checkout; solo hay una activa a la vez.
 */
public record CuentaBancariaAdminDTO(
        Long id,
        String banco,
        String titular,
        @JsonProperty("numero_cuenta") String numeroCuenta,
        String clabe,
        boolean activa) {}
