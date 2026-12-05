package com.flystore.modulos.combos.aplicacion;

import com.flystore.contratos.administrarcombos.BajaComboDTO;
import com.flystore.contratos.administrarcombos.ComboAdminDTO;
import com.flystore.contratos.administrarcombos.ComboTiendaDTO;
import com.flystore.contratos.administrarcombos.GuardarComboPeticionDTO;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.persistencia.entidades.DetallePedido;
import java.util.List;

/**
 * Combos armados por el personal. Un combo es un DetallePedido sin pedido (plantilla) con sus piezas
 * en DetallePedidoVarianteProducto; el carrito copia la plantilla a una línea del pedido.
 */
public interface IComboBO {

    // ===== Panel (ADMIN y EMPLEADO) =====

    /** Todos los combos, los más recientes primero, con sus piezas y cuántos pedidos registrados los incluyen. */
    List<ComboAdminDTO> listarCombos();

    /** @param imagen opcional (JPG, PNG o WEBP de hasta 5 MB) */
    ComboAdminDTO crearCombo(GuardarComboPeticionDTO peticion, ArchivoImagen imagen);

    /**
     * Cambia datos y piezas. Los pedidos registrados conservan la copia de lo que compraron;
     * los carritos se ajustan al combo nuevo la próxima vez que se recalculan.
     */
    ComboAdminDTO editarCombo(Long idCombo, GuardarComboPeticionDTO peticion, ArchivoImagen imagen);

    /**
     * Sin pedidos registrados: lo quita de los carritos y lo borra. Con pedidos: solo lo desactiva
     * (deja de verse y no se puede finalizar una compra con él).
     */
    BajaComboDTO darDeBajaCombo(Long idCombo);

    // ===== Tienda =====

    /** Combos a la venta hoy (activos, vigentes y con todas sus piezas a la venta), los más recientes primero. */
    List<ComboTiendaDTO> listarCombosTienda();

    /** Un combo a la venta; 404 si no existe o no está a la venta. */
    ComboTiendaDTO obtenerComboTienda(Long idCombo);

    // ===== Carrito =====

    /** Plantilla a la venta para agregarla al carrito; 404/400 con mensaje si no se puede. */
    DetallePedido obtenerComboEnVenta(Long idCombo);

    /** ¿La plantilla sigue a la venta hoy? (para validar el carrito antes de registrar el pedido) */
    boolean estaEnVenta(DetallePedido combo);
}
