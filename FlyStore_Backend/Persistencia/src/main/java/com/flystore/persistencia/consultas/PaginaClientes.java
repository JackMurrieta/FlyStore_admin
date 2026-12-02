package com.flystore.persistencia.consultas;

import com.flystore.persistencia.entidades.Cliente;
import java.util.List;

/** Administrar clientes · Una página de clientes y cuántos cumplen los filtros. */
public record PaginaClientes(List<Cliente> clientes, long total) {
    public PaginaClientes {
        clientes = clientes == null ? List.of() : List.copyOf(clientes);
    }
}
