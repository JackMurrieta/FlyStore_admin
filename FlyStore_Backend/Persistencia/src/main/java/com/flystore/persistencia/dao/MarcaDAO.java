package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.IMarcaDAO;
import com.flystore.persistencia.entidades.Marca;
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
public class MarcaDAO implements IMarcaDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Marca> obtenerTodas() {
        return entityManager.createQuery("select e from Marca e order by e.nombre, e.id", Marca.class).getResultList();
    }

    @Override
    public Optional<Marca> obtenerPorId(Long id) {
        return Optional.ofNullable(entityManager.find(Marca.class, id));
    }

    @Override
    public boolean existeOtraConNombre(String nombre, Long excluirId) {
        if (nombre == null || nombre.isBlank()) return false;
        // Sin marca a excluir (alta) se compara contra -1, que ningún id usa.
        return entityManager.createQuery("select count(m) from Marca m where lower(trim(m.nombre)) = :nombre and m.id <> :excluir", Long.class)
                .setParameter("nombre", nombre.trim().toLowerCase(Locale.ROOT)).setParameter("excluir", excluirId == null ? -1L : excluirId)
                .getSingleResult() > 0;
    }

    @Override
    @Transactional
    public Marca guardar(Marca marca) {
        if (marca.getId() == null) {
            entityManager.persist(marca);
            return marca;
        }
        return entityManager.merge(marca);
    }

    @Override
    public Map<Long, Long> contarProductosPorMarca() {
        var conteos = new HashMap<Long, Long>();
        entityManager.createQuery("select p.marca.id, count(p) from Producto p group by p.marca.id", Object[].class)
                .getResultList().forEach(fila -> conteos.put((Long) fila[0], (Long) fila[1]));
        return conteos;
    }

    @Override
    @Transactional
    public void eliminar(Marca marca) {
        entityManager.remove(entityManager.contains(marca) ? marca : entityManager.merge(marca));
    }
}
