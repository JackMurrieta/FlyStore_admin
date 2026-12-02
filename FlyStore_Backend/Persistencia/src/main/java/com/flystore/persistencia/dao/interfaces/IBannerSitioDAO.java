package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.BannerSitio;
import java.util.List;
import java.util.Optional;

/** Slides del carrusel y tarjetas promocionales del inicio. */
public interface IBannerSitioDAO {

    /** Banners de una ubicación (CARRUSEL o PROMOCION) en su orden, activos o no. */
    List<BannerSitio> obtenerPorUbicacion(String ubicacion);

    /** Solo los activos de la ubicación, en su orden (lo que ve la tienda). */
    List<BannerSitio> obtenerActivosPorUbicacion(String ubicacion);

    Optional<BannerSitio> obtenerPorId(Long id);

    /** Alta (sin id) o cambios. */
    BannerSitio guardar(BannerSitio banner);

    void eliminar(BannerSitio banner);

    /** ¿Algún banner usa todavía esta URL de imagen? (para no borrar archivos compartidos). */
    boolean imagenEnUso(String url);
}
