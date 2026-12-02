package com.flystore.contratos.administrardescuentos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * Administrar códigos de descuento · Body de POST /api/admin/codigos-descuento y PUT /api/admin/codigos-descuento/{id}.
 * El descuento es un monto fijo por pieza de los productos elegidos (en el carrito nunca supera el precio de la pieza).
 *
 * @param fechaInicio AAAA-MM-DD u omitido (desde hoy).
 * @param fechaFin    AAAA-MM-DD u omitido (sin vencimiento).
 * @param limiteUsos  omitido = sin límite.
 */
public record GuardarCodigoDescuentoPeticionDTO(
        @NotBlank(message = "Escribe el código") @Size(max = 30, message = "El código es demasiado largo") String codigo,
        @NotNull(message = "Escribe el descuento por pieza") @JsonProperty("monto_por_pieza") BigDecimal montoPorPieza,
        @JsonProperty("fecha_inicio") String fechaInicio,
        @JsonProperty("fecha_fin") String fechaFin,
        @JsonProperty("limite_usos") Integer limiteUsos,
        Boolean activo,
        @NotEmpty(message = "Elige al menos un producto") @Size(max = 100, message = "Elige máximo 100 productos") List<Long> productos) {}
