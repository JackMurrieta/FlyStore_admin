package com.flystore.modulos.combos.presentacion;

import com.flystore.contratos.administrarcombos.ComboTiendaDTO;
import com.flystore.modulos.combos.aplicacion.IComboBO;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Combos a la venta para la tienda, sin sesión (bajo /api/contenido, que ya es público para GET).
 * Para agregarlos al carrito: POST /api/ventas/pedido-en-curso/combos.
 */
@RestController
@RequestMapping("/api/contenido/combos")
public class CombosTiendaController {

    private final IComboBO comboBO;

    public CombosTiendaController(IComboBO comboBO) {
        this.comboBO = comboBO;
    }

    @GetMapping
    public ResponseEntity<List<ComboTiendaDTO>> listarCombos() {
        return ResponseEntity.ok(comboBO.listarCombosTienda());
    }

    /** 404 si no existe o ya no está a la venta. */
    @GetMapping("/{idCombo}")
    public ResponseEntity<ComboTiendaDTO> obtenerCombo(@PathVariable Long idCombo) {
        return ResponseEntity.ok(comboBO.obtenerComboTienda(idCombo));
    }
}
