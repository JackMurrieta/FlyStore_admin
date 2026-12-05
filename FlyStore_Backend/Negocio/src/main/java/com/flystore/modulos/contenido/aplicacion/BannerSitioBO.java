package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.BannerDTO;
import com.flystore.contratos.contenido.GuardarBannerPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.modulos.contenido.aplicacion.mappers.ContenidoMapper;
import com.flystore.persistencia.dao.interfaces.IBannerSitioDAO;
import com.flystore.persistencia.entidades.BannerSitio;
import java.net.URI;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Contenido del sitio · Slides del carrusel y tarjetas promocionales del inicio. */
@Service
@Transactional(readOnly = true)
public class BannerSitioBO implements IBannerSitioBO {

    /** Límites por ubicación: cuántos caben y el largo de cada texto. */
    record Reglas(String nombre, int maximo, boolean tituloObligatorio, int maxTitulo, int maxSubtitulo) {}

    static final Map<String, Reglas> REGLAS = Map.of(
            CARRUSEL, new Reglas("slides en el carrusel", 10, false, 80, 160),
            PROMOCION, new Reglas("tarjetas promocionales", 6, true, 40, 100));
    static final int MAX_TEXTO_BOTON = 30;
    static final int MAX_ENLACE = 500;

    private final IBannerSitioDAO bannerDAO;
    private final ImagenesPublicas imagenes;
    private final Clock reloj;

    public BannerSitioBO(IBannerSitioDAO bannerDAO, ImagenesPublicas imagenes, Clock reloj) {
        this.bannerDAO = bannerDAO;
        this.imagenes = imagenes;
        this.reloj = reloj;
    }

    @Override
    public List<BannerDTO> listarBanners(String ubicacion) {
        return bannerDAO.obtenerPorUbicacion(ubicacion(ubicacion)).stream().map(ContenidoMapper::aBannerDTO).toList();
    }

    @Override
    public List<BannerDTO> listarActivos(String ubicacion) {
        return bannerDAO.obtenerActivosPorUbicacion(ubicacion(ubicacion)).stream().map(ContenidoMapper::aBannerDTO).toList();
    }

