package com.flystore.modulos.combos.aplicacion;

import com.flystore.contratos.administrarcombos.*;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.modulos.combos.aplicacion.mappers.ComboMapper;
import com.flystore.persistencia.dao.interfaces.IDetallePedidoDAO;
import com.flystore.persistencia.dao.interfaces.IVarianteProductoDAO;
import com.flystore.persistencia.entidades.DetallePedido;
import com.flystore.persistencia.entidades.DetallePedidoVarianteProducto;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Combos: alta, edición y baja en el panel; consulta en la tienda; plantilla para el carrito. */
@Service
@Transactional(readOnly = true)
public class ComboBO implements IComboBO {

    static final int MAX_NOMBRE = 120;
    static final int MAX_DESCRIPCION = 500;
    static final int MAX_PIEZAS = 20;
    static final int MAX_CANTIDAD_PIEZA = 99;
    static final BigDecimal MAX_PRECIO = new BigDecimal("999999.99");

    private final IDetallePedidoDAO detallePedidoDAO;
    private final IVarianteProductoDAO varianteProductoDAO;
    private final ImagenesPublicas imagenes;
    private final ComboMapper mapper;
    private final Clock reloj;

    public ComboBO(IDetallePedidoDAO detallePedidoDAO, IVarianteProductoDAO varianteProductoDAO, ImagenesPublicas imagenes,
                   ComboMapper mapper, Clock reloj) {
        this.detallePedidoDAO = detallePedidoDAO;
        this.varianteProductoDAO = varianteProductoDAO;
        this.imagenes = imagenes;
        this.mapper = mapper;
        this.reloj = reloj;
    }

    // ===== Panel =====

    @Override
    public List<ComboAdminDTO> listarCombos() {
        var pedidos = detallePedidoDAO.contarPedidosRegistradosPorCombo();
        var hoy = hoy();
        return detallePedidoDAO.obtenerCombos().stream()
                .sorted(Comparator.comparing(DetallePedido::getId).reversed())
                .map(c -> mapper.aComboAdminDTO(c, pedidos.getOrDefault(c.getId(), 0L), hoy)).toList();
    }

    @Override
    @Transactional
    public ComboAdminDTO crearCombo(GuardarComboPeticionDTO peticion, ArchivoImagen imagen) {
        if (imagen != null) imagenes.validar(imagen);
        var combo = new DetallePedido();
        combo.setCantidad(1);
        combo.setDescuentoUnitario(BigDecimal.ZERO);
        combo.setVariantes(new ArrayList<>());
        combo.setCodigosAplicados(new ArrayList<>());
        aplicar(combo, peticion, null);
        combo.setActivo(peticion.activo() == null || peticion.activo());
        if (imagen != null) combo.setImagenUrl(imagenes.subir(imagen));
        return mapper.aComboAdminDTO(detallePedidoDAO.guardarCombo(combo), 0, hoy());
    }

    @Override
    @Transactional
    public ComboAdminDTO editarCombo(Long idCombo, GuardarComboPeticionDTO peticion, ArchivoImagen imagen) {
        var combo = combo(idCombo);
        if (imagen != null) imagenes.validar(imagen);
        var imagenAnterior = combo.getImagenUrl();
        aplicar(combo, peticion, idCombo);
        if (peticion.activo() != null) combo.setActivo(peticion.activo());
        if (imagen != null) combo.setImagenUrl(imagenes.subir(imagen));
        else if (Boolean.TRUE.equals(peticion.quitarImagen())) combo.setImagenUrl(null);
        var guardado = detallePedidoDAO.guardarCombo(combo);
        if (imagenAnterior != null && !imagenAnterior.equals(guardado.getImagenUrl())) imagenes.retirarAlConfirmar(imagenAnterior);
        return mapper.aComboAdminDTO(guardado, detallePedidoDAO.contarPedidosRegistradosPorCombo().getOrDefault(idCombo, 0L), hoy());
    }

    @Override
    @Transactional
    public BajaComboDTO darDeBajaCombo(Long idCombo) {
        var combo = combo(idCombo);
        long pedidos = detallePedidoDAO.contarPedidosRegistradosPorCombo().getOrDefault(idCombo, 0L);
        if (pedidos > 0) {
            combo.setActivo(false);
            var guardado = detallePedidoDAO.guardarCombo(combo);
            return new BajaComboDTO(false, "El combo está en " + pedidos + (pedidos == 1 ? " pedido" : " pedidos")
                    + ", así que se desactivó en lugar de borrarse. Ya no se muestra en la tienda.",
                    mapper.aComboAdminDTO(guardado, pedidos, hoy()));
        }
        var imagen = combo.getImagenUrl();
        int carritos = detallePedidoDAO.quitarComboDeCarritos(idCombo);
        detallePedidoDAO.eliminarCombo(combo);
        if (imagen != null) imagenes.retirarAlConfirmar(imagen);
        return new BajaComboDTO(true, carritos == 0 ? "Combo eliminado."
                : "Combo eliminado. También se quitó de " + carritos + (carritos == 1 ? " carrito." : " carritos."), null);
    }

    // ===== Tienda =====

    @Override
    public List<ComboTiendaDTO> listarCombosTienda() {
        var hoy = hoy();
        return detallePedidoDAO.obtenerCombos().stream()
                .filter(c -> ReglasCombo.estaEnVenta(c, hoy))
                .sorted(Comparator.comparing(DetallePedido::getId).reversed())
                .map(mapper::aComboTiendaDTO).toList();
    }

    @Override
    public ComboTiendaDTO obtenerComboTienda(Long idCombo) {
        return mapper.aComboTiendaDTO(obtenerComboEnVenta(idCombo));
    }

