package com.flystore.modulos.autenticacion.presentacion;

import com.flystore.contratos.administrarusuarios.CambiarEstadoCuentaPeticionDTO;
import com.flystore.contratos.administrarusuarios.CambiarTipoClientePeticionDTO;
import com.flystore.contratos.administrarusuarios.ClienteAdminDTO;
import com.flystore.contratos.administrarusuarios.ClienteDetalleAdminDTO;
import com.flystore.contratos.administrarusuarios.PaginaClientesDTO;
import com.flystore.modulos.autenticacion.aplicacion.IClienteBO;
import com.flystore.modulos.gestionarventa.aplicacion.IPedidoVentaBO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Administrar clientes (panel). ADMIN y EMPLEADO pueden consultar a los compradores, cambiar su tipo
 * de cliente y desactivar o reactivar su cuenta. Los datos personales los edita solo el cliente.
 */
@RestController
@RequestMapping("/api/admin/clientes")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class AdministrarClientesController {

    private final IClienteBO clienteBO;
    private final IPedidoVentaBO pedidoVentaBO;

    public AdministrarClientesController(IClienteBO clienteBO, IPedidoVentaBO pedidoVentaBO) {
        this.clienteBO = clienteBO;
        this.pedidoVentaBO = pedidoVentaBO;
    }

    /** Lista de 20 en 20 con filtros opcionales: texto (nombre, correo o teléfono), tipo y estado (ACTIVO/INACTIVO). */
    @GetMapping
    public ResponseEntity<PaginaClientesDTO> buscarClientes(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "1") int pagina) {
        return ResponseEntity.ok(clienteBO.buscarClientes(texto, tipo, estado, pagina));
    }

    /** Cliente con sus direcciones de entrega y sus pedidos registrados. */
    @GetMapping("/{idCliente}")
    public ResponseEntity<ClienteDetalleAdminDTO> obtenerCliente(@PathVariable Long idCliente) {
        var cliente = clienteBO.obtenerClienteAdmin(idCliente);
        return ResponseEntity.ok(new ClienteDetalleAdminDTO(cliente, clienteBO.obtenerDirecciones(idCliente),
                pedidoVentaBO.listarPedidosDeCliente(idCliente)));
    }

    @PatchMapping("/{idCliente}/tipo")
    public ResponseEntity<ClienteAdminDTO> cambiarTipo(@PathVariable Long idCliente,
            @Valid @RequestBody CambiarTipoClientePeticionDTO peticion) {
        return ResponseEntity.ok(clienteBO.cambiarTipoCliente(idCliente, peticion.tipo()));
    }

    @PatchMapping("/{idCliente}/estado")
    public ResponseEntity<ClienteAdminDTO> cambiarEstado(@PathVariable Long idCliente,
            @Valid @RequestBody CambiarEstadoCuentaPeticionDTO peticion) {
        return ResponseEntity.ok(clienteBO.cambiarEstadoCliente(idCliente, peticion.activo()));
    }
}
