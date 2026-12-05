package com.flystore.modulos.combos.aplicacion.mappers;

import com.flystore.contratos.administrarcombos.ComboAdminDTO;
import com.flystore.contratos.administrarcombos.ComboTiendaDTO;
import com.flystore.contratos.administrarcombos.PiezaComboDTO;
import com.flystore.modulos.combos.aplicacion.ReglasCombo;
import com.flystore.persistencia.entidades.DetallePedido;
import com.flystore.persistencia.entidades.DetallePedidoVarianteProducto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/** Plantilla de combo → DTO del panel o de la tienda. */
@Component
public class ComboMapper {

    public static final String SIN_TALLA = "Única";

    public ComboAdminDTO aComboAdminDTO(DetallePedido combo, long pedidos, LocalDate hoy) {
        return new ComboAdminDTO(combo.getId(), combo.getNombre(), combo.getDescripcion(), dinero(combo.getPrecioUnitario()),
                dinero(ReglasCombo.precioRegular(combo)), combo.getImagenUrl(), Boolean.TRUE.equals(combo.getActivo()),
                combo.getFechaInicio(), combo.getFechaFin(), ReglasCombo.vigencia(combo, hoy), pedidos,
                ReglasCombo.estaEnVenta(combo, hoy), piezas(combo));
    }

    public ComboTiendaDTO aComboTiendaDTO(DetallePedido combo) {
        var precio = dinero(combo.getPrecioUnitario());
        var regular = dinero(ReglasCombo.precioRegular(combo));
        return new ComboTiendaDTO(combo.getId(), combo.getNombre(), combo.getDescripcion(), precio, regular,
                regular.subtract(precio).max(BigDecimal.ZERO), ReglasCombo.imagenCombo(combo), ReglasCombo.disponibles(combo),
                piezas(combo));
    }

    public PiezaComboDTO aPiezaDTO(DetallePedidoVarianteProducto pieza) {
        var variante = pieza.getVarianteProducto();
        var producto = variante.getProducto();
        var talla = variante.getTalla();
        return new PiezaComboDTO(variante.getId(), producto.getId(), producto.getClave(), producto.getNombre(),
                producto.getMarca() == null ? null : producto.getMarca().getNombre(),
                variante.getColor() == null ? null : variante.getColor().getNombreColor(),
                talla == null || talla.getTipoTalla() == null ? "Talla" : talla.getTipoTalla().getNombre(),
                talla == null ? SIN_TALLA : talla.getEtiqueta(),
                ReglasCombo.imagen(variante), ReglasCombo.cantidad(pieza),
                variante.getStock() == null ? 0 : variante.getStock(), ReglasCombo.piezaEnVenta(pieza),
                dinero(ReglasCombo.precioBase(producto)));
    }

    private List<PiezaComboDTO> piezas(DetallePedido combo) {
        return ReglasCombo.piezas(combo).stream()
                .sorted(Comparator.comparing((DetallePedidoVarianteProducto p) -> p.getVarianteProducto().getProducto().getNombre(),
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)).thenComparing(p -> p.getVarianteProducto().getId()))
                .map(this::aPiezaDTO).toList();
    }

    private static BigDecimal dinero(BigDecimal valor) {
        return (valor == null ? BigDecimal.ZERO : valor).setScale(2, RoundingMode.HALF_UP);
    }
}
