package com.flystore.modulos.gestionarventa.aplicacion;

import com.flystore.contratos.administrardescuentos.CodigoDescuentoAdminDTO;
import com.flystore.contratos.administrardescuentos.GuardarCodigoDescuentoPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.persistencia.dao.interfaces.ICodigoDescuentoDAO;
import com.flystore.modulos.catalogo.aplicacion.mappers.ProductoReferenciaMapper;
import com.flystore.persistencia.entidades.CodigoDescuento;
import com.flystore.persistencia.entidades.Producto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.TreeSet;

/** Validación y conteo de usos de los códigos de descuento. */
@Service
public class CodigoDescuentoBO implements ICodigoDescuentoBO {

    static final String CODIGO_NO_VALIDO = "El código no es válido";
    private static final Pattern TEXTO_CODIGO = Pattern.compile("[A-Z0-9_-]{3,30}");
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("100000");
    private static final int MAX_USOS = 1_000_000;

    private final ICodigoDescuentoDAO codigoDescuentoDAO;
    private final Clock reloj;

    public CodigoDescuentoBO(ICodigoDescuentoDAO codigoDescuentoDAO, Clock reloj) {
        this.codigoDescuentoDAO = codigoDescuentoDAO;
        this.reloj = reloj;
    }

    @Override
    @Transactional(readOnly = true)
    public CodigoDescuento validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Escribe un código");
        var encontrado = codigoDescuentoDAO.obtenerPorCodigo(codigo.trim())
                .orElseThrow(() -> new NegocioException(TipoError.DATOS_INVALIDOS, CODIGO_NO_VALIDO));
        validarVigenciaYUsos(encontrado, LocalDate.now(reloj));
        return encontrado;
    }

    @Override
    public void validarVigenciaYUsos(CodigoDescuento codigo, LocalDate hoy) {
        if (!Boolean.TRUE.equals(codigo.getActivo()) || codigo.getMontoFijo() == null
                || codigo.getMontoFijo().compareTo(BigDecimal.ZERO) <= 0)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, CODIGO_NO_VALIDO);
        if (codigo.getFechaInicio() != null && hoy.isBefore(codigo.getFechaInicio()))
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El código todavía no está vigente");
        if (codigo.getFechaFin() != null && hoy.isAfter(codigo.getFechaFin()))
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El código ya venció");
        if (codigo.getLimiteUsos() != null && usos(codigo) >= codigo.getLimiteUsos())
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El código ya alcanzó su límite de usos");
    }

    @Override
    public boolean esVigente(CodigoDescuento codigo, LocalDate hoy) {
        try {
            validarVigenciaYUsos(codigo, hoy);
            return true;
        } catch (NegocioException e) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> obtenerProductosAplicables(CodigoDescuento codigo) {
        return new HashSet<>(codigoDescuentoDAO.obtenerIdsProductosAplicables(codigo.getId()));
    }

    @Override
    @Transactional
    public void registrarUso(Collection<CodigoDescuento> codigos) {
        var hoy = LocalDate.now(reloj);
        // Orden fijo de bloqueo para que dos registros simultáneos no se bloqueen mutuamente.
        for (var id : ids(codigos)) {
            var codigo = codigoDescuentoDAO.bloquearPorId(id)
                    .orElseThrow(() -> new NegocioException(TipoError.DATOS_INVALIDOS, CODIGO_NO_VALIDO));
            try {
                validarVigenciaYUsos(codigo, hoy);
            } catch (NegocioException e) {
                throw new NegocioException(TipoError.DATOS_INVALIDOS,
                        "El código " + codigo.getCodigo() + " ya no se puede usar. Vuelve al carrito para ver el total actualizado.");
            }
            codigo.setUsosActuales(usos(codigo) + 1);
        }
    }

    @Override
    @Transactional
    public void liberarUso(Collection<CodigoDescuento> codigos) {
        for (var id : ids(codigos)) {
            codigoDescuentoDAO.bloquearPorId(id).ifPresent(codigo -> codigo.setUsosActuales(Math.max(0, usos(codigo) - 1)));
        }
    }

    // ===== Administrar códigos de descuento =====

    @Override
    @Transactional(readOnly = true)
    public List<CodigoDescuentoAdminDTO> listarCodigos() {
        var codigos = codigoDescuentoDAO.obtenerTodos();
        var productos = codigoDescuentoDAO.obtenerProductosPorCodigo(codigos.stream().map(CodigoDescuento::getId).toList());
        var hoy = LocalDate.now(reloj);
        return codigos.stream().map(c -> aDTO(c, productos.getOrDefault(c.getId(), List.of()), hoy)).toList();
    }

    @Override
    @Transactional
    public CodigoDescuentoAdminDTO crearCodigo(GuardarCodigoDescuentoPeticionDTO peticion) {
        var hoy = LocalDate.now(reloj);
        var codigo = new CodigoDescuento();
        codigo.setUsosActuales(0);
        codigo.setFechaCreacion(hoy);
        aplicarDatos(codigo, peticion, null, hoy);
        var guardado = codigoDescuentoDAO.guardar(codigo);
        ligarProductos(guardado, peticion.productos());
        return aDTO(guardado, productosDe(guardado), hoy);
    }

    @Override
    @Transactional
    public CodigoDescuentoAdminDTO editarCodigo(Long idCodigo, GuardarCodigoDescuentoPeticionDTO peticion) {
        var hoy = LocalDate.now(reloj);
        var codigo = codigoAdmin(idCodigo);
        aplicarDatos(codigo, peticion, idCodigo, hoy);
        if (codigo.getLimiteUsos() != null && codigo.getLimiteUsos() < usos(codigo))
            throw invalido("El límite no puede ser menor que los " + usos(codigo) + " usos que ya tiene el código");
        var guardado = codigoDescuentoDAO.guardar(codigo);
        ligarProductos(guardado, peticion.productos());
        return aDTO(guardado, productosDe(guardado), hoy);
    }

    @Override
    @Transactional
    public CodigoDescuentoAdminDTO cambiarEstadoCodigo(Long idCodigo, boolean activo) {
        var codigo = codigoAdmin(idCodigo);
        codigo.setActivo(activo);
        var guardado = codigoDescuentoDAO.guardar(codigo);
        return aDTO(guardado, productosDe(guardado), LocalDate.now(reloj));
    }

    private void aplicarDatos(CodigoDescuento codigo, GuardarCodigoDescuentoPeticionDTO peticion, Long idCodigo, LocalDate hoy) {
        if (peticion == null) throw invalido("Escribe los datos del código");
        var texto = peticion.codigo() == null ? "" : peticion.codigo().trim().toUpperCase(Locale.ROOT);
        if (!TEXTO_CODIGO.matcher(texto).matches())
            throw invalido("El código debe tener de 3 a 30 letras, números, guiones o guiones bajos, sin espacios");
        if (codigoDescuentoDAO.existeOtroConCodigo(texto, idCodigo))
            throw new NegocioException(TipoError.RECURSO_YA_EXISTE, "Ya existe un código " + texto);
        var monto = peticion.montoPorPieza();
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) throw invalido("El descuento por pieza debe ser mayor a $0");
        if (monto.compareTo(MONTO_MAXIMO) > 0 || monto.stripTrailingZeros().scale() > 2)
            throw invalido("Escribe un descuento válido, con máximo dos decimales");
        var inicio = fecha(peticion.fechaInicio(), "inicio");
        var fin = fecha(peticion.fechaFin(), "fin");
        if (inicio == null && idCodigo == null) inicio = hoy;
        if (inicio != null && fin != null && fin.isBefore(inicio)) throw invalido("La fecha de fin debe ser igual o posterior a la de inicio");
        var limite = peticion.limiteUsos();
        if (limite != null && (limite < 1 || limite > MAX_USOS)) throw invalido("El límite de usos debe ser de 1 a " + MAX_USOS);
        if (peticion.productos() == null || peticion.productos().stream().noneMatch(Objects::nonNull))
            throw invalido("Elige al menos un producto");
        codigo.setCodigo(texto);
        codigo.setMontoFijo(monto.setScale(2, java.math.RoundingMode.UNNECESSARY));
        codigo.setFechaInicio(inicio);
        codigo.setFechaFin(fin);
        codigo.setLimiteUsos(limite);
        // Al editar sin indicar el estado se conserva el actual.
        if (peticion.activo() != null || idCodigo == null) codigo.setActivo(peticion.activo() == null || peticion.activo());
    }

    private void ligarProductos(CodigoDescuento codigo, List<Long> productos) {
        var ids = new LinkedHashSet<Long>();
        productos.stream().filter(Objects::nonNull).forEach(ids::add);
        if (codigoDescuentoDAO.reemplazarProductos(codigo, ids) != ids.size())
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS, "Alguno de los productos elegidos ya no existe; vuelve a elegirlos");
    }

    private List<Producto> productosDe(CodigoDescuento codigo) {
        return codigoDescuentoDAO.obtenerProductosPorCodigo(List.of(codigo.getId())).getOrDefault(codigo.getId(), List.of());
    }

    private CodigoDescuento codigoAdmin(Long idCodigo) {
        if (idCodigo == null) throw invalido("Código inválido");
        return codigoDescuentoDAO.obtenerPorId(idCodigo)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "El código ya no existe"));
    }

    private CodigoDescuentoAdminDTO aDTO(CodigoDescuento codigo, List<Producto> productos, LocalDate hoy) {
        return new CodigoDescuentoAdminDTO(codigo.getId(), codigo.getCodigo(), codigo.getMontoFijo(),
                texto(codigo.getFechaInicio()), texto(codigo.getFechaFin()), codigo.getLimiteUsos(), usos(codigo),
                Boolean.TRUE.equals(codigo.getActivo()), texto(codigo.getFechaCreacion()), vigencia(codigo, hoy),
                productos.stream().map(ProductoReferenciaMapper::aDTO).toList());
    }

    /** VIGENTE, PROGRAMADO, VENCIDO, AGOTADO o INACTIVO. */
    static String vigencia(CodigoDescuento codigo, LocalDate hoy) {
        if (!Boolean.TRUE.equals(codigo.getActivo())) return "INACTIVO";
        if (codigo.getFechaInicio() != null && hoy.isBefore(codigo.getFechaInicio())) return "PROGRAMADO";
        if (codigo.getFechaFin() != null && hoy.isAfter(codigo.getFechaFin())) return "VENCIDO";
        if (codigo.getLimiteUsos() != null && usos(codigo) >= codigo.getLimiteUsos()) return "AGOTADO";
        return "VIGENTE";
    }

    private static LocalDate fecha(String valor, String cual) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            throw invalido("La fecha de " + cual + " debe tener el formato AAAA-MM-DD");
        }
    }

    private static String texto(LocalDate fecha) {
        return fecha == null ? null : fecha.toString();
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }

    private static int usos(CodigoDescuento codigo) {
        return codigo.getUsosActuales() == null ? 0 : codigo.getUsosActuales();
    }

    private static Set<Long> ids(Collection<CodigoDescuento> codigos) {
        var ids = new TreeSet<Long>();
        codigos.stream().filter(Objects::nonNull).map(CodigoDescuento::getId).filter(Objects::nonNull).forEach(ids::add);
        return ids;
    }
}
