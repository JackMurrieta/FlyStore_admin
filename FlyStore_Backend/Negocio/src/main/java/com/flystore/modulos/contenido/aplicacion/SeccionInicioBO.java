package com.flystore.modulos.contenido.aplicacion;

import com.flystore.contratos.catalogo.ProductoTarjetaDTO;
import com.flystore.contratos.contenido.GuardarSeccionInicioPeticionDTO;
import com.flystore.contratos.contenido.SeccionInicioAdminDTO;
import com.flystore.contratos.contenido.SeccionProductosDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ICatalogoBO;
import com.flystore.modulos.contenido.aplicacion.mappers.ContenidoMapper;
import com.flystore.persistencia.dao.interfaces.ISeccionInicioDAO;
import com.flystore.persistencia.entidades.Producto;
import com.flystore.persistencia.entidades.SeccionInicio;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Contenido del sitio · Filas de productos elegidos a mano en el inicio. */
@Service
@Transactional(readOnly = true)
public class SeccionInicioBO implements ISeccionInicioBO {

    static final int MAX_SECCIONES = 10;
    static final int MAX_PRODUCTOS = 12;
    static final int MAX_TITULO = 60;
    static final int MAX_SUBTITULO = 160;

    private final ISeccionInicioDAO seccionDAO;
    private final ICatalogoBO catalogoBO;
    private final Clock reloj;

    public SeccionInicioBO(ISeccionInicioDAO seccionDAO, ICatalogoBO catalogoBO, Clock reloj) {
        this.seccionDAO = seccionDAO;
        this.catalogoBO = catalogoBO;
        this.reloj = reloj;
    }

    @Override
    public List<SeccionInicioAdminDTO> listarSecciones() {
        return aDTOs(seccionDAO.obtenerTodas());
    }

