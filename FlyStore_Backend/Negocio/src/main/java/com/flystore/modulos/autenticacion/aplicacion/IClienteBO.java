package com.flystore.modulos.autenticacion.aplicacion;

import com.flystore.contratos.administrarusuarios.ClienteAdminDTO;
import com.flystore.contratos.administrarusuarios.DireccionClienteDTO;
import com.flystore.contratos.administrarusuarios.PaginaClientesDTO;
import com.flystore.contratos.gestionarventa.DatosEntregaDTO;
import com.flystore.persistencia.entidades.Cliente;
import com.flystore.persistencia.entidades.DatosEntrega;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interfaz Business Object para Cliente
 * Expone operaciones de negocio relacionadas con clientes
 *
 * SOLID: DIP - API layer depende de esta abstracción, no de DAOs
 */
public interface IClienteBO {

    /**
     * Busca un cliente por su auth_id de Supabase
     * @param authId UUID del usuario en Supabase Auth
     * @return Optional con el cliente si existe
     */
    Optional<Cliente> findByAuthId(UUID authId);

    /**
     * Obtiene un cliente por su ID interno
     * @param id ID del cliente
     * @return Optional con el cliente si existe
     */
    Optional<Cliente> obtenerPorId(Long id);

    /**
     * ID interno del cliente de la sesión. Los controladores usan este método para no recibir la entidad.
     * @throws com.flystore.dominio.excepcion.NegocioException NO_ENCONTRADO si no es cliente
     */
    Long obtenerIdCliente(UUID authId);

    /**
     * Datos de entrega para proponer en CU-02: los predeterminados, si no los últimos capturados,
     * y si nunca capturó ninguno, su nombre y teléfono de registro.
     */
    DatosEntregaDTO obtenerDatosEntrega(Long clienteId);

    /**
     * Datos de entrega para un pedido. Reutiliza los guardados si son iguales; si no, los guarda.
     * Con guardarComoPredeterminada, quedan como predeterminados del cliente.
     */
    DatosEntrega registrarDatosEntrega(Long clienteId, DatosEntregaDTO datos);

    /**
     * CU-04 · Ids de los clientes cuyo nombre completo contiene el texto o, si el texto son solo
     * dígitos, cuyo teléfono los contiene. La búsqueda de pedidos del personal los usa para
     * encontrar los pedidos de un cliente.
     */
    List<Long> buscarIdsPorNombreOTelefono(String texto);

    // ===== Administrar clientes (panel del personal: admin y empleados) =====

    /**
     * Página de clientes (20 por página, desde la 1) del registro más reciente al más antiguo.
     * @param texto  nombre, correo o teléfono (opcional).
     * @param tipo   BASE, MAYOREO, DISTRIBUIDOR, EMPRENDEDOR o SOCIO_COMERCIAL (opcional).
     * @param estado ACTIVO o INACTIVO (opcional).
     */
    PaginaClientesDTO buscarClientes(String texto, String tipo, String estado, int pagina);

    /** Datos del cliente para su detalle en el panel. NO_ENCONTRADO si no existe. */
    ClienteAdminDTO obtenerClienteAdmin(Long clienteId);

    /** Direcciones de entrega vigentes del cliente; la predeterminada viene marcada. */
    List<DireccionClienteDTO> obtenerDirecciones(Long clienteId);

    /** Cambia el tipo de cliente; define el precio de referencia que ve en el catálogo. */
    ClienteAdminDTO cambiarTipoCliente(Long clienteId, String tipo);

    /**
     * Desactiva (no puede iniciar sesión ni comprar) o reactiva la cuenta. También bloquea o desbloquea
     * su acceso en el proveedor de autenticación. Sus datos y pedidos se conservan.
     */
    ClienteAdminDTO cambiarEstadoCliente(Long clienteId, boolean activo);
}
