package com.flystore.modulos.catalogo.presentacion;

import com.flystore.compartido.presentacion.ArchivosSubidos;
import com.flystore.contratos.administrarmarcas.GuardarMarcaPeticionDTO;
import com.flystore.contratos.administrarmarcas.MarcaAdminDTO;
import com.flystore.modulos.catalogo.aplicacion.IMarcaBO;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Administrar marcas (ADMIN y EMPLEADO). Alta y edición en multipart: parte «marca» (JSON) y parte
 * opcional «logo» (JPG, PNG o WEBP de hasta 5 MB). Negocio valida los datos y el archivo.
 */
@RestController
@RequestMapping("/api/admin/marcas")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class MarcaController {

    private final IMarcaBO marcaBO;

    public MarcaController(IMarcaBO marcaBO) {
        this.marcaBO = marcaBO;
    }

    @GetMapping
    public ResponseEntity<List<MarcaAdminDTO>> listarMarcas() {
        return ResponseEntity.ok(marcaBO.listarMarcas());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MarcaAdminDTO> crearMarca(@RequestPart("marca") GuardarMarcaPeticionDTO peticion,
            @RequestPart(name = "logo", required = false) MultipartFile logo) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(marcaBO.crearMarca(peticion, ArchivosSubidos.imagen(logo)));
    }

    /** Desactivar (activo = false) oculta la marca y sus productos de la tienda. */
    @PutMapping(value = "/{idMarca}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MarcaAdminDTO> editarMarca(@PathVariable Long idMarca,
            @RequestPart("marca") GuardarMarcaPeticionDTO peticion,
            @RequestPart(name = "logo", required = false) MultipartFile logo) throws IOException {
        return ResponseEntity.ok(marcaBO.editarMarca(idMarca, peticion, ArchivosSubidos.imagen(logo)));
    }

    /** Solo marcas sin productos; 409 si tiene productos. */
    @DeleteMapping("/{idMarca}")
    public ResponseEntity<Void> eliminarMarca(@PathVariable Long idMarca) {
        marcaBO.eliminarMarca(idMarca);
        return ResponseEntity.noContent().build();
    }
}
