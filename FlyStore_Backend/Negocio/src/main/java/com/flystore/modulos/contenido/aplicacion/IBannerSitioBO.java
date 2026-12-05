package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.BannerDTO;
import com.flystore.contratos.contenido.GuardarBannerPeticionDTO;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import java.util.List;

/**
 * Contenido del sitio · Slides del carrusel principal (CARRUSEL) y tarjetas promocionales (PROMOCION)
 * del inicio. La foto del slide se guarda en Storage y el banner guarda su URL.
 */
public interface IBannerSitioBO {

    String CARRUSEL = "CARRUSEL";
    String PROMOCION = "PROMOCION";

    /** Banners de la ubicación en su orden, activos o no (panel). */
    List<BannerDTO> listarBanners(String ubicacion);

    /** Solo los activos de la ubicación, en su orden (tienda). */
    List<BannerDTO> listarActivos(String ubicacion);

    /** Alta al final de la ubicación. Un slide del carrusel necesita foto; la de celular es opcional. */
    BannerDTO crearBanner(GuardarBannerPeticionDTO peticion, ArchivoImagen imagen, ArchivoImagen imagenMovil);

    /** Alta sin foto de celular. */
    default BannerDTO crearBanner(GuardarBannerPeticionDTO peticion, ArchivoImagen imagen) {
        return crearBanner(peticion, imagen, null);
    }

    /**
     * Cambia textos, enlace, estado y, si llegan, la foto y la de celular. La ubicación no cambia.
     * Con quitar_imagen_movil se borra la foto de celular.
     */
    BannerDTO editarBanner(Long idBanner, GuardarBannerPeticionDTO peticion, ArchivoImagen imagen, ArchivoImagen imagenMovil);

    /** Cambio sin foto de celular nueva. */
    default BannerDTO editarBanner(Long idBanner, GuardarBannerPeticionDTO peticion, ArchivoImagen imagen) {
        return editarBanner(idBanner, peticion, imagen, null);
    }

    void eliminarBanner(Long idBanner);

    /** Nuevo orden de la ubicación: deben venir todos sus banners, cada uno una vez. */
    List<BannerDTO> ordenarBanners(String ubicacion, List<Long> ids);
}
