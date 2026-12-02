package com.flystore.contratos.administrardescuentos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.flystore.contratos.catalogo.ProductoReferenciaDTO;
import java.math.BigDecimal;
import java.util.List;

/**
 * Administrar códigos de descuento · Código con su descuento fijo por pieza y los productos donde aplica.
 *
 * @param fechaInicio  ISO (AAAA-MM-DD); null = desde su creación.
 * @param fechaFin     ISO (AAAA-MM-DD); null = sin vencimiento.
 * @param limiteUsos   null = sin límite.
 * @param vigencia     VIGENTE, PROGRAMADO (aún no empieza), VENCIDO, AGOTADO (llegó a su límite) o INACTIVO.
 */
public record CodigoDescuentoAdminDTO(
        Long id,
        String codigo,
        @JsonProperty("monto_por_pieza") BigDecimal montoPorPieza,
        @JsonProperty("fecha_inicio") String fechaInicio,
        @JsonProperty("fecha_fin") String fechaFin,
        @JsonProperty("limite_usos") Integer limiteUsos,
        @JsonProperty("usos_actuales") int usosActuales,
        boolean activo,
        @JsonProperty("fecha_creacion") String fechaCreacion,
        String vigencia,
        List<ProductoReferenciaDTO> productos) {}
