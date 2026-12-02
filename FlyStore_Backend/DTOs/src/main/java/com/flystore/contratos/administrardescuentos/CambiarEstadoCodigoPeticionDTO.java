package com.flystore.contratos.administrardescuentos;

import jakarta.validation.constraints.NotNull;

/**
 * Body de PATCH /api/admin/codigos-descuento/{id}/estado. {@code activo = false} impide canjear el código;
 * los pedidos que ya lo usaron conservan su descuento.
 */
public record CambiarEstadoCodigoPeticionDTO(
        @NotNull(message = "Indica si el código queda activo") Boolean activo) {}
