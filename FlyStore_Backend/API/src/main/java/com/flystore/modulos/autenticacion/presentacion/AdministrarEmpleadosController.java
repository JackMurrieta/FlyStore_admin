package com.flystore.modulos.autenticacion.presentacion;

import com.flystore.contratos.administrarusuarios.CambiarEstadoCuentaPeticionDTO;
import com.flystore.contratos.administrarusuarios.EmpleadoAdminDTO;
import com.flystore.contratos.administrarusuarios.InvitarEmpleadoPeticionDTO;
import com.flystore.modulos.autenticacion.aplicacion.IEmpleadoBO;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Administrar empleados. Solo el administrador: invita por correo (el empleado crea su contraseña con el
 * enlace) y da de baja o reactiva. Las cuentas de administrador no se manejan aquí.
 */
@RestController
@RequestMapping("/api/admin/empleados")
@PreAuthorize("hasRole('ADMIN')")
public class AdministrarEmpleadosController {

    private final IEmpleadoBO empleadoBO;

    public AdministrarEmpleadosController(IEmpleadoBO empleadoBO) {
        this.empleadoBO = empleadoBO;
    }

    @GetMapping
    public ResponseEntity<List<EmpleadoAdminDTO>> listarEmpleados() {
        return ResponseEntity.ok(empleadoBO.listarEmpleados());
    }

    /** Alta por invitación: 201 con el empleado; 409 si el correo ya tiene cuenta. */
    @PostMapping
    public ResponseEntity<EmpleadoAdminDTO> invitarEmpleado(@Valid @RequestBody InvitarEmpleadoPeticionDTO peticion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(empleadoBO.invitarEmpleado(peticion));
    }

    @PatchMapping("/{idEmpleado}/estado")
    public ResponseEntity<EmpleadoAdminDTO> cambiarEstado(@PathVariable Long idEmpleado,
            @Valid @RequestBody CambiarEstadoCuentaPeticionDTO peticion) {
        return ResponseEntity.ok(empleadoBO.cambiarEstadoEmpleado(idEmpleado, peticion.activo()));
    }
}
