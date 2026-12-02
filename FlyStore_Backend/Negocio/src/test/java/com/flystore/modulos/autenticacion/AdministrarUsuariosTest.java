package com.flystore.modulos.autenticacion;

import com.flystore.contratos.administrarusuarios.InvitarEmpleadoPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.autenticacion.aplicacion.ClienteBO;
import com.flystore.modulos.autenticacion.aplicacion.EmpleadoBO;
import com.flystore.modulos.autenticacion.aplicacion.modelo.EstadoAcceso;
import com.flystore.modulos.autenticacion.aplicacion.puertos.IProveedorAutenticacion;
import com.flystore.modulos.gestionarventa.aplicacion.mappers.PedidoVentaMapper;
import com.flystore.persistencia.consultas.PaginaClientes;
import com.flystore.persistencia.dao.interfaces.IClienteDAO;
import com.flystore.persistencia.dao.interfaces.IEmpleadoDAO;
import com.flystore.persistencia.entidades.Cliente;
import com.flystore.persistencia.entidades.Empleado;
import com.flystore.persistencia.entidades.TipoCliente;
import com.flystore.persistencia.entidades.Usuario;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Administrar clientes (personal) y empleados (administrador): estado de cuenta y bloqueo en el proveedor. */
class AdministrarUsuariosTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T18:00:00Z"), ZoneId.of("America/Hermosillo"));
    private static final UUID AUTH = UUID.fromString("7f1d2c3b-0000-4000-8000-000000000001");
    private final List<String> proveedor = new ArrayList<>();

    private IProveedorAutenticacion proveedor(boolean falla) {
        return puerto(IProveedorAutenticacion.class, (m, a) -> {
            proveedor.add(m + (a == null ? "" : " " + a[0] + (a.length > 1 ? " " + a[1] : "")));
            if (falla && m.equals("bloquearAcceso")) throw new NegocioException(TipoError.SERVICIO_NO_DISPONIBLE, "Supabase caído");
            return switch (m) {
                case "invitarUsuario" -> AUTH;
                case "consultarAccesos" -> Map.of(AUTH, new EstadoAcceso(OffsetDateTime.parse("2026-11-30T10:00:00Z"), true));
                default -> null;
            };
        });
    }

    // ===== Empleados =====

    private EmpleadoBO empleados(boolean correoUsado, boolean guardadoFalla, List<Empleado> guardados, boolean proveedorFalla) {
        var dao = puerto(IEmpleadoDAO.class, (m, a) -> switch (m) {
            case "existeUsuarioConCorreo" -> correoUsado;
            case "save" -> {
                if (guardadoFalla) throw new IllegalStateException("BD caída");
                var empleado = (Empleado) a[0];
                if (empleado.getId() == null) id(empleado, 40L);
                guardados.add(empleado);
                yield empleado;
            }
            case "obtenerPorId" -> guardados.stream().filter(e -> e.getId().equals(a[0])).findFirst();
            default -> throw new AssertionError(m);
        });
        return new EmpleadoBO(dao, proveedor(proveedorFalla), RELOJ);
    }

    @Test void invitarCreaLaCuentaYAlEmpleadoConLaInvitacionPendiente() {
        var guardados = new ArrayList<Empleado>();
        var dto = empleados(false, false, guardados, false).invitarEmpleado(
                new InvitarEmpleadoPeticionDTO(" Ana ", "López  Ruiz", " Ana.Lopez@Correo.com ", "644 123 4567"));
        assertEquals(1, proveedor.size());
        var invitacion = proveedor.getFirst();
        assertTrue(invitacion.startsWith("invitarUsuario ana.lopez@correo.com "), invitacion);
        assertTrue(invitacion.contains("nombre=Ana") && invitacion.contains("apellidos=López Ruiz") && invitacion.contains("rol=EMPLEADO"), invitacion);
        var empleado = guardados.getFirst();
        assertEquals(AUTH, empleado.getAuthId());
        assertEquals("6441234567", empleado.getTelefono());
        assertEquals(LocalDate.of(2026, 12, 1), empleado.getFechaContratacion());
        assertTrue(dto.activo());
        assertTrue(dto.invitacionPendiente());
    }

    @Test void correoYaRegistradoNoInvitaYSiNoSeGuardaSeBorraLaCuentaInvitada() {
        var guardados = new ArrayList<Empleado>();
        var peticion = new InvitarEmpleadoPeticionDTO("Ana", null, "ana@correo.com", null);
        assertEquals(TipoError.RECURSO_YA_EXISTE, assertThrows(NegocioException.class,
                () -> empleados(true, false, guardados, false).invitarEmpleado(peticion)).getTipoError());
        assertTrue(proveedor.isEmpty());

        assertThrows(IllegalStateException.class, () -> empleados(false, true, guardados, false).invitarEmpleado(peticion));
        assertEquals(List.of("invitarUsuario", "eliminarUsuario " + AUTH), proveedor.stream().map(l -> l.startsWith("invitar") ? "invitarUsuario" : l).toList());
    }

    @Test void darDeBajaBloqueaElAccesoYReactivarLoDesbloquea() {
        var empleado = new Empleado();
        id(empleado, 41L);
        empleado.setAuthId(AUTH);
        empleado.setActivo(true);
        var guardados = new ArrayList<>(List.of(empleado));
        var bo = empleados(false, false, guardados, false);
        assertFalse(bo.cambiarEstadoEmpleado(41L, false).activo());
        assertTrue(bo.cambiarEstadoEmpleado(41L, true).activo());
        assertEquals(List.of("bloquearAcceso " + AUTH + " true", "bloquearAcceso " + AUTH + " false"),
                proveedor.stream().filter(l -> l.startsWith("bloquear")).toList());
        assertEquals(TipoError.NO_ENCONTRADO, assertThrows(NegocioException.class, () -> bo.cambiarEstadoEmpleado(99L, false)).getTipoError());
    }

    // ===== Clientes =====

    private ClienteBO clientes(Cliente cliente, boolean proveedorFalla) {
        var dao = puerto(IClienteDAO.class, (m, a) -> switch (m) {
            case "obtenerPorId" -> Optional.ofNullable(cliente).filter(c -> c.getId().equals(a[0]));
            case "save" -> a[0];
            case "contarPedidosRegistrados" -> Map.of(cliente.getId(), 3L);
            case "buscarPagina" -> new PaginaClientes(List.of(cliente), 1);
            default -> throw new AssertionError(m);
        });
        return new ClienteBO(dao, new PedidoVentaMapper(), proveedor(proveedorFalla));
    }

    private static Cliente cliente() {
        var cliente = new Cliente();
        id(cliente, 7L);
        cliente.setAuthId(AUTH);
        cliente.setNombre("Luis");
        cliente.setActivo(true);
        cliente.setTipoCliente(TipoCliente.BASE);
        return cliente;
    }

    @Test void cambiarTipoYDesactivarAlCliente() {
        var cliente = cliente();
        var bo = clientes(cliente, false);
        assertEquals("MAYOREO", bo.cambiarTipoCliente(7L, " mayoreo ").tipoCliente());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class, () -> bo.cambiarTipoCliente(7L, "VIP")).getTipoError());
        var desactivado = bo.cambiarEstadoCliente(7L, false);
        assertFalse(desactivado.activo());
        assertEquals(3, desactivado.pedidos());
        bo.cambiarEstadoCliente(7L, false);
        assertEquals(List.of("bloquearAcceso " + AUTH + " true"), proveedor, "si ya estaba desactivado no se vuelve a bloquear");
    }

    @Test void siElProveedorFallaElErrorSubeParaRevertirElCambio() {
        var bo = clientes(cliente(), true);
        assertEquals(TipoError.SERVICIO_NO_DISPONIBLE,
                assertThrows(NegocioException.class, () -> bo.cambiarEstadoCliente(7L, false)).getTipoError());
    }

    @Test void filtrosDeLaListaDeClientes() {
        var bo = clientes(cliente(), false);
        var pagina = bo.buscarClientes("  luis ", "base", "activo", 1);
        assertEquals(1, pagina.totalEncontrado());
        assertEquals(20, pagina.tamano());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class, () -> bo.buscarClientes(null, null, "BORRADO", 1)).getTipoError());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class, () -> bo.buscarClientes(null, null, null, 0)).getTipoError());
    }

    private static void id(Usuario usuario, long id) {
        try {
            var campo = Usuario.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(usuario, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
