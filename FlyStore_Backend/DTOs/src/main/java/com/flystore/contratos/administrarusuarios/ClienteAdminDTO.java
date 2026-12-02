package com.flystore.contratos.administrarusuarios;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Administrar clientes · Renglón de la lista de clientes del panel.
 *
 * @param tipoCliente   BASE, MAYOREO, DISTRIBUIDOR, EMPRENDEDOR o SOCIO_COMERCIAL.
 * @param fechaRegistro fecha ISO (AAAA-MM-DD); null si no se registró.
 * @param pedidos       pedidos registrados (sin contar el carrito).
 */
public record ClienteAdminDTO(
        Long id,
        String nombre,
        String apellidos,
        String correo,
        String telefono,
        @JsonProperty("tipo_cliente") String tipoCliente,
        boolean activo,
        @JsonProperty("fecha_registro") String fechaRegistro,
        long pedidos) {}