    // ===== Carrito =====

    @Override
    public DetallePedido obtenerComboEnVenta(Long idCombo) {
        var combo = detallePedidoDAO.obtenerCombo(idCombo)
                .orElseThrow(() -> new NegocioException(TipoError.NO_ENCONTRADO, "El combo no existe"));
        if (!ReglasCombo.estaEnVenta(combo, hoy()))
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El combo " + nombre(combo) + " ya no está disponible");
        return combo;
    }

    @Override
    public boolean estaEnVenta(DetallePedido combo) {
        return ReglasCombo.estaEnVenta(combo, hoy());
    }

    // ===== Validación =====

    private DetallePedido combo(Long idCombo) {
        if (idCombo == null) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Combo inválido");
        return detallePedidoDAO.obtenerCombo(idCombo)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "El combo ya no existe"));
    }

    /** Valida y copia nombre, descripción, precio, vigencia y piezas. */
    private void aplicar(DetallePedido combo, GuardarComboPeticionDTO peticion, Long idCombo) {
        if (peticion == null) throw invalido("Faltan los datos del combo");

        if (peticion.nombre() == null || peticion.nombre().isBlank()) throw invalido("Escribe el nombre del combo");
        var nombre = peticion.nombre().trim().replaceAll("\\s+", " ");
        if (nombre.length() > MAX_NOMBRE) throw invalido("El nombre debe tener máximo " + MAX_NOMBRE + " caracteres");
        if (detallePedidoDAO.existeOtroComboConNombre(nombre, idCombo))
            throw new NegocioException(TipoError.RECURSO_YA_EXISTE, "Ya existe un combo con ese nombre");

        var descripcion = peticion.descripcion() == null || peticion.descripcion().isBlank() ? null : peticion.descripcion().trim();
        if (descripcion != null && descripcion.length() > MAX_DESCRIPCION)
            throw invalido("La descripción debe tener máximo " + MAX_DESCRIPCION + " caracteres");

        var precio = peticion.precio();
        if (precio == null || precio.signum() <= 0) throw invalido("Escribe el precio del combo");
        if (precio.compareTo(MAX_PRECIO) > 0) throw invalido("El precio es demasiado grande");
        if (precio.stripTrailingZeros().scale() > 2) throw invalido("El precio solo puede tener centavos (2 decimales)");

        if (peticion.fechaInicio() != null && peticion.fechaFin() != null && peticion.fechaFin().isBefore(peticion.fechaInicio()))
            throw invalido("La fecha de fin no puede ser anterior a la de inicio");

        var piezas = piezas(peticion.piezas());

        combo.setNombre(nombre);
        combo.setDescripcion(descripcion);
        combo.setPrecioUnitario(precio.setScale(2, java.math.RoundingMode.UNNECESSARY));
        combo.setFechaInicio(peticion.fechaInicio());
        combo.setFechaFin(peticion.fechaFin());
        reemplazarPiezas(combo, piezas);
    }

    /** Variantes existentes y cantidades; junta la misma variante repetida. Al menos 2 piezas en total. */
    private Map<Long, Integer> piezas(List<PiezaComboPeticionDTO> peticion) {
        if (peticion == null || peticion.isEmpty()) throw invalido("Agrega las piezas del combo");
        var piezas = new LinkedHashMap<Long, Integer>();
        for (var pieza : peticion) {
            if (pieza == null || pieza.varianteProductoId() == null) throw invalido("Elige el producto, color y talla de cada pieza");
            int cantidad = pieza.cantidad() == null ? 0 : pieza.cantidad();
            if (cantidad < 1 || cantidad > MAX_CANTIDAD_PIEZA) throw invalido("Cada pieza lleva entre 1 y " + MAX_CANTIDAD_PIEZA);
            piezas.merge(pieza.varianteProductoId(), cantidad, Integer::sum);
        }
        if (piezas.size() > MAX_PIEZAS) throw invalido("Un combo lleva máximo " + MAX_PIEZAS + " productos distintos");
        if (piezas.values().stream().anyMatch(c -> c > MAX_CANTIDAD_PIEZA)) throw invalido("Cada pieza lleva entre 1 y " + MAX_CANTIDAD_PIEZA);
        if (piezas.values().stream().mapToInt(Integer::intValue).sum() < 2) throw invalido("Un combo lleva al menos 2 piezas");
        return piezas;
    }

    /** Conserva las filas de las variantes que siguen (con su cantidad nueva) y cambia solo lo necesario. */
    private void reemplazarPiezas(DetallePedido combo, Map<Long, Integer> piezas) {
        if (combo.getVariantes() == null) combo.setVariantes(new ArrayList<>());
        var actuales = combo.getVariantes();
        actuales.removeIf(p -> !piezas.containsKey(p.getVarianteProducto().getId()));
        piezas.forEach((idVariante, cantidad) -> {
            var existente = actuales.stream().filter(p -> p.getVarianteProducto().getId().equals(idVariante)).findFirst();
            if (existente.isPresent()) {
                existente.get().setCantidadEnCombo(cantidad);
                return;
            }
            var variante = varianteProductoDAO.obtenerPorId(idVariante)
                    .orElseThrow(() -> invalido("Una de las piezas ya no existe; vuelve a elegirla"));
            var pieza = new DetallePedidoVarianteProducto();
            pieza.setDetallePedido(combo);
            pieza.setVarianteProducto(variante);
            pieza.setCantidadEnCombo(cantidad);
            actuales.add(pieza);
        });
    }

    private LocalDate hoy() {
        return LocalDate.now(reloj);
    }

    private static String nombre(DetallePedido combo) {
        return combo.getNombre() == null ? "" : "«" + combo.getNombre() + "»";
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }
}
