package com.flystore.contratos.gestionarventa;

import java.util.List;

/**
 * Combo dentro de una línea del pedido.
 *
 * @param comboId    combo del que salió la línea (para cambiar su cantidad en el carrito).
 * @param disponible false si el combo se desactivó o venció: el carrito no se puede finalizar con él.
 */
public record ComboEnPedidoDTO(
        Long comboId,
        String nombre,
        boolean disponible,
        List<PiezaEnPedidoDTO> piezas) {}
