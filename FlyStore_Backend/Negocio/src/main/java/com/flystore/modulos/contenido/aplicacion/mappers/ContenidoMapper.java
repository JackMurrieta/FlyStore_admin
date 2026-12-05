package com.flystore.modulos.contenido.aplicacion.mappers;

import com.flystore.contratos.contenido.BannerDTO;
import com.flystore.contratos.contenido.SeccionInicioAdminDTO;
import com.flystore.modulos.catalogo.aplicacion.mappers.ProductoReferenciaMapper;
import com.flystore.persistencia.entidades.BannerSitio;
import com.flystore.persistencia.entidades.Producto;
import com.flystore.persistencia.entidades.SeccionInicio;
import java.util.List;

/** Contenido del sitio · Entidades → DTOs del panel y de la tienda. */
public final class ContenidoMapper {

    private ContenidoMapper() {}

    public static BannerDTO aBannerDTO(BannerSitio banner) {
        return new BannerDTO(banner.getId(), banner.getUbicacion(), banner.getTitulo(), banner.getSubtitulo(),
                banner.getTextoBoton(), banner.getEnlace(), banner.getImagenUrl(), banner.getImagenMovilUrl(), numero(banner.getOrden()),
                !Boolean.FALSE.equals(banner.getActivo()));
    }

    /** @param productos los productos elegidos para la fila, en su orden. */
    public static SeccionInicioAdminDTO aSeccionAdminDTO(SeccionInicio seccion, List<Producto> productos) {
        return new SeccionInicioAdminDTO(seccion.getId(), seccion.getTitulo(), seccion.getSubtitulo(), numero(seccion.getOrden()),
                !Boolean.FALSE.equals(seccion.getActivo()),
                (productos == null ? List.<Producto>of() : productos).stream().map(ProductoReferenciaMapper::aDTO).toList());
    }

    private static int numero(Integer valor) {
        return valor == null ? 0 : valor;
    }
}
