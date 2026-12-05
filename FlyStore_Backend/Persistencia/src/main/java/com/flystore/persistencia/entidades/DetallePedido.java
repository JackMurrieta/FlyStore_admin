package com.flystore.persistencia.entidades;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Entidad DetallePedido - Línea de un pedido o combo armado por el personal.
 * <ul>
 *   <li>Con pedido: línea del carrito o de un pedido. Si viene de un combo, {@code combo} apunta a la
 *       plantilla y {@code variantes} guarda la copia de sus piezas al momento de agregarlo.</li>
 *   <li>Sin pedido ({@code pedidoVenta} null): plantilla de combo con nombre, imagen, precio
 *       ({@code precioUnitario}), activo y vigencia; sus piezas son {@code variantes} con cantidadEnCombo.</li>
 * </ul>
 */
@Entity
@Table(name = "detalle_pedido")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_venta_id")
    private PedidoVenta pedidoVenta;

    /** Plantilla de la que salió esta línea del pedido; null en líneas sueltas y en las plantillas. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "combo_id")
    private DetallePedido combo;

    /** Nombre del combo (plantilla y copia en el pedido). */
    @Column(length = 120)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    /** Solo plantillas: si se muestra y se puede comprar. */
    @Column
    private Boolean activo;

    /** Solo plantillas: vigencia opcional (inclusive). */
    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column
    private Integer cantidad;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "tipo_precio")
    private TipoPrecio tipoPrecio;

    @Column(name = "precio_unitario")
    private BigDecimal precioUnitario;

    @Column(name = "descuento_unitario")
    private BigDecimal descuentoUnitario;

    @OneToMany(mappedBy = "detallePedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedidoVarianteProducto> variantes;

    @OneToMany(mappedBy = "detallePedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedidoCodigoDescuento> codigosAplicados;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /** ¿Es una línea armada desde un combo o la plantilla de un combo? */
    public boolean esCombo() {
        return combo != null || nombre != null;
    }

    /** ¿Es la plantilla de un combo (sin pedido)? */
    public boolean esPlantillaCombo() {
        return pedidoVenta == null;
    }

    public DetallePedido getCombo() {
        return combo;
    }

    public void setCombo(DetallePedido combo) {
        this.combo = combo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public PedidoVenta getPedidoVenta() {
        return pedidoVenta;
    }

    public void setPedidoVenta(PedidoVenta pedidoVenta) {
        this.pedidoVenta = pedidoVenta;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public TipoPrecio getTipoPrecio() {
        return tipoPrecio;
    }

    public void setTipoPrecio(TipoPrecio tipoPrecio) {
        this.tipoPrecio = tipoPrecio;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getDescuentoUnitario() {
        return descuentoUnitario;
    }

    public void setDescuentoUnitario(BigDecimal descuentoUnitario) {
        this.descuentoUnitario = descuentoUnitario;
    }

    public List<DetallePedidoVarianteProducto> getVariantes() {
        return variantes;
    }

    public void setVariantes(List<DetallePedidoVarianteProducto> variantes) {
        this.variantes = variantes;
    }

    public List<DetallePedidoCodigoDescuento> getCodigosAplicados() {
        return codigosAplicados;
    }

    public void setCodigosAplicados(List<DetallePedidoCodigoDescuento> codigosAplicados) {
        this.codigosAplicados = codigosAplicados;
    }
    
    
}
