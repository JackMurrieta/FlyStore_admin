package com.flystore.contratos.administrarusuarios;

import jakarta.validation.constraints.NotBlank;

/** Administrar clientes · Body de PATCH /api/admin/clientes/{id}/tipo. */
public record CambiarTipoClientePeticionDTO(
        @NotBlank(message = "Elige el tipo de cliente") String tipo) {}
