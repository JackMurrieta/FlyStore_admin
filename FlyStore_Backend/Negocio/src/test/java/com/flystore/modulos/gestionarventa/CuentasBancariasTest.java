package com.flystore.modulos.gestionarventa;

import com.flystore.contratos.configuracion.GuardarCuentaBancariaPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.gestionarventa.aplicacion.DatoBancarioBO;
import com.flystore.modulos.gestionarventa.aplicacion.ReglasCuentaBancaria;
import com.flystore.modulos.gestionarventa.aplicacion.mappers.PedidoVentaMapper;
import com.flystore.persistencia.dao.interfaces.IAdminDAO;
import com.flystore.persistencia.dao.interfaces.IDatoBancarioDAO;
import com.flystore.persistencia.entidades.Admin;
import com.flystore.persistencia.entidades.DatoBancario;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Configuración · Cuentas bancarias: CLABE válida, una sola activa y banco tomado de la CLABE. */
class CuentasBancariasTest {

    /** CLABE de ejemplo con dígito verificador correcto (BBVA). */
    private static final String CLABE_BBVA = "012180001234567899";
    private static final String CLABE_BANORTE = "072180001234567897";
    private final UUID admin = UUID.randomUUID();
    private final List<DatoBancario> cuentas = new ArrayList<>();
    private final List<String> acciones = new ArrayList<>();

    private DatoBancarioBO bo() {
        var dao = puerto(IDatoBancarioDAO.class, (m, a) -> switch (m) {
            case "obtenerDatoBancarioActivo" -> cuentas.stream().filter(DatoBancario::getActivo).findFirst();
            case "obtenerTodos" -> List.copyOf(cuentas);
            case "obtenerPorId" -> cuentas.stream().filter(c -> c.getId().equals(a[0])).findFirst();
            case "existeOtraConClabe" -> cuentas.stream().anyMatch(c -> c.getClabe().equals(a[0]) && !c.getId().equals(a[1]));
            case "guardar" -> { var c = (DatoBancario) a[0]; if (c.getId() == null) { c.setId(10L + cuentas.size()); cuentas.add(c); } yield c; }
            case "desactivarOtras" -> { cuentas.forEach(c -> { if (!c.getId().equals(a[0])) c.setActivo(false); }); yield null; }
            case "eliminar" -> { acciones.add("eliminar " + ((DatoBancario) a[0]).getId()); cuentas.remove(a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        var admins = puerto(IAdminDAO.class, (m, a) -> a[0].equals(admin) ? Optional.of(new Admin()) : Optional.empty());
        return new DatoBancarioBO(dao, admins, new PedidoVentaMapper());
    }

    private static GuardarCuentaBancariaPeticionDTO peticion(String banco, String clabe, Boolean activa) {
        return new GuardarCuentaBancariaPeticionDTO(banco, "FLY Store SA de CV", "0123456789", clabe, activa);
    }

    @Test void reglasDeClabe() {
        assertTrue(ReglasCuentaBancaria.clabeValida(CLABE_BBVA));
        assertTrue(ReglasCuentaBancaria.clabeValida(CLABE_BANORTE));
        assertFalse(ReglasCuentaBancaria.clabeValida("012180001234567890"));
        assertFalse(ReglasCuentaBancaria.clabeValida("01218000123456789"));
        assertEquals("012180001234567899", ReglasCuentaBancaria.digitos(" 0121 8000-1234 567899 "));
        assertEquals(Optional.of("Banorte"), ReglasCuentaBancaria.bancoDeClabe(CLABE_BANORTE));
    }

    @Test void laPrimeraCuentaQuedaActivaYTomaElBancoDeLaClabe() {
        var cuenta = bo().crearCuenta(admin, peticion("  ", "0121 8000 1234 5678 99", null));
        assertTrue(cuenta.activa());
        assertEquals("BBVA", cuenta.banco());
        assertEquals(CLABE_BBVA, cuenta.clabe());
        assertEquals("BBVA", bo().obtenerDatosBancarios().banco());
    }

    @Test void activarUnaDesactivaLasDemas() {
        var bo = bo();
        var primera = bo.crearCuenta(admin, peticion(null, CLABE_BBVA, null));
        var segunda = bo.crearCuenta(admin, peticion("Banorte", CLABE_BANORTE, null));
        assertFalse(segunda.activa());
        bo.editarCuenta(segunda.id(), peticion("Banorte", CLABE_BANORTE, true));
        assertEquals(List.of("Banorte", "BBVA"), bo.listarCuentas().stream().map(c -> c.banco()).toList());
        assertFalse(bo.listarCuentas().get(1).activa());
        bo.eliminarCuenta(primera.id());
        assertEquals(List.of("eliminar " + primera.id()), acciones);
    }

    @Test void rechazaDatosInvalidosYClabeRepetida() {
        var bo = bo();
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearCuenta(admin, peticion("BBVA", "012180001234567890", null))).getTipoError());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearCuenta(admin, new GuardarCuentaBancariaPeticionDTO("BBVA", " ", "0123456789", CLABE_BBVA, null))).getTipoError());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearCuenta(admin, new GuardarCuentaBancariaPeticionDTO("BBVA", "FLY", "12345", CLABE_BBVA, null))).getTipoError());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearCuenta(admin, peticion(null, "999180001234567899", null))).getTipoError());
        bo.crearCuenta(admin, peticion(null, CLABE_BBVA, null));
        assertEquals(TipoError.RECURSO_YA_EXISTE, assertThrows(NegocioException.class,
                () -> bo.crearCuenta(admin, peticion(null, CLABE_BBVA, null))).getTipoError());
        assertEquals(TipoError.ACCESO_DENEGADO, assertThrows(NegocioException.class,
                () -> bo.crearCuenta(UUID.randomUUID(), peticion(null, CLABE_BANORTE, null))).getTipoError());
    }

    @Test void sinCuentaActivaElCheckoutNoOfreceTransferencia() {
        assertEquals(TipoError.SERVICIO_NO_DISPONIBLE,
                assertThrows(NegocioException.class, () -> bo().obtenerDatosBancarios()).getTipoError());
    }
}
