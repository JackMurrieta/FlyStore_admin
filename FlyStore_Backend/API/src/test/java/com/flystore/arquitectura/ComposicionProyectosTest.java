package com.flystore.arquitectura;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import java.util.Map;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class ComposicionProyectosTest {
    @Test
    void springDescubreLosComponentesEnLosProyectosDeBiblioteca() throws Exception {
        var scanner = new ClassPathScanningCandidateComponentProvider(true);
        var componentes = scanner.findCandidateComponents("com.flystore").stream()
                .map(bean -> bean.getBeanClassName()).collect(Collectors.toSet());
        var esperados = Map.ofEntries(
                Map.entry("com.flystore.modulos.catalogo.aplicacion.ProductoBO", "Negocio"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.CatalogoBO", "Negocio"),
                Map.entry("com.flystore.persistencia.dao.ProductoDAO", "Persistencia"),
                Map.entry("com.flystore.modulos.catalogo.presentacion.ProductoController", "API"),
                Map.entry("com.flystore.modulos.catalogo.presentacion.CatalogoController", "API"),
                Map.entry("com.flystore.modulos.catalogo.presentacion.ConsultarCatalogoController", "API"),
                Map.entry("com.flystore.compartido.presentacion.SesionOpcional", "API"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.mappers.CatalogoBOMapper", "Negocio"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.FiltroValidador", "Negocio"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.EvaluadorStock", "Negocio"),
                Map.entry("com.flystore.modulos.autenticacion.aplicacion.AuthBO", "Negocio"),
                Map.entry("com.flystore.persistencia.conexion.ConexionBD", "Persistencia"),
                Map.entry("com.flystore.persistencia.dao.ClienteDAO", "Persistencia"),
                Map.entry("com.flystore.modulos.autenticacion.infraestructura.supabase.SupabaseAuthGateway", "Infraestructura"),
                Map.entry("com.flystore.infraestructura.config.RestClientConfig", "Infraestructura"),
                Map.entry("com.flystore.modulos.autenticacion.presentacion.AuthController", "API"),
                Map.entry("com.flystore.presentacion.seguridad.SecurityConfig", "API"),
                Map.entry("com.flystore.modulos.gestionarventa.presentacion.GestionarVentaController", "API"),
                Map.entry("com.flystore.modulos.gestionarventa.presentacion.VencimientoPedidosTarea", "API"),
                Map.entry("com.flystore.modulos.gestionarventa.aplicacion.PedidoVentaBO", "Negocio"),
                Map.entry("com.flystore.persistencia.dao.PedidoVentaDAO", "Persistencia"),
                Map.entry("com.flystore.modulos.gestionarventa.infraestructura.supabase.SupabaseComprobantesGateway", "Infraestructura"),
                Map.entry("com.flystore.modulos.perfil.aplicacion.PerfilBO", "Negocio"),
                Map.entry("com.flystore.modulos.perfil.aplicacion.mappers.PerfilMapper", "Negocio"),
                Map.entry("com.flystore.modulos.perfil.presentacion.PerfilController", "API"),
                Map.entry("com.flystore.modulos.gestionarventa.presentacion.AdministrarPedidosController", "API"),
                Map.entry("com.flystore.modulos.gestionarventa.aplicacion.HistorialPedidoBO", "Negocio"),
                Map.entry("com.flystore.modulos.gestionarventa.aplicacion.mappers.PedidoAdminMapper", "Negocio"),
                Map.entry("com.flystore.persistencia.dao.HistorialPedidoDAO", "Persistencia"),
                Map.entry("com.flystore.modulos.gestionarventa.infraestructura.whatsapp.NotificadorWhatsApp", "Infraestructura"),
                // Administrar clientes, empleados, marcas, códigos de descuento y contenido del sitio
                Map.entry("com.flystore.modulos.autenticacion.presentacion.AdministrarClientesController", "API"),
                Map.entry("com.flystore.modulos.autenticacion.presentacion.AdministrarEmpleadosController", "API"),
                Map.entry("com.flystore.modulos.autenticacion.aplicacion.EmpleadoBO", "Negocio"),
                Map.entry("com.flystore.modulos.catalogo.presentacion.MarcaController", "API"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.MarcaBO", "Negocio"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas", "Negocio"),
                Map.entry("com.flystore.modulos.gestionarventa.presentacion.CodigoDescuentoController", "API"),
                Map.entry("com.flystore.modulos.contenido.presentacion.ContenidoController", "API"),
                Map.entry("com.flystore.modulos.contenido.presentacion.AdministrarContenidoController", "API"),
                Map.entry("com.flystore.modulos.contenido.aplicacion.BannerSitioBO", "Negocio"),
                Map.entry("com.flystore.modulos.contenido.aplicacion.ContenidoSitioBO", "Negocio"),
                Map.entry("com.flystore.modulos.contenido.aplicacion.SeccionInicioBO", "Negocio"),
                Map.entry("com.flystore.modulos.contenido.aplicacion.LineaInicioBO", "Negocio"),
                Map.entry("com.flystore.persistencia.dao.BannerSitioDAO", "Persistencia"),
                Map.entry("com.flystore.persistencia.dao.ContenidoSitioDAO", "Persistencia"),
                Map.entry("com.flystore.persistencia.dao.SeccionInicioDAO", "Persistencia"),
                // Administrar subcategorías y configuración (cuentas bancarias)
                Map.entry("com.flystore.modulos.catalogo.presentacion.SubcategoriaController", "API"),
                Map.entry("com.flystore.modulos.catalogo.aplicacion.SubcategoriaBO", "Negocio"),
                Map.entry("com.flystore.modulos.gestionarventa.presentacion.CuentasBancariasController", "API"),
                Map.entry("com.flystore.modulos.gestionarventa.aplicacion.DatoBancarioBO", "Negocio"),
                // Combos (plantillas en detalle_pedido)
                Map.entry("com.flystore.modulos.combos.presentacion.ComboController", "API"),
                Map.entry("com.flystore.modulos.combos.presentacion.CombosTiendaController", "API"),
                Map.entry("com.flystore.modulos.combos.aplicacion.ComboBO", "Negocio"),
                Map.entry("com.flystore.persistencia.dao.DetallePedidoDAO", "Persistencia"));
        for (var entrada : esperados.entrySet()) {
            assertTrue(componentes.contains(entrada.getKey()), entrada.getKey());
            var origen = Class.forName(entrada.getKey()).getProtectionDomain().getCodeSource()
                    .getLocation().toURI().getPath().replace('\\', '/');
            assertTrue(origen.contains("/" + entrada.getValue() + "/target/"), origen);
        }
    }
}
