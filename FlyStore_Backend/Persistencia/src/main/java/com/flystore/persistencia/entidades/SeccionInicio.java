package com.flystore.persistencia.entidades;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Entidad SeccionInicio - Fila de productos del inicio («Productos destacados», «Novedades»…)
 * con los productos que eligió el personal (SeccionInicioProducto).
 */
@Entity
@Table(name = "seccion_inicio")
public class SeccionInicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 500)
    private String subtitulo;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false)
    private Boolean activo;

    @Column(name = "fecha_actualizacion")
    private OffsetDateTime fechaActualizacion;

    @OneToMany(mappedBy = "seccionInicio")
    private List<SeccionInicioProducto> productos;

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getSubtitulo() {
        return subtitulo;
    }

    public void setSubtitulo(String subtitulo) {
        this.subtitulo = subtitulo;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public OffsetDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(OffsetDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public List<SeccionInicioProducto> getProductos() {
        return productos;
    }

    public void setProductos(List<SeccionInicioProducto> productos) {
        this.productos = productos;
    }
}