    @Override
    @Transactional
    public SeccionInicioAdminDTO crearSeccion(GuardarSeccionInicioPeticionDTO peticion) {
        if (peticion == null) throw invalido("Faltan los datos de la fila");
        var existentes = seccionDAO.obtenerTodas();
        if (existentes.size() >= MAX_SECCIONES)
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS,
                    "Puedes tener máximo " + MAX_SECCIONES + " filas de productos. Elimina una para agregar otra.");
        var productos = productos(peticion.productos());
        var seccion = new SeccionInicio();
        aplicarTextos(seccion, peticion);
        seccion.setActivo(peticion.activo() == null || peticion.activo());
        seccion.setOrden(existentes.stream().map(SeccionInicio::getOrden).filter(Objects::nonNull).max(Integer::compare).orElse(0) + 1);
        seccion.setFechaActualizacion(OffsetDateTime.now(reloj));
        var guardada = seccionDAO.guardar(seccion);
        if (productos != null) ligarProductos(guardada, productos);
        return aDTO(guardada);
    }

    @Override
    @Transactional
    public SeccionInicioAdminDTO editarSeccion(Long idSeccion, GuardarSeccionInicioPeticionDTO peticion) {
        if (peticion == null) throw invalido("Faltan los datos de la fila");
        var seccion = seccion(idSeccion);
        var productos = productos(peticion.productos());
        aplicarTextos(seccion, peticion);
        if (peticion.activo() != null) seccion.setActivo(peticion.activo());
        seccion.setFechaActualizacion(OffsetDateTime.now(reloj));
        var guardada = seccionDAO.guardar(seccion);
        if (productos != null) ligarProductos(guardada, productos);
        return aDTO(guardada);
    }

    @Override
    @Transactional
    public void eliminarSeccion(Long idSeccion) {
        seccionDAO.eliminar(seccion(idSeccion));
    }

    @Override
    @Transactional
    public List<SeccionInicioAdminDTO> ordenarSecciones(List<Long> ids) {
        var secciones = seccionDAO.obtenerTodas();
        var porId = secciones.stream().collect(Collectors.toMap(SeccionInicio::getId, Function.identity()));
        if (ids == null || ids.size() != secciones.size() || new HashSet<>(ids).size() != ids.size() || !porId.keySet().containsAll(ids))
            throw invalido("El orden no coincide con las filas actuales. Recarga la página e intenta de nuevo.");
        var ahora = OffsetDateTime.now(reloj);
        for (int i = 0; i < ids.size(); i++) {
            var seccion = porId.get(ids.get(i));
            if (seccion.getOrden() == null || seccion.getOrden() != i + 1) {
                seccion.setOrden(i + 1);
                seccion.setFechaActualizacion(ahora);
                seccionDAO.guardar(seccion);
            }
        }
        return aDTOs(ids.stream().map(porId::get).toList());
    }

    @Override
    public List<SeccionProductosDTO> obtenerSeccionesPublicas(UUID authId) {
        var secciones = seccionDAO.obtenerActivas();
        if (secciones.isEmpty()) return List.of();
        var productos = seccionDAO.obtenerProductosPorSeccion(secciones.stream().map(SeccionInicio::getId).toList());
        // Una sola consulta de tarjetas para todas las filas; un producto puede estar en varias.
        var ids = productos.values().stream().flatMap(List::stream).map(Producto::getId).distinct().toList();
        Map<Long, ProductoTarjetaDTO> tarjetas = catalogoBO.obtenerTarjetas(ids, authId).stream()
                .collect(Collectors.toMap(ProductoTarjetaDTO::idProducto, Function.identity(), (a, b) -> a));
        return secciones.stream()
                .map(s -> new SeccionProductosDTO(s.getId(), s.getTitulo(), s.getSubtitulo(),
                        productos.getOrDefault(s.getId(), List.of()).stream()
                                .map(p -> tarjetas.get(p.getId())).filter(Objects::nonNull).toList()))
                .filter(s -> !s.productos().isEmpty())
                .toList();
    }

    // ===== Reglas =====

    private void aplicarTextos(SeccionInicio seccion, GuardarSeccionInicioPeticionDTO peticion) {
        var titulo = texto(peticion.titulo(), MAX_TITULO, "El título");
        if (titulo == null) throw invalido("Escribe el título de la fila");
        seccion.setTitulo(titulo);
        seccion.setSubtitulo(texto(peticion.subtitulo(), MAX_SUBTITULO, "El subtítulo"));
    }

    /** @return ids sin repetir en el orden elegido; null si la petición no trae lista (no se cambian). */
    private static List<Long> productos(List<Long> ids) {
        if (ids == null) return null;
        if (ids.stream().anyMatch(Objects::isNull)) throw invalido("Hay un producto inválido en la fila");
        var unicos = List.copyOf(new LinkedHashSet<>(ids));
        if (unicos.size() > MAX_PRODUCTOS) throw invalido("Elige máximo " + MAX_PRODUCTOS + " productos por fila");
        return unicos;
    }

    private void ligarProductos(SeccionInicio seccion, List<Long> ids) {
        if (seccionDAO.reemplazarProductos(seccion, ids) != ids.size())
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS,
                    "Alguno de los productos elegidos ya no existe. Recarga la página e intenta de nuevo.");
    }

    private SeccionInicio seccion(Long idSeccion) {
        if (idSeccion == null) throw invalido("Fila inválida");
        return seccionDAO.obtenerPorId(idSeccion)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "La fila ya no existe"));
    }

    private SeccionInicioAdminDTO aDTO(SeccionInicio seccion) {
        return aDTOs(List.of(seccion)).get(0);
    }

    private List<SeccionInicioAdminDTO> aDTOs(List<SeccionInicio> secciones) {
        if (secciones.isEmpty()) return List.of();
        var productos = seccionDAO.obtenerProductosPorSeccion(secciones.stream().map(SeccionInicio::getId).toList());
        return secciones.stream().map(s -> ContenidoMapper.aSeccionAdminDTO(s, productos.getOrDefault(s.getId(), List.of()))).toList();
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
