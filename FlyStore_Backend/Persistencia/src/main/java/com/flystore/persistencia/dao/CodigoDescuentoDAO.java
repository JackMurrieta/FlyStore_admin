package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.ICodigoDescuentoDAO;
import com.flystore.persistencia.entidades.CodigoDescuento;
import com.flystore.persistencia.entidades.Producto;
import com.flystore.persistencia.entidades.ProductoCodigoDescuento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;

/** DAO de CodigoDescuento. */
@Repository
@Transactional
public class CodigoDescuentoDAO implements ICodigoDescuentoDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<CodigoDescuento> obtenerPorCodigo(String codigo) {
        return entityManager.createQuery("select c from CodigoDescuento c where lower(trim(c.codigo)) = :codigo", CodigoDescuento.class)
                .setParameter("codigo", codigo.trim().toLowerCase(java.util.Locale.ROOT)).getResultStream().findFirst();
    }

    @Override
    public Optional<CodigoDescuento> bloquearPorId(Long id) {
        var codigo = entityManager.find(CodigoDescuento.class, id);
        if (codigo == null) return Optional.empty();
        // refresh con bloqueo: relee los usos vigentes aunque el código ya estuviera en el contexto.
        entityManager.refresh(codigo, LockModeType.PESSIMISTIC_WRITE);
        return Optional.of(codigo);
    }

    @Override
    public List<Long> obtenerIdsProductosAplicables(Long codigoDescuentoId) {
        return entityManager.createQuery("select pc.producto.id from ProductoCodigoDescuento pc where pc.codigoDescuento.id = :codigo", Long.class)
                .setParameter("codigo", codigoDescuentoId).getResultList();
    }

    @Override
    public List<CodigoDescuento> obtenerTodos() {
        return entityManager.createQuery("select c from CodigoDescuento c order by c.fechaCreacion desc nulls last, c.id desc", CodigoDescuento.class)
                .getResultList();
    }

    @Override
    public Optional<CodigoDescuento> obtenerPorId(Long id) {
        return Optional.ofNullable(entityManager.find(CodigoDescuento.class, id));
    }

    @Override
    public boolean existeOtroConCodigo(String codigo, Long excluirId) {
        if (codigo == null || codigo.isBlank()) return false;
        // Sin código a excluir (alta) se compara contra -1, que ningún id usa.
        return entityManager.createQuery("select count(c) from CodigoDescuento c where lower(trim(c.codigo)) = :codigo and c.id <> :excluir", Long.class)
                .setParameter("codigo", codigo.trim().toLowerCase(Locale.ROOT)).setParameter("excluir", excluirId == null ? -1L : excluirId)
                .getSingleResult() > 0;
    }

    @Override
    public CodigoDescuento guardar(CodigoDescuento codigo) {
        if (codigo.getId() == null) {
            entityManager.persist(codigo);
            return codigo;
        }
        return entityManager.merge(codigo);
    }

    @Override
    public int reemplazarProductos(CodigoDescuento codigo, Collection<Long> idsProducto) {
        entityManager.createQuery("delete from ProductoCodigoDescuento pc where pc.codigoDescuento.id = :codigo")
                .setParameter("codigo", codigo.getId()).executeUpdate();
        int ligados = 0;
        for (var id : new LinkedHashSet<>(idsProducto == null ? List.<Long>of() : idsProducto)) {
            var producto = id == null ? null : entityManager.find(Producto.class, id);
            if (producto == null) continue;
            var relacion = new ProductoCodigoDescuento();
            relacion.setCodigoDescuento(codigo);
            relacion.setProducto(producto);
            entityManager.persist(relacion);
            ligados++;
        }
        return ligados;
    }

    @Override
    public Map<Long, List<Producto>> obtenerProductosPorCodigo(Collection<Long> codigoIds) {
        var productos = new LinkedHashMap<Long, List<Producto>>();
        if (codigoIds == null || codigoIds.isEmpty()) return productos;
        entityManager.createQuery("select pc.codigoDescuento.id, pc.producto from ProductoCodigoDescuento pc where pc.codigoDescuento.id in :codigos order by pc.producto.nombre, pc.producto.id", Object[].class)
                .setParameter("codigos", codigoIds).getResultList()
                .forEach(fila -> productos.computeIfAbsent((Long) fila[0], k -> new ArrayList<>()).add((Producto) fila[1]));
        return productos;
    }
}
