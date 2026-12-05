package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.IBannerSitioDAO;
import com.flystore.persistencia.entidades.BannerSitio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** DAO de BannerSitio. */
@Repository
@Transactional(readOnly = true)
public class BannerSitioDAO implements IBannerSitioDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<BannerSitio> obtenerPorUbicacion(String ubicacion) {
        return entityManager.createQuery("select b from BannerSitio b where b.ubicacion = :ubicacion order by b.orden, b.id", BannerSitio.class)
                .setParameter("ubicacion", ubicacion).getResultList();
    }

    @Override
    public List<BannerSitio> obtenerActivosPorUbicacion(String ubicacion) {
        return entityManager.createQuery("select b from BannerSitio b where b.ubicacion = :ubicacion and b.activo = true order by b.orden, b.id", BannerSitio.class)
                .setParameter("ubicacion", ubicacion).getResultList();
    }

    @Override
    public Optional<BannerSitio> obtenerPorId(Long id) {
        return Optional.ofNullable(entityManager.find(BannerSitio.class, id));
    }

    @Override
    @Transactional
    public BannerSitio guardar(BannerSitio banner) {
        if (banner.getId() == null) {
            entityManager.persist(banner);
            return banner;
        }
        return entityManager.merge(banner);
    }

    @Override
    @Transactional
    public void eliminar(BannerSitio banner) {
        entityManager.remove(entityManager.contains(banner) ? banner : entityManager.merge(banner));
    }

    @Override
    public boolean imagenEnUso(String url) {
        if (url == null) return false;
        return entityManager.createQuery("select count(b) from BannerSitio b where b.imagenUrl = :url or b.imagenMovilUrl = :url", Long.class)
                .setParameter("url", url).getSingleResult() > 0;
    }
}
