package com.flystore.persistencia.dao;

import com.flystore.persistencia.consultas.PaginaClientes;
import com.flystore.persistencia.dao.interfaces.IClienteDAO;

import com.flystore.persistencia.entidades.Cliente;
import com.flystore.persistencia.entidades.DatosEntrega;
import com.flystore.persistencia.entidades.EstadoVenta;
import com.flystore.persistencia.entidades.TipoCliente;
import com.flystore.persistencia.repositorios.ClienteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación DAO para Cliente usando Spring Data JPA Repository
 */
@Repository
public class ClienteDAO implements IClienteDAO {

    private final ClienteRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    public ClienteDAO(ClienteRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Cliente> findByAuthId(UUID authId) {
        return repository.findByAuthId(authId);
    }

    @Override
    public Cliente save(Cliente cliente) {
        return repository.save(cliente);
    }

    @Override
    public Optional<Cliente> obtenerPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Cliente> bloquearPorId(Long id) {
        return Optional.ofNullable(entityManager.find(Cliente.class, id, LockModeType.PESSIMISTIC_WRITE));
    }

    @Override
    public void guardarDatosEntrega(DatosEntrega datosEntrega) {
        entityManager.persist(datosEntrega);
    }

    @Override
    public List<Cliente> buscarPorNombreOTelefono(String texto) {
        // Los comodines de LIKE que escriba el usuario se descartan.
        var limpio = texto == null ? "" : texto.replaceAll("[%_]", "").trim().toLowerCase(Locale.ROOT);
        if (limpio.isEmpty()) return List.of();
        var digitos = limpio.replaceAll("\\D", "");
        boolean esTelefono = !digitos.isEmpty() && limpio.matches("[\\d\\s()+-]+");
        if (esTelefono)
            return entityManager.createQuery("select c from Cliente c where replace(replace(replace(coalesce(c.telefono, ''), ' ', ''), '-', ''), '+', '') like :telefono", Cliente.class)
                    .setParameter("telefono", "%" + digitos + "%").getResultList();
        return entityManager.createQuery("select c from Cliente c where lower(concat(coalesce(c.nombre, ''), ' ', coalesce(c.apellidos, ''))) like :nombre", Cliente.class)
                .setParameter("nombre", "%" + limpio.replaceAll("\\s+", " ") + "%").getResultList();
    }

    @Override
    public PaginaClientes buscarPagina(String texto, TipoCliente tipo, Boolean activo, int desde, int cantidad) {
        var condiciones = new StringBuilder();
        var parametros = new HashMap<String, Object>();
        // Los comodines de LIKE que escriba el usuario se descartan.
        var limpio = texto == null ? "" : texto.replaceAll("[%_]", "").trim().toLowerCase(Locale.ROOT);
        if (!limpio.isEmpty()) {
            var digitos = limpio.replaceAll("\\D", "");
            if (!digitos.isEmpty() && limpio.matches("[\\d\\s()+-]+")) {
                condiciones.append(" and replace(replace(replace(coalesce(c.telefono, ''), ' ', ''), '-', ''), '+', '') like :telefono");
                parametros.put("telefono", "%" + digitos + "%");
            } else {
                condiciones.append(" and (lower(concat(coalesce(c.nombre, ''), ' ', coalesce(c.apellidos, ''))) like :texto"
                        + " or lower(coalesce(c.email, '')) like :texto)");
                parametros.put("texto", "%" + limpio.replaceAll("\\s+", " ") + "%");
            }
        }
        if (tipo != null) {
            condiciones.append(" and c.tipoCliente = :tipo");
            parametros.put("tipo", tipo);
        }
        // Las cuentas sin valor en «activo» se consideran activas.
        if (activo != null) condiciones.append(activo ? " and (c.activo is null or c.activo = true)" : " and c.activo = false");

        var conteo = entityManager.createQuery("select count(c) from Cliente c where c.id is not null" + condiciones, Long.class);
        var consulta = entityManager.createQuery("select c from Cliente c where c.id is not null" + condiciones
                + " order by c.fechaRegistro desc nulls last, c.id desc", Cliente.class);
        parametros.forEach((nombre, valor) -> {
            conteo.setParameter(nombre, valor);
            consulta.setParameter(nombre, valor);
        });
        long total = conteo.getSingleResult();
        var clientes = total == 0 ? List.<Cliente>of()
                : consulta.setFirstResult(desde).setMaxResults(cantidad).getResultList();
        return new PaginaClientes(clientes, total);
    }

    @Override
    public Map<Long, Long> contarPedidosRegistrados(Collection<Long> clienteIds) {
        var conteos = new HashMap<Long, Long>();
        if (clienteIds == null || clienteIds.isEmpty()) return conteos;
        entityManager.createQuery("select p.cliente.id, count(p) from PedidoVenta p where p.cliente.id in :clientes and p.estadoVenta <> :pendiente group by p.cliente.id", Object[].class)
                .setParameter("clientes", clienteIds).setParameter("pendiente", EstadoVenta.PENDIENTE)
                .getResultList().forEach(fila -> conteos.put((Long) fila[0], (Long) fila[1]));
        return conteos;
    }

    @Override
    public List<DatosEntrega> obtenerDatosEntregaActivos(Long clienteId) {
        return entityManager.createQuery("select d from DatosEntrega d where d.cliente.id = :cliente and (d.activo is null or d.activo = true) order by d.id desc", DatosEntrega.class)
                .setParameter("cliente", clienteId).getResultList();
    }
}
