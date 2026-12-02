package com.flystore.contratos.contenido;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Contenido del sitio · Nuevo orden: todos los ids de la lista, del primero al último. */
public record OrdenarPeticionDTO(
        @NotEmpty(message = "Indica el orden") List<Long> ids) {}
