package com.flystore.modulos.gestionarventa.presentacion;

import com.flystore.contratos.administrardescuentos.CambiarEstadoCodigoPeticionDTO;
import com.flystore.contratos.administrardescuentos.CodigoDescuentoAdminDTO;
import com.flystore.contratos.administrardescuentos.GuardarCodigoDescuentoPeticionDTO;
import com.flystore.modulos.gestionarventa.aplicacion.ICodigoDescuentoBO;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Administrar códigos de descuento (ADMIN y EMPLEADO): monto fijo por pieza sobre los productos ligados,
 * con vigencia y límite de usos opcionales. Los códigos no se borran; se desactivan.
 */
@RestController
@RequestMapping("/api/admin/codigos-descuento")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class CodigoDescuentoController {

    private final ICodigoDescuentoBO codigoDescuentoBO;

    public CodigoDescuentoController(ICodigoDescuentoBO codigoDescuentoBO) {
        this.codigoDescuentoBO = codigoDescuentoBO;
    }

    @GetMapping
    public ResponseEntity<List<CodigoDescuentoAdminDTO>> listarCodigos() {
        return ResponseEntity.ok(codigoDescuentoBO.listarCodigos());
    }

    /** 201 con el código; 409 si el texto ya existe. */
    @PostMapping
    public ResponseEntity<CodigoDescuentoAdminDTO> crearCodigo(@Valid @RequestBody GuardarCodigoDescuentoPeticionDTO peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(codigoDescuentoBO.crearCodigo(peticion));
    }

    @PutMapping("/{idCodigo}")
    public ResponseEntity<CodigoDescuentoAdminDTO> editarCodigo(@PathVariable Long idCodigo,
            @Valid @RequestBody GuardarCodigoDescuentoPeticionDTO peticion) {
        return ResponseEntity.ok(codigoDescuentoBO.editarCodigo(idCodigo, peticion));
    }

    @PatchMapping("/{idCodigo}/estado")
    public ResponseEntity<CodigoDescuentoAdminDTO> cambiarEstado(@PathVariable Long idCodigo,
            @Valid @RequestBody CambiarEstadoCodigoPeticionDTO peticion) {
        return ResponseEntity.ok(codigoDescuentoBO.cambiarEstadoCodigo(idCodigo, peticion.activo()));
    }
}
