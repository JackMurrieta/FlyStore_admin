package com.flystore.modulos.contenido.presentacion;

import com.flystore.compartido.presentacion.ArchivosSubidos;
import com.flystore.contratos.contenido.BannerDTO;
import com.flystore.contratos.contenido.GuardarBannerPeticionDTO;
import com.flystore.contratos.contenido.GuardarLineaPeticionDTO;
import com.flystore.contratos.contenido.LineaInicioDTO;
import com.flystore.contratos.contenido.GuardarSeccionInicioPeticionDTO;
import com.flystore.contratos.contenido.OrdenarPeticionDTO;
import com.flystore.contratos.contenido.SeccionInicioAdminDTO;
import com.flystore.contratos.contenido.TextosSitioDTO;
import com.flystore.modulos.contenido.aplicacion.IBannerSitioBO;
import com.flystore.modulos.contenido.aplicacion.IContenidoSitioBO;
import com.flystore.modulos.contenido.aplicacion.ILineaInicioBO;
import com.flystore.modulos.contenido.aplicacion.ISeccionInicioBO;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Contenido del sitio (panel, ADMIN y EMPLEADO): slides del carrusel y tarjetas promocionales,
 * tarjetas de las líneas, filas de productos del inicio y textos del sitio. Los cambios se ven en la
 * tienda de inmediato.
 */
@RestController
@RequestMapping("/api/admin/contenido")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class AdministrarContenidoController {

    private final IBannerSitioBO bannerBO;
    private final ISeccionInicioBO seccionBO;
    private final IContenidoSitioBO contenidoBO;
    private final ILineaInicioBO lineaBO;

    public AdministrarContenidoController(IBannerSitioBO bannerBO, ISeccionInicioBO seccionBO, IContenidoSitioBO contenidoBO,
            ILineaInicioBO lineaBO) {
        this.bannerBO = bannerBO;
        this.seccionBO = seccionBO;
        this.contenidoBO = contenidoBO;
        this.lineaBO = lineaBO;
    }

    // ===== Carrusel y tarjetas promocionales =====

    /** @param ubicacion CARRUSEL o PROMOCION. */
    @GetMapping("/banners")
    public ResponseEntity<List<BannerDTO>> listarBanners(@RequestParam String ubicacion) {
        return ResponseEntity.ok(bannerBO.listarBanners(ubicacion));
    }

    /**
     * Parte «banner» (JSON), parte «imagen» (obligatoria para un slide del carrusel) y parte opcional
     * «imagen_movil» (foto para celular).
     */
    @PostMapping(value = "/banners", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BannerDTO> crearBanner(@RequestPart("banner") GuardarBannerPeticionDTO peticion,
            @RequestPart(name = "imagen", required = false) MultipartFile imagen,
            @RequestPart(name = "imagen_movil", required = false) MultipartFile imagenMovil) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bannerBO.crearBanner(peticion, ArchivosSubidos.imagen(imagen), ArchivosSubidos.imagen(imagenMovil)));
    }

    /** Sin parte «imagen» o «imagen_movil» se conserva esa foto. */
    @PutMapping(value = "/banners/{idBanner}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BannerDTO> editarBanner(@PathVariable Long idBanner,
            @RequestPart("banner") GuardarBannerPeticionDTO peticion,
            @RequestPart(name = "imagen", required = false) MultipartFile imagen,
            @RequestPart(name = "imagen_movil", required = false) MultipartFile imagenMovil) throws IOException {
        return ResponseEntity.ok(bannerBO.editarBanner(idBanner, peticion,
                ArchivosSubidos.imagen(imagen), ArchivosSubidos.imagen(imagenMovil)));
    }

    @DeleteMapping("/banners/{idBanner}")
    public ResponseEntity<Void> eliminarBanner(@PathVariable Long idBanner) {
        bannerBO.eliminarBanner(idBanner);
        return ResponseEntity.noContent().build();
    }

    /** Nuevo orden de la ubicación con todos sus ids, del primero al último. */
    @PutMapping(value = "/banners/orden", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<BannerDTO>> ordenarBanners(@RequestParam String ubicacion,
            @Valid @RequestBody OrdenarPeticionDTO peticion) {
        return ResponseEntity.ok(bannerBO.ordenarBanners(ubicacion, peticion.ids()));
    }

    // ===== Tarjetas de las líneas (categorías) =====

    @GetMapping("/lineas")
    public ResponseEntity<List<LineaInicioDTO>> listarLineas() {
        return ResponseEntity.ok(lineaBO.listarLineas());
    }

    /** Parte «linea» (JSON) y partes opcionales «imagen» e «imagen_movil»; sin ellas se conservan las fotos. */
    @PutMapping(value = "/lineas/{idCategoria}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<LineaInicioDTO> editarLinea(@PathVariable Long idCategoria,
            @RequestPart("linea") GuardarLineaPeticionDTO peticion,
            @RequestPart(name = "imagen", required = false) MultipartFile imagen,
            @RequestPart(name = "imagen_movil", required = false) MultipartFile imagenMovil) throws IOException {
        return ResponseEntity.ok(lineaBO.editarLinea(idCategoria, peticion,
                ArchivosSubidos.imagen(imagen), ArchivosSubidos.imagen(imagenMovil)));
    }

    // ===== Filas de productos del inicio =====

    @GetMapping("/secciones")
    public ResponseEntity<List<SeccionInicioAdminDTO>> listarSecciones() {
        return ResponseEntity.ok(seccionBO.listarSecciones());
    }

    @PostMapping("/secciones")
    public ResponseEntity<SeccionInicioAdminDTO> crearSeccion(@Valid @RequestBody GuardarSeccionInicioPeticionDTO peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seccionBO.crearSeccion(peticion));
    }

    @PutMapping("/secciones/orden")
    public ResponseEntity<List<SeccionInicioAdminDTO>> ordenarSecciones(@Valid @RequestBody OrdenarPeticionDTO peticion) {
        return ResponseEntity.ok(seccionBO.ordenarSecciones(peticion.ids()));
    }

    @PutMapping("/secciones/{idSeccion}")
    public ResponseEntity<SeccionInicioAdminDTO> editarSeccion(@PathVariable Long idSeccion,
            @Valid @RequestBody GuardarSeccionInicioPeticionDTO peticion) {
        return ResponseEntity.ok(seccionBO.editarSeccion(idSeccion, peticion));
    }

    @DeleteMapping("/secciones/{idSeccion}")
    public ResponseEntity<Void> eliminarSeccion(@PathVariable Long idSeccion) {
        seccionBO.eliminarSeccion(idSeccion);
        return ResponseEntity.noContent().build();
    }

    // ===== Textos del sitio =====

    @GetMapping("/textos")
    public ResponseEntity<TextosSitioDTO> obtenerTextos() {
        return ResponseEntity.ok(contenidoBO.obtenerTextos());
    }

    /** Solo cambian las claves que vienen. */
    @PutMapping("/textos")
    public ResponseEntity<TextosSitioDTO> guardarTextos(@RequestBody TextosSitioDTO textos) {
        return ResponseEntity.ok(contenidoBO.guardarTextos(textos));
    }
}
