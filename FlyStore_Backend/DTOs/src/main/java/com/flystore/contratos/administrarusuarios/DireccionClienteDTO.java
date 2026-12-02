package com.flystore.contratos.administrarusuarios;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Administrar clientes · Dirección de entrega guardada por el cliente. */
public record DireccionClienteDTO(
        Long id,
        @JsonProperty("nombre_completo") String nombreCompleto,
        String telefono,
        String direccion,
        String ciudad,
        String estado,
        String referencias,
        boolean predeterminada) {}
