package com.flystore.contratos.administrarusuarios;

import jakarta.validation.constraints.NotNull;

/**
 * Body de PATCH /api/admin/clientes/{id}/estado y /api/admin/empleados/{id}/estado.
 * {@code activo = false} desactiva la cuenta: no puede iniciar sesión; sus datos y pedidos se conservan.
 */
public record CambiarEstadoCuentaPeticionDTO(
        @NotNull(message = "Indica si la cuenta queda activa") Boolean activo) {}
