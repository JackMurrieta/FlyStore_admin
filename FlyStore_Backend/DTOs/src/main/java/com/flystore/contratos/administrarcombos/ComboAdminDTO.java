package com.flystore.contratos.administrarcombos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Administrar combos · Combo armado por el personal con sus piezas.
 *
 * @param precioRegular suma de los precios BASE de sus piezas (cantidad incluida).
 * @param vigencia      VIGENTE, PROGRAMADO o VENCIDO según las fechas (sin fechas: VIGENTE).
 * @param pedidos       pedidos registrados que lo incluyen; con pedidos no se borra, se desactiva.
 * @param enVenta       activo, vigente y con todas sus piezas a la venta: lo ve el cliente.
 */
public record ComboAdminDTO(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        @JsonProperty("precio_regular") BigDecimal precioRegular,
        @JsonProperty("imagen_url") String imagenUrl,
        boolean activo,
        @JsonProperty("fecha_inicio") LocalDate fechaInicio,
        @JsonProperty("fecha_fin") LocalDate fechaFin,
        String vigencia,
        long pedidos,
        @JsonProperty("en_venta") boolean enVenta,
        List<PiezaComboDTO> piezas) {}
