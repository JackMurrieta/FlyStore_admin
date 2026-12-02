package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.ISeccionInicioDAO;
import com.flystore.persistencia.entidades.Producto;
import com.flystore.persistencia.entidades.SeccionInicio;
import com.flystore.persistencia.entidades.SeccionInicioProducto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** DAO de SeccionInicio y SeccionInicioProducto. */
@Repository
@Transactional(readOnly = true)
public class SeccionInicioDAO implements ISeccionInicioDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<SeccionInicio> obtenerTodas() {
        return entityManager.createQuery("select s from SeccionInicio s order by s.orden, s.id", SeccionInicio.class).getResultList();
    }

    @Override
    public List<SeccionInicio> obtenerActivas() {
        return entityManager.createQuery("select s from SeccionInicio s where s.activo = true order by s.orden, s.id", SeccionInicio.class)
                .getResultList();
    }

    @Override
    public Optional<SeccionInicio> obtenerPorId(Long id) {
        return Optional.ofNullable(entityManager.find(SeccionInicio.class, id));
    }

    @Override
    @Transactional
    public SeccionInicio guardar(SeccionInicio seccion) {
        if (seccion.getId() == null) {
            entityManager.persist(seccion);
            return seccion;
        }
        return entityManager.merge(seccion);
    }

    @Override
    @Transactional
    public void eliminar(SeccionInicio seccion) {
        borrarProductos(seccion.getId());
        entityManager.remove(entityManager.contains(seccion) ? seccion : entityManager.merge(seccion));
    }

    @Override
    @Transactional
    public int reemplazarProductos(SeccionInicio seccion, List<Long> idsProducto) {
        borrarProductos(seccion.getId());
        int orden = 0;
        for (var id : new LinkedHashSet<>(idsProducto == null ? List.<Long>of() : idsProducto)) {
            var producto = id == null ? null : entityManager.find(Producto.class, id);
            if (producto == null) continue;
            var elegido = new SeccionInicioProducto();
            elegido.setSeccionInicio(seccion);
            elegido.setProducto(producto);
            elegido.setOrden(++orden);
            entityManager.persist(elegido);
        }
        return orden;
    }

    @Override
    public Map<Long, List<Producto>> obtenerProductosPorSeccion(Collection<Long> seccionIds) {
        var productos = new LinkedHashMap<Long, List<Producto>>();
        if (seccionIds == null || seccionIds.isEmpty()) return productos;
        entityManager.createQuery("select sp.seccionInicio.id, sp.producto from SeccionInicioProducto sp where sp.seccionInicio.id in :secciones order by sp.orden, sp.producto.id", Object[].class)
                .setParameter("secciones", seccionIds).getResultList()
                .forEach(fila -> productos.computeIfAbsent((Long) fila[0], k -> new ArrayList<>()).add((Producto) fila[1]));
        return productos;
    }

    private void borrarProductos(Long seccionId) {
        if (seccionId == null) return;
        entityManager.createQuery("delete from SeccionInicioProducto sp where sp.seccionInicio.id = :seccion")
                .setParameter("seccion", seccionId).executeUpdate();
    }
}
