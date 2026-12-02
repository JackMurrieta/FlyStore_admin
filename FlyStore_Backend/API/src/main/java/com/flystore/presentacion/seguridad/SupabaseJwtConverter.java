package com.flystore.presentacion.seguridad;

import com.flystore.persistencia.dao.interfaces.IClienteDAO;
import com.flystore.persistencia.dao.interfaces.IEmpleadoDAO;
import com.flystore.persistencia.dao.interfaces.IAdminDAO;
import com.flystore.persistencia.entidades.Usuario;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

/**
 * Convierte JWT de Supabase a Authentication de Spring Security
 * SOLID: SRP - Solo convierte JWT a authorities
 * GRASP: Information Expert - Conoce cómo extraer roles del JWT
 */
@Component
public class SupabaseJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final Logger logger = LoggerFactory.getLogger(SupabaseJwtConverter.class);

    private final IClienteDAO clienteDAO;
    private final IEmpleadoDAO empleadoDAO;
    private final IAdminDAO adminDAO;
    public SupabaseJwtConverter(IClienteDAO clienteDAO, IEmpleadoDAO empleadoDAO, IAdminDAO adminDAO) {
        this.clienteDAO=clienteDAO; this.empleadoDAO=empleadoDAO; this.adminDAO=adminDAO;
    }
    /**
     * Una cuenta desactivada desde el panel («Clientes» o «Empleados») pierde el acceso de inmediato:
     * su token aún vigente responde 401. Supabase ya no le deja iniciar sesión ni renovarla.
     */
    private List<String> obtenerRoles(UUID id) {
        var cliente = clienteDAO.findByAuthId(id);
        if (cliente.isPresent()) return rolesSiActiva(cliente.get(), "CLIENTE");
        var empleado = empleadoDAO.findByAuthId(id);
        if (empleado.isPresent()) return rolesSiActiva(empleado.get(), "EMPLEADO");
        if (adminDAO.findByAuthId(id).isPresent()) return List.of("ADMIN", "EMPLEADO");
        return List.of("AUTHENTICATED");
    }

    private static List<String> rolesSiActiva(Usuario usuario, String rol) {
        if (Boolean.FALSE.equals(usuario.getActivo())) throw new DisabledException("Cuenta desactivada");
        return List.of(rol);
    }
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            // Extraer auth_id del JWT (claim "sub")
            UUID authId = UUID.fromString(jwt.getSubject());

            // Buscar usuario en BD local y asignar rol
            Collection<GrantedAuthority> authorities = obtenerRoles(authId).stream()
                    .map(rol -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + rol)).toList();

            logger.debug("JWT convertido para usuario: {} con roles: {}", authId, authorities);

            return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());

        } catch (AuthenticationException e) {
            logger.info("Token de una cuenta desactivada: {}", jwt.getSubject());
            throw e;
        } catch (Exception e) {
            logger.warn("Error al convertir JWT: {}", e.getMessage());
            // Retornar autenticado sin roles
            Collection<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_AUTHENTICATED"));
            return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
        }
    }

}
