package com.gestionenvios.operaciones.envios.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;
import com.gestionenvios.operaciones.envios.infrastructure.persistence.entity.MovimientoEnvioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MovimientoEnvioRepository
        extends JpaRepository<MovimientoEnvioEntity, UUID> {

    List<MovimientoEnvioEntity> findByManifiestoIdOrderByFechaMovimientoAscIdAsc(
            UUID manifiestoId);

    @Query("""
            SELECT m
            FROM MovimientoEnvioEntity m
            JOIN EnvioEntity e ON e.id = m.envioId
            WHERE e.codigoSeguimiento = :codigoSeguimiento
            ORDER BY m.fechaMovimiento ASC, m.id ASC
            """)
    List<MovimientoEnvioEntity> buscarPorCodigoSeguimiento(
            @Param("codigoSeguimiento") String codigoSeguimiento);

    boolean existsByEnvioIdAndManifiestoIdAndEstado(
            UUID envioId,
            UUID manifiestoId,
            EstadoEnvio estado);

    void deleteByEnvioIdAndManifiestoIdAndEstado(
            UUID envioId,
            UUID manifiestoId,
            EstadoEnvio estado);
}