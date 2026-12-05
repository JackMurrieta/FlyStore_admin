package com.flystore.contratos.administrarpedidos;

/** CU-04 · Pieza de un combo en el pedido: lo que el personal debe preparar (cantidad total). */
public record PiezaLineaPedidoDTO(String producto, String talla, int cantidad) {}
