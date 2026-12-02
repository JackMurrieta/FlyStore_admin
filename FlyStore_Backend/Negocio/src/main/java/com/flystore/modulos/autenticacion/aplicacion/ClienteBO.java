package com.flystore.modulos.autenticacion.aplicacion;

import com.flystore.contratos.administrarusuarios.ClienteAdminDTO;
import com.flystore.contratos.administrarusuarios.DireccionClienteDTO;
import com.flystore.contratos.administrarusuarios.PaginaClientesDTO;
import com.flystore.contratos.gestionarventa.DatosEntregaDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.autenticacion.aplicacion.mappers.UsuarioAdminMapper;
import com.flystore.modulos.autenticacion.aplicacion.puertos.IProveedorAutenticacion;
import com.flystore.modulos.gestionarventa.aplicacion.mappers.PedidoVentaMapper;
import com.flystore.persistencia.dao.interfaces.IClienteDAO;
import com.flystore.persistencia.entidades.Cliente;
import com.flystore.persistencia.entidades.DatosEntrega;
import com.flystore.persistencia.entidades.TipoCliente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Business Object para Cliente
 * Implementa lógica de negocio relacionada con clientes
 *
 * SOLID: SRP - Responsable únicamente de operaciones de negocio de clientes
 * SOLID: DIP - Depende de abstracción IClienteDAO
 */
@Service
@Transactional(readOnly = true)
public class ClienteBO implements IClienteBO {

    /** Clientes por página en el panel. */
    static final int CLIENTES_POR_PAGINA = 20;

    private final IClienteDAO clienteDAO;
    private final PedidoVentaMapper mapper;
    private final IProveedorAutenticacion proveedorAutenticacion;

    public ClienteBO(IClienteDAO clienteDAO, PedidoVentaMapper mapper) {
        this(clienteDAO, mapper, null);
    }

    @Autowired
    public ClienteBO(IClienteDAO clienteDAO, PedidoVentaMapper mapper, IProveedorAutenticacion proveedorAutenticacion) {
        this.clienteDAO = clienteDAO;
        this.mapper = mapper;
        this.proveedorAutenticacion = proveedorAutenticacion;
    }

    @Override
    public Optional<Cliente> findByAuthId(UUID authId) {
        return clienteDAO.findByAuthId(authId);
    }

    @Override
    public Optional<Cliente> obtenerPorId(Long id) {
        return clienteDAO.obtenerPorId(id);
    }

    @Override
    public Long obtenerIdCliente(UUID authId) {
        return clienteDAO.findByAuthId(authId)
                .map(Cliente::getId)
                .orElseThrow(() -> new NegocioException(TipoError.NO_ENCONTRADO, "Cliente no encontrado"));
    }

    @Override
    public DatosEntregaDTO obtenerDatosEntrega(Long clienteId) {
        var cliente = cliente(clienteId);
        if (cliente.getDireccionPredeterminada() != null)
            return mapper.aDatosEntregaDTO(cliente.getDireccionPredeterminada(), true);
        return activos(cliente).max(Comparator.comparing(DatosEntrega::getId))
                .map(d -> mapper.aDatosEntregaDTO(d, false))
                .orElseGet(() -> mapper.aDatosEntregaDTO(cliente));
    }

    @Override
    @Transactional
    public DatosEntrega registrarDatosEntrega(Long clienteId, DatosEntregaDTO datos) {
        var cliente = cliente(clienteId);
        var nuevos = mapper.aDatosEntrega(datos);
        var guardados = Optional.ofNullable(cliente.getDireccionPredeterminada())
                .filter(d -> iguales(d, nuevos))
                .or(() -> activos(cliente).filter(d -> iguales(d, nuevos)).findFirst());
        var resultado = guardados.orElseGet(() -> {
            nuevos.setCliente(cliente);
            clienteDAO.guardarDatosEntrega(nuevos);
            return nuevos;
        });
        if (datos.guardarComoPredeterminada()) cliente.setDireccionPredeterminada(resultado);
        return resultado;
    }

    @Override
    public List<Long> buscarIdsPorNombreOTelefono(String texto) {
        return clienteDAO.buscarPorNombreOTelefono(texto).stream().map(Cliente::getId).toList();
    }

    // ===== Administrar clientes =====

