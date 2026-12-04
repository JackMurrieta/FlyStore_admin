package com.flystore.modulos.gestionarventa.presentacion;

import com.flystore.contratos.configuracion.CuentaBancariaAdminDTO;
import com.flystore.contratos.configuracion.GuardarCuentaBancariaPeticionDTO;
import com.flystore.modulos.gestionarventa.aplicacion.IDatoBancarioBO;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Configuración · Cuentas bancarias para transferencias (solo ADMIN). Negocio valida los datos. */
@RestController
@RequestMapping("/api/admin/configuracion/cuentas-bancarias")
@PreAuthorize("hasRole('ADMIN')")
public class CuentasBancariasController {

    private final IDatoBancarioBO datoBancarioBO;

    public CuentasBancariasController(IDatoBancarioBO datoBancarioBO) {
        this.datoBancarioBO = datoBancarioBO;
    }

    @GetMapping
    public ResponseEntity<List<CuentaBancariaAdminDTO>> listarCuentas() {
        return ResponseEntity.ok(datoBancarioBO.listarCuentas());
    }

    @PostMapping
    public ResponseEntity<CuentaBancariaAdminDTO> crearCuenta(@RequestBody GuardarCuentaBancariaPeticionDTO peticion,
            Authentication sesion) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(datoBancarioBO.crearCuenta(UUID.fromString(sesion.getName()), peticion));
    }

    /** activa = true la deja como la única activa. */
    @PutMapping("/{idCuenta}")
    public ResponseEntity<CuentaBancariaAdminDTO> editarCuenta(@PathVariable Long idCuenta,
            @RequestBody GuardarCuentaBancariaPeticionDTO peticion) {
        return ResponseEntity.ok(datoBancarioBO.editarCuenta(idCuenta, peticion));
    }

    @DeleteMapping("/{idCuenta}")
    public ResponseEntity<Void> eliminarCuenta(@PathVariable Long idCuenta) {
        datoBancarioBO.eliminarCuenta(idCuenta);
        return ResponseEntity.noContent().build();
    }
}
