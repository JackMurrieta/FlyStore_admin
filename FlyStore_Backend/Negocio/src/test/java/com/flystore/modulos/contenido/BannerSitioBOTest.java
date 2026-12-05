package com.flystore.modulos.contenido;

import com.flystore.contratos.contenido.GuardarBannerPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.modulos.catalogo.aplicacion.modelo.ImagenAlmacenada;
import com.flystore.modulos.catalogo.aplicacion.puertos.IAlmacenImagenes;
import com.flystore.modulos.contenido.aplicacion.BannerSitioBO;
import com.flystore.persistencia.dao.interfaces.IBannerSitioDAO;
import com.flystore.persistencia.entidades.BannerSitio;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Contenido del sitio · Reglas del carrusel y de las tarjetas promocionales. */
class BannerSitioBOTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T18:00:00Z"), ZoneId.of("America/Hermosillo"));
    private static final ArchivoImagen PNG = new ArchivoImagen(new byte[]{(byte) 137, 80, 78, 71, 13, 10, 26, 10}, "image/png");
    private static final String URL_NUEVA = "https://proyecto.supabase.co/storage/v1/object/public/productos/catalogo/nueva.png";

    private final List<BannerSitio> banners = new ArrayList<>();
    private final List<String> almacen = new ArrayList<>();

    private BannerSitioBO bo() {
        var dao = puerto(IBannerSitioDAO.class, (m, a) -> switch (m) {
            case "obtenerPorUbicacion" -> banners.stream().filter(b -> b.getUbicacion().equals(a[0])).toList();
            case "obtenerPorId" -> banners.stream().filter(b -> b.getId().equals(a[0])).findFirst();
            case "guardar" -> {
                var banner = (BannerSitio) a[0];
                if (banner.getId() == null) { id(banner, 100L + banners.size()); banners.add(banner); }
                yield banner;
            }
            case "eliminar" -> { banners.remove(a[0]); yield null; }
            case "imagenEnUso" -> banners.stream().anyMatch(b -> a[0].equals(b.getImagenUrl()) || a[0].equals(b.getImagenMovilUrl()));
            default -> throw new AssertionError(m);
        });
        var storage = puerto(IAlmacenImagenes.class, (m, a) -> switch (m) {
            case "subir" -> { almacen.add("subir"); yield new ImagenAlmacenada("catalogo/nueva.png", URL_NUEVA); }
            case "rutaDe" -> ((String) a[0]).contains("/catalogo/") ? Optional.of("catalogo/vieja.png") : Optional.empty();
            case "eliminar" -> { almacen.add("eliminar " + a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        return new BannerSitioBO(dao, new ImagenesPublicas(storage), RELOJ);
    }

    private BannerSitio existente(long id, String ubicacion, int orden, String imagen) {
        var banner = new BannerSitio();
        id(banner, id);
        banner.setUbicacion(ubicacion);
        banner.setOrden(orden);
        banner.setActivo(true);
        banner.setImagenUrl(imagen);
        banners.add(banner);
        return banner;
    }

    private static GuardarBannerPeticionDTO peticion(String ubicacion, String titulo, String boton, String enlace) {
        return new GuardarBannerPeticionDTO(ubicacion, titulo, null, boton, enlace, null);
    }

    private static TipoError error(Runnable accion) {
        return assertThrows(NegocioException.class, accion::run).getTipoError();
    }

    @Test void unSlideNuevoNecesitaFotoYQuedaAlFinalActivo() {
        existente(1, "CARRUSEL", 4, "/carrusel/carrusel1.webp");
        var bo = bo();
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("carrusel", "Hola", null, null), null)));
        assertTrue(almacen.isEmpty(), "sin foto no se sube nada");

        var creado = bo.crearBanner(peticion("carrusel", "  Nueva   colección ", "Ver", "/categoria/caps"), PNG);
        assertEquals("CARRUSEL", creado.ubicacion());
        assertEquals("Nueva colección", creado.titulo());
        assertEquals(5, creado.orden());
        assertTrue(creado.activo());
        assertEquals(URL_NUEVA, creado.imagenUrl());
    }

    @Test void elEnlaceSoloPuedeSerRutaDeLaTiendaOHttps() {
        var bo = bo();
        for (var malo : List.of("//otro-sitio.com", "javascript:alert(1)", "http://sitio.com", "https://", "/con espacio"))
            assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("PROMOCION", "Envío", null, malo), null)), malo);
        assertEquals("/preguntas-frecuentes", bo.crearBanner(peticion("PROMOCION", "Envío", null, "/preguntas-frecuentes"), null).enlace());
        assertEquals("https://wa.me/526441234567", bo.crearBanner(peticion("PROMOCION", "Chat", null, "https://wa.me/526441234567"), null).enlace());
    }

    @Test void lasTarjetasPromocionalesLlevanTituloNoLlevanFotoYTienenTope() {
        var bo = bo();
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("PROMOCION", " ", null, null), null)));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("PROMOCION", "Envío", null, null), PNG)));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("PROMOCION", "Envío", "Ver más", null), null)),
                "un botón sin enlace no lleva a ningún lado");
        for (int i = 1; i <= 6; i++) existente(i, "PROMOCION", i, null);
        assertEquals(TipoError.CONFLICTO_DE_DATOS, error(() -> bo.crearBanner(peticion("PROMOCION", "Séptima", null, null), null)));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("LATERAL", "x", null, null), null)));
    }

    @Test void cambiarLaFotoRetiraLaAnteriorSoloSiLaSubioElBackendYNadieMasLaUsa() {
        var subida = "https://proyecto.supabase.co/storage/v1/object/public/productos/catalogo/vieja.png";
        existente(1, "CARRUSEL", 1, subida);
        existente(2, "CARRUSEL", 2, "/carrusel/carrusel2.webp");
        var bo = bo();
        assertEquals(URL_NUEVA, bo.editarBanner(1L, peticion(null, "Slide", null, null), PNG).imagenUrl());
        assertEquals(List.of("subir", "eliminar catalogo/vieja.png"), almacen);

        almacen.clear();
        bo.editarBanner(2L, peticion(null, "Slide", null, null), PNG);
        assertEquals(List.of("subir"), almacen, "las fotos estáticas del sitio no se borran");

        almacen.clear();
        assertNull(bo.editarBanner(1L, peticion(null, "Sin cambiar foto", null, null), null).subtitulo());
        assertEquals(URL_NUEVA, banners.getFirst().getImagenUrl(), "sin foto nueva se conserva la actual");
        assertTrue(almacen.isEmpty());
    }

    @Test void laFotoDeCelularEsOpcionalSoloEnElCarruselYSePuedeQuitar() {
        var bo = bo();
        var creado = bo.crearBanner(peticion("CARRUSEL", "Slide", null, null), PNG, PNG);
        assertEquals(URL_NUEVA, creado.imagenMovilUrl());
        assertNull(bo.crearBanner(peticion("CARRUSEL", "Sin celular", null, null), PNG).imagenMovilUrl());
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.crearBanner(peticion("PROMOCION", "Envío", null, null), null, PNG)),
                "las tarjetas promocionales no llevan foto de celular");

        var vieja = "https://proyecto.supabase.co/storage/v1/object/public/productos/catalogo/vieja.png";
        var slide = existente(1, "CARRUSEL", 1, "/carrusel/carrusel1.webp");
        slide.setImagenMovilUrl(vieja);
        var quitar = new GuardarBannerPeticionDTO(null, "Slide", null, null, null, null, true);
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.editarBanner(1L, quitar, null, PNG)), "subir y quitar a la vez");
        almacen.clear();
        assertNull(bo.editarBanner(1L, quitar, null, null).imagenMovilUrl());
        assertEquals("/carrusel/carrusel1.webp", slide.getImagenUrl(), "la foto principal se conserva");
        assertEquals(List.of("eliminar catalogo/vieja.png"), almacen);
    }

    @Test void ordenarExigeTodosLosBannersDeLaUbicacionUnaVez() {
        existente(1, "CARRUSEL", 1, "/a.webp");
        existente(2, "CARRUSEL", 2, "/b.webp");
        existente(3, "CARRUSEL", 3, "/c.webp");
        existente(9, "PROMOCION", 1, null);
        var bo = bo();
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.ordenarBanners("CARRUSEL", List.of(3L, 1L))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.ordenarBanners("CARRUSEL", List.of(3L, 1L, 1L))));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.ordenarBanners("CARRUSEL", List.of(3L, 1L, 9L))));
        var ordenados = bo.ordenarBanners("CARRUSEL", List.of(3L, 1L, 2L));
        assertEquals(List.of(3L, 1L, 2L), ordenados.stream().map(b -> b.id()).toList());
        assertEquals(List.of(1, 2, 3), ordenados.stream().map(b -> b.orden()).toList());
    }

    static void id(Object entidad, long id) {
        try {
            var campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
