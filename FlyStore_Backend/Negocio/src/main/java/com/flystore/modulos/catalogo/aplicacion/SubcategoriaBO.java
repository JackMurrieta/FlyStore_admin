package com.flystore.modulos.catalogo.aplicacion;

import com.flystore.contratos.administrarsubcategorias.CategoriaSubcategoriasDTO;
import com.flystore.contratos.administrarsubcategorias.GuardarSubcategoriaPeticionDTO;
import com.flystore.contratos.administrarsubcategorias.SubcategoriaAdminDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.persistencia.dao.interfaces.ICategoriaDAO;
import com.flystore.persistencia.dao.interfaces.ISubcategoriaDAO;
import com.flystore.persistencia.entidades.Categoria;
import com.flystore.persistencia.entidades.Subcategoria;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Administrar subcategorías. Con productos no se borra ni cambia de línea. */
@Service
@Transactional(readOnly = true)
public class SubcategoriaBO implements ISubcategoriaBO {

    static final int MAX_NOMBRE = 60;
    static final int MAX_DESCRIPCION = 300;

    private final ISubcategoriaDAO subcategoriaDAO;
    private final ICategoriaDAO categoriaDAO;

    public SubcategoriaBO(ISubcategoriaDAO subcategoriaDAO, ICategoriaDAO categoriaDAO) {
        this.subcategoriaDAO = subcategoriaDAO;
        this.categoriaDAO = categoriaDAO;
    }

    @Override
    public List<CategoriaSubcategoriasDTO> listarSubcategorias() {
        var productos = subcategoriaDAO.contarProductosPorSubcategoria();
        var subcategorias = subcategoriaDAO.obtenerTodas();
        return categoriaDAO.obtenerTodas().stream()
                .map(c -> new CategoriaSubcategoriasDTO(c.getId(), c.getNombre(), subcategorias.stream()
                        .filter(s -> s.getCategoria().getId().equals(c.getId()))
                        .sorted(Comparator.comparing(Subcategoria::getNombre, String.CASE_INSENSITIVE_ORDER))
                        .map(s -> aDTO(s, productos)).toList()))
                .toList();
    }

    @Override
    @Transactional
    public SubcategoriaAdminDTO crearSubcategoria(GuardarSubcategoriaPeticionDTO peticion) {
        var categoria = categoria(peticion);
        var subcategoria = new Subcategoria();
        subcategoria.setNombre(nombre(peticion, categoria, null));
        subcategoria.setDescripcion(descripcion(peticion));
        subcategoria.setCategoria(categoria);
        return aDTO(subcategoriaDAO.guardar(subcategoria), Map.of());
    }

    @Override
    @Transactional
    public SubcategoriaAdminDTO editarSubcategoria(Long idSubcategoria, GuardarSubcategoriaPeticionDTO peticion) {
        var subcategoria = subcategoria(idSubcategoria);
        var categoria = categoria(peticion);
        var productos = subcategoriaDAO.contarProductosPorSubcategoria();
        if (!categoria.getId().equals(subcategoria.getCategoria().getId()) && productos.getOrDefault(idSubcategoria, 0L) > 0)
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS,
                    "La subcategoría tiene productos; no puede cambiar de línea porque sus tallas dependen de ella.");
        subcategoria.setNombre(nombre(peticion, categoria, idSubcategoria));
        subcategoria.setDescripcion(descripcion(peticion));
        subcategoria.setCategoria(categoria);
        return aDTO(subcategoriaDAO.guardar(subcategoria), productos);
    }

    @Override
    @Transactional
    public void eliminarSubcategoria(Long idSubcategoria) {
        var subcategoria = subcategoria(idSubcategoria);
        if (subcategoriaDAO.contarProductosPorSubcategoria().getOrDefault(idSubcategoria, 0L) > 0)
            throw new NegocioException(TipoError.CONFLICTO_DE_DATOS,
                    "La subcategoría tiene productos; muévelos a otra subcategoría antes de borrarla.");
        subcategoriaDAO.eliminar(subcategoria);
    }

    private Subcategoria subcategoria(Long id) {
        if (id == null) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Subcategoría inválida");
        return subcategoriaDAO.obtenerPorId(id)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "La subcategoría ya no existe"));
    }

    private Categoria categoria(GuardarSubcategoriaPeticionDTO peticion) {
        if (peticion == null || peticion.idCategoria() == null)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "Elige la línea de la subcategoría");
        return categoriaDAO.obtenerPorId(peticion.idCategoria())
                .orElseThrow(() -> new NegocioException(TipoError.DATOS_INVALIDOS, "La línea elegida ya no existe"));
    }

    private String nombre(GuardarSubcategoriaPeticionDTO peticion, Categoria categoria, Long idSubcategoria) {
        if (peticion.nombre() == null || peticion.nombre().isBlank())
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "Escribe el nombre de la subcategoría");
        var nombre = peticion.nombre().trim().replaceAll("\\s+", " ");
        if (nombre.length() > MAX_NOMBRE)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El nombre debe tener máximo " + MAX_NOMBRE + " caracteres");
        if (subcategoriaDAO.existeOtraConNombre(nombre, categoria.getId(), idSubcategoria))
            throw new NegocioException(TipoError.RECURSO_YA_EXISTE, "Ya existe una subcategoría con ese nombre en " + categoria.getNombre());
        return nombre;
    }

    private static String descripcion(GuardarSubcategoriaPeticionDTO peticion) {
        if (peticion.descripcion() == null || peticion.descripcion().isBlank()) return null;
        var descripcion = peticion.descripcion().trim();
        if (descripcion.length() > MAX_DESCRIPCION)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "La descripción debe tener máximo " + MAX_DESCRIPCION + " caracteres");
        return descripcion;
    }

    private static SubcategoriaAdminDTO aDTO(Subcategoria s, Map<Long, Long> productos) {
        return new SubcategoriaAdminDTO(s.getId(), s.getNombre(), s.getDescripcion(), s.getCategoria().getId(),
                s.getCategoria().getNombre(), productos.getOrDefault(s.getId(), 0L));
    }
}
