package com.flystore.modulos.combos.presentacion;

import com.flystore.compartido.presentacion.ArchivosSubidos;
import com.flystore.contratos.administrarcombos.BajaComboDTO;
import com.flystore.contratos.administrarcombos.ComboAdminDTO;
import com.flystore.contratos.administrarcombos.GuardarComboPeticionDTO;
import com.flystore.modulos.combos.aplicacion.IComboBO;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Administrar combos (ADMIN y EMPLEADO). Alta y edición en multipart: parte «combo» (JSON) y parte
 * opcional «imagen» (JPG, PNG o WEBP de hasta 5 MB). Negocio valida los datos y el archivo.
 */
@RestController
@RequestMapping("/api/admin/combos")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class ComboController {

    private final IComboBO comboBO;

    public ComboController(IComboBO comboBO) {
        this.comboBO = comboBO;
    }

    @GetMapping
    public ResponseEntity<List<ComboAdminDTO>> listarCombos() {
        return ResponseEntity.ok(comboBO.listarCombos());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComboAdminDTO> crearCombo(@RequestPart("combo") GuardarComboPeticionDTO peticion,
            @RequestPart(name = "imagen", required = false) MultipartFile imagen) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(comboBO.crearCombo(peticion, ArchivosSubidos.imagen(imagen)));
    }

    /** activo = false lo oculta de la tienda; los pedidos registrados conservan lo que compraron. */
    @PutMapping(value = "/{idCombo}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComboAdminDTO> editarCombo(@PathVariable Long idCombo,
            @RequestPart("combo") GuardarComboPeticionDTO peticion,
            @RequestPart(name = "imagen", required = false) MultipartFile imagen) throws IOException {
        return ResponseEntity.ok(comboBO.editarCombo(idCombo, peticion, ArchivosSubidos.imagen(imagen)));
    }

    /** Borra el combo si ningún pedido registrado lo tiene; si no, lo desactiva. La respuesta dice qué pasó. */
    @DeleteMapping("/{idCombo}")
    public ResponseEntity<BajaComboDTO> darDeBajaCombo(@PathVariable Long idCombo) {
        return ResponseEntity.ok(comboBO.darDeBajaCombo(idCombo));
    }
}
