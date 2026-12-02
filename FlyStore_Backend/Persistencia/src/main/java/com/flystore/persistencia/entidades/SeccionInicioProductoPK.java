package com.flystore.persistencia.entidades;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clave compuesta de SeccionInicioProducto: fila del inicio + producto.
 */
public class SeccionInicioProductoPK implements Serializable {

    private Long seccionInicio;
    private Long producto;

    public SeccionInicioProductoPK() {
    }

    public SeccionInicioProductoPK(Long seccionInicio, Long producto) {
        this.seccionInicio = seccionInicio;
        this.producto = producto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SeccionInicioProductoPK that = (SeccionInicioProductoPK) o;
        return Objects.equals(seccionInicio, that.seccionInicio) &&
               Objects.equals(producto, that.producto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seccionInicio, producto);
    }
}
