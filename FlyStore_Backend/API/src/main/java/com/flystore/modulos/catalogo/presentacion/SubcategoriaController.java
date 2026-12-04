package com.flystore.modulos.catalogo.presentacion;

import com.flystore.contratos.administrarsubcategorias.CategoriaSubcategoriasDTO;
import com.flystore.contratos.administrarsubcategorias.GuardarSubcategoriaPeticionDTO;
import com.flystore.contratos.administrarsubcategorias.SubcategoriaAdminDTO;
import com.flystore.modulos.catalogo.aplicacion.ISubcategoriaBO;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Administrar subcategorías (ADMIN y EMPLEADO). Negocio valida los datos. */
@RestController
@RequestMapping("/api/admin/subcategorias")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class SubcategoriaController {

    private final ISubcategoriaBO subcategoriaBO;

    public SubcategoriaController(ISubcategoriaBO subcategoriaBO) {
        this.subcategoriaBO = subcategoriaBO;
    }

    /** Líneas con sus subcategorías. */
    @GetMapping
    public ResponseEntity<List<CategoriaSubcategoriasDTO>> listarSubcategorias() {
        return ResponseEntity.ok(subcategoriaBO.listarSubcategorias());
    }

    @PostMapping
    public ResponseEntity<SubcategoriaAdminDTO> crearSubcategoria(@RequestBody GuardarSubcategoriaPeticionDTO peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(subcategoriaBO.crearSubcategoria(peticion));
    }

    /** 409 si se cambia de línea una subcategoría con productos. */
    @PutMapping("/{idSubcategoria}")
    public ResponseEntity<SubcategoriaAdminDTO> editarSubcategoria(@PathVariable Long idSubcategoria,
            @RequestBody GuardarSubcategoriaPeticionDTO peticion) {
        return ResponseEntity.ok(subcategoriaBO.editarSubcategoria(idSubcategoria, peticion));
    }

    /** Solo subcategorías sin productos; 409 si tiene productos. */
    @DeleteMapping("/{idSubcategoria}")
    public ResponseEntity<Void> eliminarSubcategoria(@PathVariable Long idSubcategoria) {
        subcategoriaBO.eliminarSubcategoria(idSubcategoria);
        return ResponseEntity.noContent().build();
    }
}
