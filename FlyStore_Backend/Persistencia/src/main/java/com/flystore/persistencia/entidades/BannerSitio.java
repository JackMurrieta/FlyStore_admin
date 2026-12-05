package com.flystore.persistencia.entidades;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Entidad BannerSitio - Contenido del sitio que el personal cambia sin tocar el código:
 * una slide del carrusel principal (CARRUSEL) o una tarjeta promocional del inicio (PROMOCION).
 */
@Entity
@Table(name = "banner_sitio")
public class BannerSitio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String ubicacion;

    @Column
    private String titulo;

    @Column(length = 500)
    private String subtitulo;

    @Column(name = "texto_boton")
    private String textoBoton;

    @Column(length = 500)
    private String enlace;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    /** Foto opcional para pantallas de celular (menos de 768 px); sin ella la tienda usa imagenUrl completa. */
    @Column(name = "imagen_movil_url", length = 500)
    private String imagenMovilUrl;

    @Column(nullable = false)
    private Integer orden;

    @Column(nullable = false)
    private Boolean activo;

    @Column(name = "fecha_actualizacion")
    private OffsetDateTime fechaActualizacion;

    public Long getId() {
        return id;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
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

    public String getTextoBoton() {
        return textoBoton;
    }

    public void setTextoBoton(String textoBoton) {
        this.textoBoton = textoBoton;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getImagenMovilUrl() {
        return imagenMovilUrl;
    }

    public void setImagenMovilUrl(String imagenMovilUrl) {
        this.imagenMovilUrl = imagenMovilUrl;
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
}
