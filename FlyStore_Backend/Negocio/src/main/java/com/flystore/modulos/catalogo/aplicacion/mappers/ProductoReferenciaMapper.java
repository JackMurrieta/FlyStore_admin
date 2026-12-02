package com.flystore.modulos.catalogo.aplicacion.mappers;

import com.flystore.contratos.catalogo.ProductoReferenciaDTO;
import com.flystore.persistencia.entidades.ImagenProducto;
import com.flystore.persistencia.entidades.Producto;
import java.util.Comparator;
import java.util.Objects;

/** Producto elegido en el panel (códigos de descuento, filas del inicio) → ProductoReferenciaDTO. */
public final class ProductoReferenciaMapper {

    private ProductoReferenciaMapper() {}

    public static ProductoReferenciaDTO aDTO(Producto producto) {
        var imagen = producto.getImagenes() == null ? null : producto.getImagenes().stream()
                .filter(Objects::nonNull)
                .min(Comparator.comparing((ImagenProducto i) -> i.getOrden() == null ? Integer.MAX_VALUE : i.getOrden())
                        .thenComparing(i -> i.getId() == null ? Long.MAX_VALUE : i.getId()))
                .map(ImagenProducto::getUrlImagen).orElse(null);
        return new ProductoReferenciaDTO(producto.getId(), producto.getClave(), producto.getNombre(),
                producto.getEstadoProducto() == null ? null : producto.getEstadoProducto().name(), imagen);
    }
}
