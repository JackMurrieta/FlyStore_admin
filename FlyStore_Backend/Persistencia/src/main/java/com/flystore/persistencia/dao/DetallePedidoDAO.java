package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.IDetallePedidoDAO;
import com.flystore.persistencia.entidades.DetallePedido;
import com.flystore.persistencia.entidades.EstadoVenta;
import jakarta.persistence.*;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Líneas de pedido y plantillas de combo (detalle_pedido sin pedido). */
@Repository
@Transactional(readOnly = true)
public class DetallePedidoDAO implements IDetallePedidoDAO {

    /** Plantilla con sus piezas y lo necesario para describirlas (las imágenes se cargan al pedirlas). */
    private static final String COMBO_CON_PIEZAS = "select distinct d from DetallePedido d"
            + " left join fetch d.variantes dv left join fetch dv.varianteProducto vp left join fetch vp.producto pr"
            + " left join fetch pr.marca left join fetch vp.color left join fetch vp.talla t left join fetch t.tipoTalla"
            + " where d.pedidoVenta is null";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public boolean existenVentasDeProducto(Long idProducto) {
        return entityManager.createQuery("select count(d) from DetallePedidoVarianteProducto d where d.varianteProducto.producto.id = :id", Long.class)
                .setParameter("id", idProducto).getSingleResult() > 0;
    }

    @Override
    public List<DetallePedido> obtenerCombos() {
        return entityManager.createQuery(COMBO_CON_PIEZAS + " order by d.id", DetallePedido.class).getResultList();
    }

    @Override
    public Optional<DetallePedido> obtenerCombo(Long id) {
        if (id == null) return Optional.empty();
        return entityManager.createQuery(COMBO_CON_PIEZAS + " and d.id = :id", DetallePedido.class)
                .setParameter("id", id).getResultStream().findFirst();
    }

    @Override
    public boolean existeOtroComboConNombre(String nombre, Long excluirId) {
        if (nombre == null || nombre.isBlank()) return false;
        // Sin combo a excluir (alta) se compara contra -1, que ningún id usa.
        return entityManager.createQuery("select count(d) from DetallePedido d where d.pedidoVenta is null"
                        + " and lower(trim(d.nombre)) = :nombre and d.id <> :excluir", Long.class)
                .setParameter("nombre", nombre.trim().toLowerCase(Locale.ROOT))
                .setParameter("excluir", excluirId == null ? -1L : excluirId)
                .getSingleResult() > 0;
    }

    @Override
    @Transactional
    public DetallePedido guardarCombo(DetallePedido combo) {
        if (combo.getId() == null) {
            entityManager.persist(combo);
            return combo;
        }
        return entityManager.merge(combo);
    }

    @Override
    @Transactional
    public void eliminarCombo(DetallePedido combo) {
        entityManager.remove(entityManager.contains(combo) ? combo : entityManager.merge(combo));
    }

    @Override
    public Map<Long, Long> contarPedidosRegistradosPorCombo() {
        var conteos = new HashMap<Long, Long>();
        entityManager.createQuery("select d.combo.id, count(distinct d.pedidoVenta.id) from DetallePedido d"
                        + " where d.combo is not null and d.pedidoVenta.estadoVenta <> :pendiente group by d.combo.id", Object[].class)
                .setParameter("pendiente", EstadoVenta.PENDIENTE)
                .getResultList().forEach(fila -> conteos.put((Long) fila[0], (Long) fila[1]));
        return conteos;
    }

    @Override
    @Transactional
    public int quitarComboDeCarritos(Long idCombo) {
        var lineas = entityManager.createQuery("select d.id from DetallePedido d where d.combo.id = :combo"
                        + " and d.pedidoVenta.estadoVenta = :pendiente", Long.class)
                .setParameter("combo", idCombo).setParameter("pendiente", EstadoVenta.PENDIENTE).getResultList();
        if (lineas.isEmpty()) return 0;
        // Las operaciones masivas no aplican cascadas: primero las relaciones, luego las líneas.
        entityManager.flush();
        entityManager.createQuery("delete from DetallePedidoVarianteProducto v where v.detallePedido.id in :lineas")
                .setParameter("lineas", lineas).executeUpdate();
        entityManager.createQuery("delete from DetallePedidoCodigoDescuento c where c.detallePedido.id in :lineas")
                .setParameter("lineas", lineas).executeUpdate();
        entityManager.createQuery("delete from DetallePedido d where d.id in :lineas")
                .setParameter("lineas", lineas).executeUpdate();
        return lineas.size();
    }
}
