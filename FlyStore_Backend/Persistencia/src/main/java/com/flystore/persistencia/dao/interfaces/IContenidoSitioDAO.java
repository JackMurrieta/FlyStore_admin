package com.flystore.persistencia.dao.interfaces;

import com.flystore.persistencia.entidades.ContenidoSitio;
import java.util.List;
import java.util.Optional;

/** Textos del sitio por clave (títulos del inicio, contacto del pie). */
public interface IContenidoSitioDAO {

    List<ContenidoSitio> obtenerTodos();

    Optional<ContenidoSitio> obtenerPorClave(String clave);

    /** Alta o cambio del texto de una clave. */
    ContenidoSitio guardar(ContenidoSitio contenido);
}
