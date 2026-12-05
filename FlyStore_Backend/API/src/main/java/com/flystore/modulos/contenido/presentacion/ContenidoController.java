package com.flystore.modulos.contenido.presentacion;

import com.flystore.compartido.presentacion.SesionOpcional;
import com.flystore.contratos.contenido.ContenidoInicioDTO;
import com.flystore.contratos.contenido.TextosSitioDTO;
import com.flystore.modulos.contenido.aplicacion.IBannerSitioBO;
import com.flystore.modulos.contenido.aplicacion.IContenidoSitioBO;
import com.flystore.modulos.contenido.aplicacion.ILineaInicioBO;
import com.flystore.modulos.contenido.aplicacion.ISeccionInicioBO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contenido del sitio que ve la tienda, sin sesión. Si hay sesión de cliente, las filas de productos
 * muestran el precio de su tipo de cliente (igual que el catálogo).
 */
@RestController
@RequestMapping("/api/contenido")
public class ContenidoController {

    private final IBannerSitioBO bannerBO;
    private final ISeccionInicioBO seccionBO;
    private final IContenidoSitioBO contenidoBO;
    private final ILineaInicioBO lineaBO;
    private final SesionOpcional sesion;

    public ContenidoController(IBannerSitioBO bannerBO, ISeccionInicioBO seccionBO, IContenidoSitioBO contenidoBO,
            ILineaInicioBO lineaBO, SesionOpcional sesion) {
        this.bannerBO = bannerBO;
        this.seccionBO = seccionBO;
        this.contenidoBO = contenidoBO;
        this.lineaBO = lineaBO;
        this.sesion = sesion;
    }

    /** Todo lo editable del inicio: carrusel, tarjetas promocionales, filas de productos, textos y líneas. */
    @GetMapping("/inicio")
    public ResponseEntity<ContenidoInicioDTO> obtenerInicio(HttpServletRequest request) {
        return ResponseEntity.ok(new ContenidoInicioDTO(
                bannerBO.listarActivos(IBannerSitioBO.CARRUSEL),
                bannerBO.listarActivos(IBannerSitioBO.PROMOCION),
                seccionBO.obtenerSeccionesPublicas(sesion.usuario(request).orElse(null)),
                contenidoBO.obtenerTextos().textos(),
                lineaBO.listarLineas()));
    }

    /** Textos del sitio (descripción de la tienda y contacto del pie de página). */
    @GetMapping("/sitio")
    public ResponseEntity<TextosSitioDTO> obtenerTextos() {
        return ResponseEntity.ok(contenidoBO.obtenerTextos());
    }
}
