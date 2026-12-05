package com.gestionenvios.operaciones.despacho.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.entity.ManifiestoEntity;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection.EnvioManifiestoProjection;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection.ManifiestoListadoProjection;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ManifiestoRepository extends JpaRepository<ManifiestoEntity, UUID> {

    @Query("""
            SELECT DISTINCT
                e.id AS envioId,
                e.codigoSeguimiento AS codigoSeguimiento,
                e.clienteId AS clienteId,
                c.nombreCompleto AS nombreCliente,
                e.nombreRemitente AS nombreRemitente,
                e.nombreDestinatario AS nombreDestinatario,
                e.telefonoDestinatario AS telefonoDestinatario,
                e.direccionEntrega AS direccionEntrega,
                e.ciudadEntrega AS ciudadEntrega,
                e.estado AS estado
            FROM MovimientoEnvioEntity m
            JOIN EnvioEntity e ON e.id = m.envioId
            JOIN ClienteEntity c ON c.id = e.clienteId
            WHERE m.manifiestoId = :manifiestoId
            ORDER BY e.codigoSeguimiento ASC
            """)
    List<EnvioManifiestoProjection> buscarEnviosPorManifiestoId(
            @Param("manifiestoId") UUID manifiestoId);

    @Query("""
            SELECT
                m.id AS id,
                m.repartidorId AS repartidorId,
                e.nombreCompleto AS nombreRepartidor,
                m.zona AS zona,
                m.totalEnvios AS totalEnvios,
                m.estado AS estado,
                m.fechaCreacion AS fechaCreacion,
                m.fechaSalida AS fechaSalida
            FROM ManifiestoEntity m
            JOIN EmpleadoEntity e ON e.id = m.repartidorId
            WHERE m.repartidorId = COALESCE(:repartidorId, m.repartidorId)
              AND (:estado IS NULL OR m.estado = :estado)
              AND (m.fechaCreacion >= :fechaDesde)
              AND (m.fechaCreacion <= :fechaHasta)
            """)
    Page<ManifiestoListadoProjection> buscarManifiestos(
            @Param("repartidorId") UUID repartidorId,
            @Param("estado") EstadoManifiesto estado,
            @Param("fechaDesde") OffsetDateTime fechaDesde,
            @Param("fechaHasta") OffsetDateTime fechaHasta,
            Pageable paginacion);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM ManifiestoEntity m WHERE m.id = :manifiestoId")
    Optional<ManifiestoEntity> buscarParaActualizar(
            @Param("manifiestoId") UUID manifiestoId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            WITH actualizados AS (
                UPDATE envios e
                SET estado = 'EN_RUTA'
                FROM movimientos_envio m
                WHERE m.envio_id = e.id
                  AND m.manifiesto_id = :manifiestoId
                  AND m.estado = 'ASIGNADO_A_REPARTIDOR'
                  AND e.estado = 'ASIGNADO_A_REPARTIDOR'
                RETURNING e.id
            )
            INSERT INTO movimientos_envio (
                envio_id,
                manifiesto_id,
                estado,
                registrado_por,
                fecha_movimiento
            )
            SELECT
                id,
                :manifiestoId,
                'EN_RUTA',
                :repartidorId,
                NOW()
            FROM actualizados
            """, nativeQuery = true)
    int iniciarReparto(
            @Param("manifiestoId") UUID manifiestoId,
            @Param("repartidorId") UUID repartidorId);

    @Query(value = """
            SELECT COUNT(DISTINCT envio_id)
            FROM movimientos_envio
            WHERE manifiesto_id = :manifiestoId
              AND estado IN ('ENTREGADO', 'NO_ENTREGADO')
            """, nativeQuery = true)
    long contarEnviosFinalizados(@Param("manifiestoId") UUID manifiestoId);

    @Query("""
        SELECT
            m.id AS id,
            m.repartidorId AS repartidorId,
            e.nombreCompleto AS nombreRepartidor,
            m.zona AS zona,
            m.totalEnvios AS totalEnvios,
            m.estado AS estado,
            m.fechaCreacion AS fechaCreacion,
            m.fechaSalida AS fechaSalida
        FROM ManifiestoEntity m
        JOIN EmpleadoEntity e ON e.id = m.repartidorId
        WHERE m.repartidorId = :repartidorId
          AND m.estado = :estado
        ORDER BY m.fechaCreacion ASC
    """)
    List<ManifiestoListadoProjection> buscarManifiestosPorRepartidorYEstado(
        @Param("repartidorId") UUID repartidorId,
        @Param("estado") EstadoManifiesto estado);

}