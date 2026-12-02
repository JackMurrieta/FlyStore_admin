package com.flystore.modulos.catalogo.aplicacion;

import com.flystore.contratos.administrarmarcas.GuardarMarcaPeticionDTO;
import com.flystore.contratos.administrarmarcas.MarcaAdminDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.persistencia.dao.interfaces.IMarcaDAO;
import com.flystore.persistencia.entidades.Marca;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Administrar marcas. El logo se guarda en Storage; la marca guarda su URL. */
@Service
@Transactional(readOnly = true)
public class MarcaBO implements IMarcaBO {

    static final int MAX_NOMBRE = 60;

    private final IMarcaDAO marcaDAO;
    private final ImagenesPublicas imagenes;

    public MarcaBO(IMarcaDAO marcaDAO, ImagenesPublicas imagenes) {
        this.marcaDAO = marcaDAO;
        this.imagenes = imagenes;
    }

    @Override
    public List<MarcaAdminDTO> listarMarcas() {
        var productos = marcaDAO.contarProductosPorMarca();
        return marcaDAO.obtenerTodas().stream().map(m -> aDTO(m, productos)).toList();
    }

    @Override
    @Transactional
    public MarcaAdminDTO crearMarca(GuardarMarcaPeticionDTO peticion, ArchivoImagen logo) {
        var nombre = nombre(peticion, null);
        if (logo != null) imagenes.validar(logo);
        var marca = new Marca();
        marca.setNombre(nombre);
        marca.setActivo(peticion.activo() == null || peticion.activo());
        if (logo != null) marca.setLogoUrl(imagenes.subir(logo));
        var guardada = marcaDAO.guardar(marca);
        return aDTO(guardada, Map.of());
    }

    @Override
    @Transactional
    public MarcaAdminDTO editarMarca(Long idMarca, GuardarMarcaPeticionDTO peticion, ArchivoImagen logo) {
        var marca = marca(idMarca);
        var nombre = nombre(peticion, idMarca);
        if (logo != null) imagenes.validar(logo);
        var logoAnterior = marca.getLogoUrl();
        marca.setNombre(nombre);
        if (peticion.activo() != null) marca.setActivo(peticion.activo());
        if (logo != null) marca.setLogoUrl(imagenes.subir(logo));
        else if (Boolean.TRUE.equals(peticion.quitarLogo())) marca.setLogoUrl(null);
        var guardada = marcaDAO.guardar(marca);
        if (logoAnterior != null && !logoAnterior.equals(guardada.getLogoUrl())) imagenes.retirarAlConfirmar(logoAnterior);
        return aDTO(guardada, marcaDAO.contarProductosPorMarca());
    }

    @Override
    @Transactional
    public void eliminarMarca(Long idMarca) {
        var marca = marca(idMarca);
        if (marcaDAO.contarProductosPorMarca().getOrDefault(idMarca, 0L) > 0)
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS,
                    "La marca tiene productos; desactívala para ocultarla de la tienda.");
        var logo = marca.getLogoUrl();
        marcaDAO.eliminar(marca);
        if (logo != null) imagenes.retirarAlConfirmar(logo);
    }

    private Marca marca(Long idMarca) {
        if (idMarca == null) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Marca inválida");
        return marcaDAO.obtenerPorId(idMarca)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "La marca ya no existe"));
    }

    private String nombre(GuardarMarcaPeticionDTO peticion, Long idMarca) {
        if (peticion == null || peticion.nombre() == null || peticion.nombre().isBlank())
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "Escribe el nombre de la marca");
        var nombre = peticion.nombre().trim().replaceAll("\\s+", " ");
        if (nombre.length() > MAX_NOMBRE)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El nombre debe tener máximo " + MAX_NOMBRE + " caracteres");
        if (marcaDAO.existeOtraConNombre(nombre, idMarca))
            throw new NegocioException(TipoError.RECURSO_YA_EXISTE, "Ya existe una marca con ese nombre");
        return nombre;
    }

    private static MarcaAdminDTO aDTO(Marca marca, Map<Long, Long> productos) {
        return new MarcaAdminDTO(marca.getId(), marca.getNombre(), marca.getLogoUrl(), !Boolean.FALSE.equals(marca.getActivo()),
                productos.getOrDefault(marca.getId(), 0L));
    }
}
