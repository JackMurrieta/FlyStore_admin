package com.flystore.persistencia.entidades;

import jakarta.persistence.*;

/**
 * Entidad SeccionInicioProducto - Producto que aparece en una fila del inicio y su posición.
 */
@Entity
@Table(name = "seccion_inicio_producto")
@IdClass(SeccionInicioProductoPK.class)
public class SeccionInicioProducto {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seccion_inicio_id")
    private SeccionInicio seccionInicio;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @Column(nullable = false)
    private Integer orden;

    public SeccionInicio getSeccionInicio() {
        return seccionInicio;
    }

    public void setSeccionInicio(SeccionInicio seccionInicio) {
        this.seccionInicio = seccionInicio;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
