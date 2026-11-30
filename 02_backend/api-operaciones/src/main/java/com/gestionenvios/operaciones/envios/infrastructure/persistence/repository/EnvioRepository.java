package com.gestionenvios.operaciones.envios.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.EnvioEntity;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.projection.EnvioListadoProjection;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface EnvioRepository extends JpaRepository<EnvioEntity, UUID> {

    Optional<EnvioEntity> findByCodigoSeguimiento(String codigoSeguimiento);

    @Query("""
            SELECT
                e.id AS id,
                e.codigoSeguimiento AS codigoSeguimiento,
                e.clienteId AS clienteId,
                c.nombreCompleto AS nombreCliente,
                e.nombreRemitente AS nombreRemitente,
                e.nombreDestinatario AS nombreDestinatario,
                e.direccionEntrega AS direccionEntrega,
                e.ciudadEntrega AS ciudadEntrega,
                e.estado AS estado,
                e.fechaRegistro AS fechaRegistro
            FROM EnvioEntity e
            JOIN ClienteEntity c ON c.id = e.clienteId
            WHERE (
                :filtro IS NULL
                OR :filtro = ''
                OR LOWER(e.codigoSeguimiento)  LIKE LOWER(CONCAT('%', :filtro, '%'))
                OR LOWER(e.nombreDestinatario) LIKE LOWER(CONCAT('%', :filtro, '%'))
                OR LOWER(c.nombreCompleto)     LIKE LOWER(CONCAT('%', :filtro, '%'))
            )
            AND (:estado IS NULL OR e.estado = :estado)
            AND (:ciudadEntrega IS NULL OR LOWER(e.ciudadEntrega) = LOWER(:ciudadEntrega))
            AND (CAST(:fechaDesde AS OffsetDateTime) IS NULL OR e.fechaRegistro >= :fechaDesde)
            AND (CAST(:fechaHasta AS OffsetDateTime) IS NULL OR e.fechaRegistro <  :fechaHasta)
            """)
    Page<EnvioListadoProjection> buscarEnvios(
            @Param("filtro") String filtro,
            @Param("estado") EstadoEnvio estado,
            @Param("ciudadEntrega") String ciudadEntrega,
            @Param("fechaDesde") OffsetDateTime fechaDesde,
            @Param("fechaHasta") OffsetDateTime fechaHasta,
            Pageable paginacion
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e FROM EnvioEntity e
            WHERE e.codigoSeguimiento = :codigoSeguimiento
            """)
    Optional<EnvioEntity> buscarPorCodigoParaActualizar(
            @Param("codigoSeguimiento") String codigoSeguimiento
    );
}