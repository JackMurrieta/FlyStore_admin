package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.DetallePedido;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.flystore.persistencia.entidades.*;
import java.util.List;
import java.util.Optional;
public interface IDetallePedidoDAO {
    boolean existenVentasDeProducto(Long idProducto);

    // ===== Combos: plantillas = detalle_pedido sin pedido =====

    /** Todas las plantillas de combo con sus piezas (variante, producto, marca, color y talla). */
    List<DetallePedido> obtenerCombos();

    /** Plantilla de combo con sus piezas; vacío si no existe o si el id es una línea de pedido. */
    Optional<DetallePedido> obtenerCombo(Long id);

    /** ¿Otra plantilla ya se llama así? Sin distinguir mayúsculas ni espacios exteriores. */
    boolean existeOtroComboConNombre(String nombre, Long excluirId);

    /** Alta (sin id) o cambios de una plantilla y sus piezas. */
    DetallePedido guardarCombo(DetallePedido combo);

    /** Borra la plantilla y sus piezas; el BO solo lo permite si ningún pedido registrado la usa. */
    void eliminarCombo(DetallePedido combo);

    /** Pedidos registrados (cualquier estado menos PENDIENTE) que incluyen cada combo. */
    Map<Long, Long> contarPedidosRegistradosPorCombo();

    /** Quita el combo de los carritos (pedidos PENDIENTE). @return líneas quitadas */
    int quitarComboDeCarritos(Long idCombo);
}
