package com.flystore.contratos.administrarcombos;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Administrar combos · Parte «combo» (JSON) de POST /api/admin/combos y PUT /api/admin/combos/{id};
 * la imagen va en la parte opcional «imagen». Negocio valida los datos.
 *
 * @param activo       null al crear = activo; al editar, null conserva el valor.
 * @param fechaInicio  opcional; sin fechas el combo no vence.
 * @param quitarImagen true para quitar la imagen actual (la tienda usa las fotos de sus piezas).
 */
public record GuardarComboPeticionDTO(
        String nombre,
        String descripcion,
        BigDecimal precio,
        @JsonProperty("fecha_inicio") LocalDate fechaInicio,
        @JsonProperty("fecha_fin") LocalDate fechaFin,
        Boolean activo,
        @JsonProperty("quitar_imagen") Boolean quitarImagen,
        List<PiezaComboPeticionDTO> piezas) {}
