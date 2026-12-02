package com.flystore.contratos.contenido;

import com.flystore.contratos.catalogo.ProductoReferenciaDTO;
import java.util.List;

/**
 * Contenido del sitio · Fila de productos del inicio para el panel, con los productos en el orden elegido.
 * Los productos que no se ven en la tienda (borrador, sin existencia, marca oculta) se listan pero no se muestran.
 */
public record SeccionInicioAdminDTO(
        Long id,
        String titulo,
        String subtitulo,
        int orden,
        boolean activo,
        List<ProductoReferenciaDTO> productos) {}
