package com.flystore.persistencia.dao;

import com.flystore.persistencia.dao.interfaces.IEmpleadoDAO;

import com.flystore.persistencia.entidades.Empleado;
import com.flystore.persistencia.repositorios.EmpleadoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación DAO para Empleado
 */
@Repository
public class EmpleadoDAO implements IEmpleadoDAO {

    private final EmpleadoRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    public EmpleadoDAO(EmpleadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Empleado> findByAuthId(UUID authId) {
        return repository.findByAuthId(authId);
    }

    @Override
    public Empleado save(Empleado empleado) {
        return repository.save(empleado);
    }

    @Override
    public List<Empleado> obtenerTodos() {
        return entityManager.createQuery("select e from Empleado e order by lower(e.nombre), lower(e.apellidos), e.id", Empleado.class).getResultList();
    }

    @Override
    public Optional<Empleado> obtenerPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public boolean existeUsuarioConCorreo(String correo) {
        if (correo == null || correo.isBlank()) return false;
        return entityManager.createQuery("select count(u) from Usuario u where lower(trim(u.email)) = :correo", Long.class)
                .setParameter("correo", correo.trim().toLowerCase(Locale.ROOT)).getSingleResult() > 0;
    }
}
