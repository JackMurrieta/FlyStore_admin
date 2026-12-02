package com.flystore.modulos.catalogo.aplicacion;

import com.flystore.contratos.administrarmarcas.GuardarMarcaPeticionDTO;
import com.flystore.contratos.administrarmarcas.MarcaAdminDTO;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import java.util.List;

/** Administrar marcas (panel del personal): alta, edición con logo, ocultar/mostrar y baja. */
public interface IMarcaBO {

    /** Todas las marcas por nombre, con su logo, estado y cuántos productos tienen. */
    List<MarcaAdminDTO> listarMarcas();

    /** @param logo logo nuevo (JPG, PNG o WEBP de hasta 5 MB) o null. */
    MarcaAdminDTO crearMarca(GuardarMarcaPeticionDTO peticion, ArchivoImagen logo);

    /**
     * Cambia nombre, logo o estado. Desactivar oculta la marca y sus productos de la tienda
     * sin cambiar el estado de cada producto; al reactivarla vuelven a verse.
     */
    MarcaAdminDTO editarMarca(Long idMarca, GuardarMarcaPeticionDTO peticion, ArchivoImagen logo);

    /** Borra la marca y su logo; solo si no tiene productos (si tiene, se desactiva). */
    void eliminarMarca(Long idMarca);
}
