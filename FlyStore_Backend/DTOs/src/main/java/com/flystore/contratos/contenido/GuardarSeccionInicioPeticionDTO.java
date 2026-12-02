package com.flystore.contratos.contenido;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Contenido del sitio · Body de POST /api/admin/contenido/secciones y PUT .../secciones/{id}. */
public record GuardarSeccionInicioPeticionDTO(
        @NotBlank(message = "Escribe el título de la fila") @Size(max = 60, message = "El título es demasiado largo") String titulo,
        @Size(max = 160, message = "El subtítulo es demasiado largo") String subtitulo,
        Boolean activo,
        @Size(max = 12, message = "Elige máximo 12 productos por fila") List<Long> productos) {}
