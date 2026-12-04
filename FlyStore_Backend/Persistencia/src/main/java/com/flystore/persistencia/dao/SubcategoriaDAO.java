package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.ISubcategoriaDAO;
import com.flystore.persistencia.entidades.Subcategoria;
import jakarta.persistence.*;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class SubcategoriaDAO implements ISubcategoriaDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Subcategoria> obtenerTodas() {
        return entityManager.createQuery("select e from Subcategoria e order by e.nombre, e.id", Subcategoria.class).getResultList();
    }

    @Override
    public Optional<Subcategoria> obtenerPorId(Long id) {
        return Optional.ofNullable(entityManager.find(Subcategoria.class, id));
    }

    @Override
    public boolean existeOtraConNombre(String nombre, Long idCategoria, Long excluirId) {
        if (nombre == null || nombre.isBlank() || idCategoria == null) return false;
        // Sin subcategoría a excluir (alta) se compara contra -1, que ningún id usa.
        return entityManager.createQuery("select count(s) from Subcategoria s where lower(trim(s.nombre)) = :nombre"
                        + " and s.categoria.id = :categoria and s.id <> :excluir", Long.class)
                .setParameter("nombre", nombre.trim().toLowerCase(Locale.ROOT)).setParameter("categoria", idCategoria)
                .setParameter("excluir", excluirId == null ? -1L : excluirId)
                .getSingleResult() > 0;
    }

    @Override
    @Transactional
    public Subcategoria guardar(Subcategoria subcategoria) {
        if (subcategoria.getId() == null) {
            entityManager.persist(subcategoria);
            return subcategoria;
        }
        return entityManager.merge(subcategoria);
    }

    @Override
    public Map<Long, Long> contarProductosPorSubcategoria() {
        var conteos = new HashMap<Long, Long>();
        entityManager.createQuery("select p.subcategoria.id, count(p) from Producto p where p.subcategoria is not null"
                        + " group by p.subcategoria.id", Object[].class)
                .getResultList().forEach(fila -> conteos.put((Long) fila[0], (Long) fila[1]));
        return conteos;
    }

    @Override
    @Transactional
    public void eliminar(Subcategoria subcategoria) {
        entityManager.remove(entityManager.contains(subcategoria) ? subcategoria : entityManager.merge(subcategoria));
    }
}
