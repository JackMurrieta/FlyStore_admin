package com.flystore.persistencia.entidades;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

/**
 * Entidad ContenidoSitio - Texto del sitio identificado por su clave (p. ej. «contacto.correo»):
 * títulos del inicio y datos de contacto del pie de página.
 */
@Entity
@Table(name = "contenido_sitio")
public class ContenidoSitio {

    @Id
    @Column(nullable = false)
    private String clave;

    @Column(columnDefinition = "TEXT")
    private String valor;

    @Column(name = "fecha_actualizacion")
    private OffsetDateTime fechaActualizacion;

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public OffsetDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(OffsetDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
