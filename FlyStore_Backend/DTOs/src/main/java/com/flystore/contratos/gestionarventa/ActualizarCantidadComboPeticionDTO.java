package com.flystore.contratos.gestionarventa;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Cambiar cuántos combos hay en el pedido en curso; 0 lo quita. */
public record ActualizarCantidadComboPeticionDTO(
        @NotNull(message = "Elige un combo") @Positive Long comboId,
        @NotNull(message = "Indica la cantidad") @Min(value = 0, message = "La cantidad no puede ser negativa")
        @Max(value = 999, message = "Cantidad demasiado grande") Integer cantidad) {}
