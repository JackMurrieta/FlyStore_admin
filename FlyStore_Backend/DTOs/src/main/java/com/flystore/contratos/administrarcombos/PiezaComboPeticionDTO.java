package com.flystore.contratos.administrarcombos;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Combos · Pieza a incluir: variante exacta y cuántas lleva el combo. */
public record PiezaComboPeticionDTO(
        @JsonProperty("variante_producto_id") Long varianteProductoId,
        Integer cantidad) {}
