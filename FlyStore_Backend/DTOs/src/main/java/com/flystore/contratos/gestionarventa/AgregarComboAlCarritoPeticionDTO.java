package com.flystore.contratos.gestionarventa;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Agregar un combo al pedido en curso (o sumar combos si ya está). */
public record AgregarComboAlCarritoPeticionDTO(
        @NotNull(message = "Elige un combo") @Positive Long comboId,
        @NotNull(message = "Indica la cantidad") @Min(value = 1, message = "La cantidad debe ser al menos 1")
        @Max(value = 999, message = "Cantidad demasiado grande") Integer cantidad) {}
