package com.flystore.modulos.catalogo.aplicacion;

import com.flystore.contratos.administrarsubcategorias.CategoriaSubcategoriasDTO;
import com.flystore.contratos.administrarsubcategorias.GuardarSubcategoriaPeticionDTO;
import com.flystore.contratos.administrarsubcategorias.SubcategoriaAdminDTO;
import java.util.List;

/** Administrar subcategorías (panel del personal): alta, edición y baja dentro de cada línea. */
public interface ISubcategoriaBO {

    /** Todas las líneas por nombre, cada una con sus subcategorías y cuántos productos tiene cada una. */
    List<CategoriaSubcategoriasDTO> listarSubcategorias();

    SubcategoriaAdminDTO crearSubcategoria(GuardarSubcategoriaPeticionDTO peticion);

    /**
     * Cambia nombre y descripción. La línea solo cambia si no tiene productos: sus tallas dependen
     * de los tipos de talla de la línea.
     */
    SubcategoriaAdminDTO editarSubcategoria(Long idSubcategoria, GuardarSubcategoriaPeticionDTO peticion);

    /** Solo subcategorías sin productos. */
    void eliminarSubcategoria(Long idSubcategoria);
}