    @Override
    public PaginaClientesDTO buscarClientes(String texto, String tipo, String estado, int pagina) {
        if (pagina < 1 || pagina > 100_000) throw invalido("Página inválida");
        var filtroTipo = vacio(tipo) ? null : tipoCliente(tipo);
        Boolean activo = switch (vacio(estado) ? "" : estado.trim().toUpperCase(Locale.ROOT)) {
            case "" -> null;
            case "ACTIVO" -> true;
            case "INACTIVO" -> false;
            default -> throw invalido("Estado inválido; usa ACTIVO o INACTIVO");
        };
        var resultado = clienteDAO.buscarPagina(vacio(texto) ? null : texto.trim(), filtroTipo, activo,
                (pagina - 1) * CLIENTES_POR_PAGINA, CLIENTES_POR_PAGINA);
        var pedidos = clienteDAO.contarPedidosRegistrados(resultado.clientes().stream().map(Cliente::getId).toList());
        var clientes = resultado.clientes().stream()
                .map(c -> UsuarioAdminMapper.aClienteAdminDTO(c, pedidos.getOrDefault(c.getId(), 0L))).toList();
        return new PaginaClientesDTO(clientes, resultado.total(), pagina, CLIENTES_POR_PAGINA);
    }

    @Override
    public ClienteAdminDTO obtenerClienteAdmin(Long clienteId) {
        return aDTO(cliente(clienteId));
    }

    @Override
    public List<DireccionClienteDTO> obtenerDirecciones(Long clienteId) {
        var cliente = cliente(clienteId);
        return clienteDAO.obtenerDatosEntregaActivos(clienteId).stream()
                .map(d -> UsuarioAdminMapper.aDireccionDTO(d, cliente.getDireccionPredeterminada())).toList();
    }

    @Override
    @Transactional
    public ClienteAdminDTO cambiarTipoCliente(Long clienteId, String tipo) {
        if (vacio(tipo)) throw invalido("Elige el tipo de cliente");
        var cliente = cliente(clienteId);
        cliente.setTipoCliente(tipoCliente(tipo));
        return aDTO(clienteDAO.save(cliente));
    }

    @Override
    @Transactional
    public ClienteAdminDTO cambiarEstadoCliente(Long clienteId, boolean activo) {
        var cliente = cliente(clienteId);
        if (UsuarioAdminMapper.activa(cliente.getActivo()) == activo) return aDTO(cliente);
        cliente.setActivo(activo);
        var guardado = clienteDAO.save(cliente);
        // Dentro de la transacción: si el proveedor falla, el cambio en la base se revierte.
        if (proveedorAutenticacion != null && cliente.getAuthId() != null)
            proveedorAutenticacion.bloquearAcceso(cliente.getAuthId(), !activo);
        return aDTO(guardado);
    }

    private ClienteAdminDTO aDTO(Cliente cliente) {
        long pedidos = clienteDAO.contarPedidosRegistrados(List.of(cliente.getId())).getOrDefault(cliente.getId(), 0L);
        return UsuarioAdminMapper.aClienteAdminDTO(cliente, pedidos);
    }

    private static TipoCliente tipoCliente(String tipo) {
        try {
            return TipoCliente.valueOf(tipo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw invalido("Tipo de cliente inválido; usa Base, Mayoreo, Distribuidor, Emprendedor o Socio comercial");
        }
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }

    private Cliente cliente(Long clienteId) {
        return clienteDAO.obtenerPorId(clienteId)
                .orElseThrow(() -> new NegocioException(TipoError.NO_ENCONTRADO, "Cliente no encontrado"));
    }

    private static java.util.stream.Stream<DatosEntrega> activos(Cliente cliente) {
        return cliente.getDatosEntrega() == null ? java.util.stream.Stream.empty()
                : cliente.getDatosEntrega().stream().filter(d -> !Boolean.FALSE.equals(d.getActivo()));
    }

    private static boolean iguales(DatosEntrega a, DatosEntrega b) {
        return Objects.equals(a.getNombreCompleto(), b.getNombreCompleto())
                && Objects.equals(a.getTelefono(), b.getTelefono())
                && Objects.equals(a.getCiudad(), b.getCiudad())
                && Objects.equals(a.getEstado(), b.getEstado())
                && Objects.equals(a.getDireccion(), b.getDireccion())
                && Objects.equals(a.getReferencias(), b.getReferencias());
    }
}
