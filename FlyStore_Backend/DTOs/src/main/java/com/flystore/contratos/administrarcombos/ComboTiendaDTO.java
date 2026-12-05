package com.flystore.contratos.administrarcombos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * Tienda · Combo que el cliente puede agregar a su carrito (GET /api/contenido/combos).
 *
 * @param imagenUrl   imagen del combo; si no tiene, la de su primera pieza.
 * @param ahorro      precioRegular − precio (0 si el combo no es más barato).
 * @param disponibles combos completos que alcanzan con el stock actual (0 = agotado).
 */
public record ComboTiendaDTO(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        @JsonProperty("precio_regular") BigDecimal precioRegular,
        BigDecimal ahorro,
        @JsonProperty("imagen_url") String imagenUrl,
        int disponibles,
        List<PiezaComboDTO> piezas) {}
