package com.flystore.contratos.administrarusuarios;

import com.flystore.contratos.administrarpedidos.PedidoResumenDTO;
import java.util.List;

/** Administrar clientes · Detalle de un cliente: sus datos, direcciones e historial de pedidos (más reciente primero). */
public record ClienteDetalleAdminDTO(
        ClienteAdminDTO cliente,
        List<DireccionClienteDTO> direcciones,
        List<PedidoResumenDTO> pedidos) {}
