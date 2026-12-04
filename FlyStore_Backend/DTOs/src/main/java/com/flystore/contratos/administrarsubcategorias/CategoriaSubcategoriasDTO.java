package com.flystore.contratos.administrarsubcategorias;

import java.util.List;

/**
 * Administrar subcategorías · Respuesta de GET /api/admin/subcategorias: cada línea con sus subcategorías
 * (también las líneas sin subcategorías, para poder elegirlas al crear una).
 */
public record CategoriaSubcategoriasDTO(
        Long id,
        String nombre,
        List<SubcategoriaAdminDTO> subcategorias) {}
