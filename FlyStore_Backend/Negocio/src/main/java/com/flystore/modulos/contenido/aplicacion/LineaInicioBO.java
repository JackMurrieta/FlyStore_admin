package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.GuardarLineaPeticionDTO;
import com.flystore.contratos.contenido.LineaInicioDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.persistencia.dao.interfaces.ICategoriaDAO;
import com.flystore.persistencia.entidades.Categoria;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Contenido del sitio · Tarjetas de las líneas del inicio (Gorras, Perfumes, Tenis, Ropa).
 * Claves en contenido_sitio por línea: linea.{clave}.titulo, linea.{clave}.descripcion y
 * linea.{clave}.imagen_movil, donde {clave} es el nombre de la categoría en minúsculas (caps, essence…).
 */
@Service
@Transactional(readOnly = true)
public class LineaInicioBO implements ILineaInicioBO {

    static final String PREFIJO = "linea.";
    static final int MAX_TITULO = 40;
    static final int MAX_DESCRIPCION = 100;

    private final ICategoriaDAO categoriaDAO;
    private final IContenidoSitioBO contenidoBO;
    private final ImagenesPublicas imagenes;

    public LineaInicioBO(ICategoriaDAO categoriaDAO, IContenidoSitioBO contenidoBO, ImagenesPublicas imagenes) {
        this.categoriaDAO = categoriaDAO;
        this.contenidoBO = contenidoBO;
        this.imagenes = imagenes;
    }

    @Override
    public List<LineaInicioDTO> listarLineas() {
        var valores = contenidoBO.obtenerValores(PREFIJO);
        return categoriaDAO.obtenerTodas().stream().map(c -> aDTO(c, valores)).toList();
    }

    @Override
    @Transactional
    public LineaInicioDTO editarLinea(Long idCategoria, GuardarLineaPeticionDTO peticion, ArchivoImagen imagen, ArchivoImagen imagenMovil) {
        if (peticion == null) throw invalido("Faltan los datos de la línea");
        if (idCategoria == null) throw invalido("Línea inválida");
        var categoria = categoriaDAO.obtenerPorId(idCategoria)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "La línea ya no existe"));
        var clave = clave(categoria.getNombre());
        if (clave.isEmpty()) throw invalido("La línea no tiene nombre");
        var titulo = texto(peticion.titulo(), MAX_TITULO, "El título");
        var descripcion = texto(peticion.descripcion(), MAX_DESCRIPCION, "La descripción");
        boolean quitarImagen = Boolean.TRUE.equals(peticion.quitarImagen());
        boolean quitarMovil = Boolean.TRUE.equals(peticion.quitarImagenMovil());
        if (imagen != null && quitarImagen) throw invalido("Sube una foto nueva o quita la actual, no ambas");
        if (imagenMovil != null && quitarMovil) throw invalido("Sube una foto de celular nueva o quita la actual, no ambas");
        if (imagen != null) imagenes.validar(imagen);
        if (imagenMovil != null) imagenes.validar(imagenMovil);

        var valores = contenidoBO.obtenerValores(PREFIJO);
        var imagenAnterior = categoria.getLogoUrl();
        var movilAnterior = vacioANull(valores.get(claveDe(clave, "imagen_movil")));

        contenidoBO.guardarValor(claveDe(clave, "titulo"), titulo);
        contenidoBO.guardarValor(claveDe(clave, "descripcion"), descripcion);
        if (imagen != null || quitarImagen) {
            categoria.setLogoUrl(imagen != null ? imagenes.subir(imagen) : null);
            categoria = categoriaDAO.guardar(categoria);
            if (imagenAnterior != null && !imagenAnterior.equals(categoria.getLogoUrl())) imagenes.retirarAlConfirmar(imagenAnterior);
        }
        if (imagenMovil != null || quitarMovil) {
            var nueva = imagenMovil != null ? imagenes.subir(imagenMovil) : "";
            contenidoBO.guardarValor(claveDe(clave, "imagen_movil"), nueva);
            if (movilAnterior != null && !movilAnterior.equals(nueva)) imagenes.retirarAlConfirmar(movilAnterior);
        }
        return aDTO(categoria, contenidoBO.obtenerValores(PREFIJO));
    }

    private static LineaInicioDTO aDTO(Categoria categoria, Map<String, String> valores) {
        var clave = clave(categoria.getNombre());
        return new LineaInicioDTO(categoria.getId(), clave, categoria.getNombre() == null ? "" : categoria.getNombre().trim(),
                valores.getOrDefault(claveDe(clave, "titulo"), ""),
                valores.getOrDefault(claveDe(clave, "descripcion"), ""),
                vacioANull(categoria.getLogoUrl()),
                vacioANull(valores.get(claveDe(clave, "imagen_movil"))));
    }

    /** «ESSENCE » → «essence»; «Gorras de prueba» → «gorras-de-prueba». */
    static String clave(String nombre) {
        return nombre == null ? "" : nombre.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
    }

    private static String claveDe(String clave, String campo) {
        return PREFIJO + clave + "." + campo;
    }

    private static String texto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) return "";
        var texto = valor.trim().replaceAll("\\s+", " ");
        if (texto.length() > maximo) throw invalido(campo + " debe tener máximo " + maximo + " caracteres");
        return texto;
    }

    private static String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor;
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }
}
