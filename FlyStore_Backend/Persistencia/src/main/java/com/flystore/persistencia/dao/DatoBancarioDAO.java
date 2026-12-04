package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.IDatoBancarioDAO;
import com.flystore.persistencia.entidades.DatoBancario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/** DAO de DatoBancario. */
@Repository
@Transactional(readOnly = true)
public class DatoBancarioDAO implements IDatoBancarioDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<DatoBancario> obtenerDatoBancarioActivo() {
        return entityManager.createQuery("select d from DatoBancario d where d.activo = true order by d.id", DatoBancario.class)
                .setMaxResults(1).getResultStream().findFirst();
    }

    @Override
    public List<DatoBancario> obtenerTodos() {
        return entityManager.createQuery("select d from DatoBancario d order by d.id", DatoBancario.class).getResultList();
    }

    @Override
    public Optional<DatoBancario> obtenerPorId(Long id) {
        return Optional.ofNullable(entityManager.find(DatoBancario.class, id));
    }

    @Override
    public boolean existeOtraConClabe(String clabe, Long excluirId) {
        if (clabe == null || clabe.isBlank()) return false;
        // Sin cuenta a excluir (alta) se compara contra -1, que ningún id usa.
        return entityManager.createQuery("select count(d) from DatoBancario d where d.clabe = :clabe and d.id <> :excluir", Long.class)
                .setParameter("clabe", clabe).setParameter("excluir", excluirId == null ? -1L : excluirId)
                .getSingleResult() > 0;
    }

    @Override
    @Transactional
    public DatoBancario guardar(DatoBancario cuenta) {
        if (cuenta.getId() == null) {
            entityManager.persist(cuenta);
            return cuenta;
        }
        return entityManager.merge(cuenta);
    }

    @Override
    @Transactional
    public void desactivarOtras(Long idActiva) {
        entityManager.flush();
        entityManager.createQuery("update DatoBancario d set d.activo = false where d.id <> :id and d.activo = true")
                .setParameter("id", idActiva).executeUpdate();
    }

    @Override
    @Transactional
    public void eliminar(DatoBancario cuenta) {
        entityManager.remove(entityManager.contains(cuenta) ? cuenta : entityManager.merge(cuenta));
    }
}
