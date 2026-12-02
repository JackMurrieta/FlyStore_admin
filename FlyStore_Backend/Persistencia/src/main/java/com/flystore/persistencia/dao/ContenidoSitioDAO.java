package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.IContenidoSitioDAO;
import com.flystore.persistencia.entidades.ContenidoSitio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** DAO de ContenidoSitio. */
@Repository
@Transactional(readOnly = true)
public class ContenidoSitioDAO implements IContenidoSitioDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<ContenidoSitio> obtenerTodos() {
        return entityManager.createQuery("select c from ContenidoSitio c order by c.clave", ContenidoSitio.class).getResultList();
    }

    @Override
    public Optional<ContenidoSitio> obtenerPorClave(String clave) {
        return Optional.ofNullable(entityManager.find(ContenidoSitio.class, clave));
    }

    @Override
    @Transactional
    public ContenidoSitio guardar(ContenidoSitio contenido) {
        if (entityManager.find(ContenidoSitio.class, contenido.getClave()) == null) {
            entityManager.persist(contenido);
            return contenido;
        }
        return entityManager.merge(contenido);
    }
}
