package com.gestionenvios.operaciones.clientes.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.clientes.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository
        extends JpaRepository<ClienteEntity, UUID> {

    Optional<ClienteEntity> findByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumento(String numeroDocumento);

    @Query("""
        SELECT c
        FROM ClienteEntity c
        WHERE LOWER(c.nombreCompleto)
                  LIKE LOWER(CONCAT('%', :filtro, '%'))
           OR c.numeroDocumento LIKE CONCAT('%', :filtro, '%')
        """)
    Page<ClienteEntity> buscarClientes(
            @Param("filtro") String filtro,
            Pageable paginacion
    );
}