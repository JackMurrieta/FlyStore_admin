package com.flystore.contratos.administrarusuarios;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Administrar clientes · Respuesta de GET /api/admin/clientes: la página pedida y cuántos clientes cumplen los filtros. */
public record PaginaClientesDTO(
        List<ClienteAdminDTO> clientes,
        @JsonProperty("total_encontrado") long totalEncontrado,
        int pagina,
        int tamano) {}
