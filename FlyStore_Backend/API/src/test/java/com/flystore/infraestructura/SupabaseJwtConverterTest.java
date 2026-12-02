package com.flystore.infraestructura;

import com.flystore.persistencia.dao.interfaces.IAdminDAO;
import com.flystore.persistencia.dao.interfaces.IClienteDAO;
import com.flystore.persistencia.dao.interfaces.IEmpleadoDAO;
import com.flystore.persistencia.entidades.Cliente;
import com.flystore.persistencia.entidades.Empleado;
import com.flystore.presentacion.seguridad.SupabaseJwtConverter;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Una cuenta desactivada desde el panel pierde el acceso aunque su token aún no venza. */
class SupabaseJwtConverterTest {

    private static final UUID ID = UUID.randomUUID();
    private static final Jwt TOKEN = Jwt.withTokenValue("t").header("alg", "none").subject(ID.toString()).build();

    private static SupabaseJwtConverter convertidor(Cliente cliente, Empleado empleado) {
        return new SupabaseJwtConverter(puerto(IClienteDAO.class, (m, a) -> Optional.ofNullable(cliente)),
                puerto(IEmpleadoDAO.class, (m, a) -> Optional.ofNullable(empleado)),
                puerto(IAdminDAO.class, (m, a) -> Optional.empty()));
    }

    @Test void clienteYEmpleadoActivosConservanSuRol() {
        var cliente = new Cliente();
        cliente.setActivo(true);
        assertEquals("ROLE_CLIENTE", convertidor(cliente, null).convert(TOKEN).getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).findFirst().orElseThrow());
        var empleado = new Empleado();
        assertEquals("ROLE_EMPLEADO", convertidor(null, empleado).convert(TOKEN).getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).findFirst().orElseThrow(), "sin dato de activo cuenta como activa");
    }

    @Test void cuentaDesactivadaRespondeComoSesionInvalida() {
        var cliente = new Cliente();
        cliente.setActivo(false);
        assertThrows(DisabledException.class, () -> convertidor(cliente, null).convert(TOKEN));
        var empleado = new Empleado();
        empleado.setActivo(false);
        assertThrows(DisabledException.class, () -> convertidor(null, empleado).convert(TOKEN));
    }
}
