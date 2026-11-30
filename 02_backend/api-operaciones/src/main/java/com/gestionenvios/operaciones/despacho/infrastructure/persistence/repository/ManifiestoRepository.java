package com.gestionenvios.operaciones.despacho.infrastructure.persistence.repository;

import com.gestionenvios.operaciones.despacho.infrastructure.persistence.entity.ManifiestoEntity;
import com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection.EnvioManifiestoProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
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
            @Param("manifiestoId") UUID manifiestoId
    );
}