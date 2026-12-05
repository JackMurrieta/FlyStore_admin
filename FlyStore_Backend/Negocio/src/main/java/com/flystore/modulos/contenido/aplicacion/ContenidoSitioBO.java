package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.contenido.TextosSitioDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.persistencia.dao.interfaces.IContenidoSitioDAO;
import com.flystore.persistencia.entidades.ContenidoSitio;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Contenido del sitio · Textos por clave del inicio y del pie de página. */
@Service
@Transactional(readOnly = true)
public class ContenidoSitioBO implements IContenidoSitioBO {

    public static final String LINEAS_TITULO = "inicio.lineas.titulo";
    public static final String LINEAS_SUBTITULO = "inicio.lineas.subtitulo";
    public static final String TIENDA_DESCRIPCION = "tienda.descripcion";
    public static final String CONTACTO_CORREO = "contacto.correo";
    public static final String CONTACTO_WHATSAPP = "contacto.whatsapp";
    public static final String CONTACTO_CIUDAD = "contacto.ciudad";

    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern WHATSAPP = Pattern.compile("^[0-9]{10,15}$");

    /** Claves permitidas, en el orden en que se devuelven, con su validación (recibe el texto ya recortado). */
    static final Map<String, UnaryOperator<String>> CLAVES = claves();

    private final IContenidoSitioDAO contenidoDAO;
    private final Clock reloj;

    public ContenidoSitioBO(IContenidoSitioDAO contenidoDAO, Clock reloj) {
        this.contenidoDAO = contenidoDAO;
        this.reloj = reloj;
    }

    @Override
    public TextosSitioDTO obtenerTextos() {
        var guardados = new LinkedHashMap<String, String>();
        contenidoDAO.obtenerTodos().forEach(c -> guardados.put(c.getClave(), c.getValor()));
        var textos = new LinkedHashMap<String, String>();
        CLAVES.keySet().forEach(clave -> textos.put(clave, guardados.get(clave) == null ? "" : guardados.get(clave)));
        return new TextosSitioDTO(textos);
    }

    @Override
    @Transactional
    public TextosSitioDTO guardarTextos(TextosSitioDTO peticion) {
        if (peticion == null || peticion.textos() == null || peticion.textos().isEmpty())
            throw invalido("No hay textos para guardar");
        // Primero se valida todo: si una clave falla no se guarda ninguna.
        var limpios = new LinkedHashMap<String, String>();
        peticion.textos().forEach((clave, valor) -> {
            var regla = CLAVES.get(clave);
            if (regla == null) throw invalido("No se puede editar el texto «" + clave + "»");
            var texto = valor == null ? "" : valor.trim();
            limpios.put(clave, texto.isEmpty() ? "" : regla.apply(texto));
        });
        limpios.forEach(this::escribir);
        return obtenerTextos();
    }

    @Override
    public Map<String, String> obtenerValores(String prefijo) {
        var valores = new LinkedHashMap<String, String>();
        if (prefijo == null || prefijo.isBlank()) return valores;
        contenidoDAO.obtenerTodos().stream()
                .filter(c -> c.getClave() != null && c.getClave().startsWith(prefijo))
                .forEach(c -> valores.put(c.getClave(), c.getValor() == null ? "" : c.getValor()));
        return valores;
    }

    @Override
    @Transactional
    public void guardarValor(String clave, String valor) {
        if (clave == null || clave.isBlank()) throw invalido("Falta la clave del contenido");
        escribir(clave, valor == null ? "" : valor);
    }

    /** Guarda solo si el valor cambió. */
    private void escribir(String clave, String valor) {
        var contenido = contenidoDAO.obtenerPorClave(clave).orElseGet(() -> {
            var nuevo = new ContenidoSitio();
            nuevo.setClave(clave);
            return nuevo;
        });
        if (valor.equals(contenido.getValor())) return;
        contenido.setValor(valor);
        contenido.setFechaActualizacion(OffsetDateTime.now(reloj));
        contenidoDAO.guardar(contenido);
    }

    private static Map<String, UnaryOperator<String>> claves() {
        var claves = new LinkedHashMap<String, UnaryOperator<String>>();
        claves.put(LINEAS_TITULO, largo(80, "El título de las líneas"));
        claves.put(LINEAS_SUBTITULO, largo(160, "El subtítulo de las líneas"));
        claves.put(TIENDA_DESCRIPCION, largo(200, "La descripción de la tienda"));
        claves.put(CONTACTO_CORREO, texto -> {
            var correo = largo(120, "El correo").apply(texto).toLowerCase(java.util.Locale.ROOT);
            if (!CORREO.matcher(correo).matches()) throw invalido("Escribe un correo válido");
            return correo;
        });
        claves.put(CONTACTO_WHATSAPP, texto -> {
            // Se aceptan espacios, guiones, paréntesis y «+»; se guardan solo los dígitos (lada de país + número).
            var digitos = texto.replaceAll("[\\s()+-]", "");
            if (!WHATSAPP.matcher(digitos).matches())
                throw invalido("El WhatsApp debe tener de 10 a 15 dígitos con lada de país, por ejemplo 52 644 123 4567");
            return digitos;
        });
        claves.put(CONTACTO_CIUDAD, largo(120, "La ciudad"));
        return java.util.Collections.unmodifiableMap(claves);
    }

    private static UnaryOperator<String> largo(int maximo, String campo) {
        return texto -> {
            var limpio = texto.replaceAll("[ \\t]+", " ");
            if (limpio.length() > maximo) throw invalido(campo + " debe tener máximo " + maximo + " caracteres");
            return limpio;
        };
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }
}
