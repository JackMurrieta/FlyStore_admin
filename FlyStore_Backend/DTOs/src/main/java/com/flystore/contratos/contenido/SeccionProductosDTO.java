package com.flystore.contratos.contenido;

import com.flystore.contratos.catalogo.ProductoTarjetaDTO;
import java.util.List;

/** Contenido del sitio · Fila de productos del inicio como la ve la tienda (solo productos visibles). */
public record SeccionProductosDTO(
        Long id,
        String titulo,
        String subtitulo,
        List<ProductoTarjetaDTO> productos) {}