    @Override
    @Transactional
    public BannerDTO crearBanner(GuardarBannerPeticionDTO peticion, ArchivoImagen imagen, ArchivoImagen imagenMovil) {
        if (peticion == null) throw invalido("Faltan los datos del banner");
        var ubicacion = ubicacion(peticion.ubicacion());
        var reglas = REGLAS.get(ubicacion);
        var existentes = bannerDAO.obtenerPorUbicacion(ubicacion);
        if (existentes.size() >= reglas.maximo())
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS,
                    "Puedes tener máximo " + reglas.maximo() + " " + reglas.nombre() + ". Elimina uno para agregar otro.");
        validarImagen(ubicacion, imagen, false);
        validarImagenMovil(ubicacion, imagenMovil, peticion);
        var banner = new BannerSitio();
        banner.setUbicacion(ubicacion);
        aplicarTextos(banner, peticion, reglas);
        banner.setActivo(peticion.activo() == null || peticion.activo());
        banner.setOrden(existentes.stream().map(BannerSitio::getOrden).filter(o -> o != null).max(Integer::compare).orElse(0) + 1);
        banner.setFechaActualizacion(OffsetDateTime.now(reloj));
        if (imagen != null) banner.setImagenUrl(imagenes.subir(imagen));
        if (imagenMovil != null) banner.setImagenMovilUrl(imagenes.subir(imagenMovil));
        return ContenidoMapper.aBannerDTO(bannerDAO.guardar(banner));
    }

    @Override
    @Transactional
    public BannerDTO editarBanner(Long idBanner, GuardarBannerPeticionDTO peticion, ArchivoImagen imagen, ArchivoImagen imagenMovil) {
        if (peticion == null) throw invalido("Faltan los datos del banner");
        var banner = banner(idBanner);
        var reglas = REGLAS.get(banner.getUbicacion());
        if (reglas == null) throw invalido("Ubicación de banner desconocida");
        validarImagen(banner.getUbicacion(), imagen, banner.getImagenUrl() != null);
        validarImagenMovil(banner.getUbicacion(), imagenMovil, peticion);
        var imagenAnterior = banner.getImagenUrl();
        var imagenMovilAnterior = banner.getImagenMovilUrl();
        aplicarTextos(banner, peticion, reglas);
        if (peticion.activo() != null) banner.setActivo(peticion.activo());
        if (imagen != null) banner.setImagenUrl(imagenes.subir(imagen));
        if (imagenMovil != null) banner.setImagenMovilUrl(imagenes.subir(imagenMovil));
        else if (Boolean.TRUE.equals(peticion.quitarImagenMovil())) banner.setImagenMovilUrl(null);
        banner.setFechaActualizacion(OffsetDateTime.now(reloj));
        var guardado = bannerDAO.guardar(banner);
        if (imagenAnterior != null && !imagenAnterior.equals(guardado.getImagenUrl())) retirarSiNoSeUsa(imagenAnterior);
        if (imagenMovilAnterior != null && !imagenMovilAnterior.equals(guardado.getImagenMovilUrl())) retirarSiNoSeUsa(imagenMovilAnterior);
        return ContenidoMapper.aBannerDTO(guardado);
    }

    @Override
    @Transactional
    public void eliminarBanner(Long idBanner) {
        var banner = banner(idBanner);
        var imagen = banner.getImagenUrl();
        var imagenMovil = banner.getImagenMovilUrl();
        bannerDAO.eliminar(banner);
        if (imagen != null) retirarSiNoSeUsa(imagen);
        if (imagenMovil != null) retirarSiNoSeUsa(imagenMovil);
    }

    @Override
    @Transactional
    public List<BannerDTO> ordenarBanners(String ubicacion, List<Long> ids) {
        var banners = bannerDAO.obtenerPorUbicacion(ubicacion(ubicacion));
        var porId = banners.stream().collect(Collectors.toMap(BannerSitio::getId, Function.identity()));
        if (ids == null || ids.size() != banners.size() || new HashSet<>(ids).size() != ids.size() || !porId.keySet().containsAll(ids))
            throw invalido("El orden no coincide con los banners actuales. Recarga la página e intenta de nuevo.");
        var ahora = OffsetDateTime.now(reloj);
        for (int i = 0; i < ids.size(); i++) {
            var banner = porId.get(ids.get(i));
            if (banner.getOrden() == null || banner.getOrden() != i + 1) {
                banner.setOrden(i + 1);
                banner.setFechaActualizacion(ahora);
                bannerDAO.guardar(banner);
            }
        }
        return ids.stream().map(porId::get).map(ContenidoMapper::aBannerDTO).toList();
    }

    // ===== Reglas =====

    private void aplicarTextos(BannerSitio banner, GuardarBannerPeticionDTO peticion, Reglas reglas) {
        var titulo = texto(peticion.titulo(), reglas.maxTitulo(), "El título");
        if (reglas.tituloObligatorio() && titulo == null) throw invalido("Escribe el título de la tarjeta");
        var textoBoton = texto(peticion.textoBoton(), MAX_TEXTO_BOTON, "El texto del botón");
        var enlace = enlace(peticion.enlace());
        if (textoBoton != null && enlace == null) throw invalido("Indica a dónde lleva el botón");
        banner.setTitulo(titulo);
        banner.setSubtitulo(texto(peticion.subtitulo(), reglas.maxSubtitulo(), "El subtítulo"));
        banner.setTextoBoton(textoBoton);
        banner.setEnlace(enlace);
    }

    private void validarImagen(String ubicacion, ArchivoImagen imagen, boolean yaTieneImagen) {
        if (PROMOCION.equals(ubicacion) && imagen != null) throw invalido("Las tarjetas promocionales no llevan foto");
        if (CARRUSEL.equals(ubicacion) && imagen == null && !yaTieneImagen) throw invalido("Sube la foto del slide");
        if (imagen != null) imagenes.validar(imagen);
    }

    /** Solo los slides del carrusel llevan foto de celular; subirla y quitarla a la vez no tiene sentido. */
    private void validarImagenMovil(String ubicacion, ArchivoImagen imagenMovil, GuardarBannerPeticionDTO peticion) {
        if (imagenMovil == null) return;
        if (PROMOCION.equals(ubicacion)) throw invalido("Las tarjetas promocionales no llevan foto");
        if (Boolean.TRUE.equals(peticion.quitarImagenMovil()))
            throw invalido("Sube una foto de celular nueva o quita la actual, no ambas");
        imagenes.validar(imagenMovil);
    }

    /** Ruta de la tienda («/categoria/caps») o dirección https completa. Vacío = sin enlace. */
    static String enlace(String valor) {
        if (valor == null || valor.isBlank()) return null;
        var enlace = valor.trim();
        if (enlace.length() > MAX_ENLACE) throw invalido("El enlace es demasiado largo");
        if (enlace.chars().anyMatch(Character::isWhitespace)) throw invalido("El enlace no debe llevar espacios");
        if (enlace.startsWith("/") && !enlace.startsWith("//")) return enlace;
        try {
            var uri = URI.create(enlace);
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && !uri.getHost().isBlank()) return enlace;
        } catch (IllegalArgumentException e) {
            // cae al mensaje de abajo
        }
        throw invalido("El enlace debe ser una ruta de la tienda (por ejemplo /categoria/caps) o una dirección que empiece con https://");
    }

    private void retirarSiNoSeUsa(String url) {
        if (!bannerDAO.imagenEnUso(url)) imagenes.retirarAlConfirmar(url);
    }

    private BannerSitio banner(Long idBanner) {
        if (idBanner == null) throw invalido("Banner inválido");
        return bannerDAO.obtenerPorId(idBanner)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "El banner ya no existe"));
    }

    static String ubicacion(String valor) {
        var ubicacion = valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
        if (!REGLAS.containsKey(ubicacion)) throw invalido("Ubicación de banner inválida: usa CARRUSEL o PROMOCION");
        return ubicacion;
    }

    private static String texto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) return null;
        var texto = valor.trim().replaceAll("\\s+", " ");
        if (texto.length() > maximo) throw invalido(campo + " debe tener máximo " + maximo + " caracteres");
        return texto;
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }
}
