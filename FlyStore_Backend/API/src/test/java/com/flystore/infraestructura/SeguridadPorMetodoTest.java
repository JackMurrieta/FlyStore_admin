package com.flystore.infraestructura;

import com.flystore.compartido.presentacion.GlobalExceptionHandler;
import com.flystore.presentacion.seguridad.SecurityConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Las rutas protegidas con @PreAuthorize (carrito, direcciones, pagos por confirmar) rechazan a
 * quien tiene sesión pero no el rol. Ese rechazo se lanza dentro del controlador, así que lo
 * resuelve GlobalExceptionHandler: debe responder 403 con ErrorDTO, no 500.
 */
class SeguridadPorMetodoTest {
    AnnotationConfigWebApplicationContext context;
    MockMvc mvc;

    @BeforeEach void preparar() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.register(SecurityConfig.class, SecurityConfigTest.Config.class, ConManejador.class);
        context.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @AfterEach void cerrar() { context.close(); }

    @Test void elPersonalEnUnaRutaSoloDeClientesRecibe403YNo500() throws Exception {
        for (var rol : new String[]{"ROLE_ADMIN", "ROLE_EMPLEADO"}) {
            mvc.perform(get("/api/ventas/solo-clientes").with(jwt().authorities(new SimpleGrantedAuthority(rol))))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error").value("ACCESO_DENEGADO"))
                    .andExpect(jsonPath("$.message").value("No tienes permiso para realizar esta acción"));
        }
    }

    @Test void elRolCorrectoPasaYSinSesionSigueSiendo401() throws Exception {
        mvc.perform(get("/api/ventas/solo-clientes").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isOk());
        mvc.perform(get("/api/ventas/solo-clientes")).andExpect(status().isUnauthorized());
    }

    @Configuration
    static class ConManejador {
        @Bean GlobalExceptionHandler manejador() { return new GlobalExceptionHandler(); }
        @Bean SoloClientes soloClientes() { return new SoloClientes(); }
    }

    /** Igual que GestionarVentaController: el rol se exige en la clase. */
    @RestController
    @PreAuthorize("hasRole('CLIENTE')")
    public static class SoloClientes {
        @GetMapping("/api/ventas/solo-clientes")
        public String carrito() { return "ok"; }
    }
}
