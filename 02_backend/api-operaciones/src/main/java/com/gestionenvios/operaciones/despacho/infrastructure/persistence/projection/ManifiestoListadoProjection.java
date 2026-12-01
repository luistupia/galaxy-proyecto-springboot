package com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection;

import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ManifiestoListadoProjection {
    UUID getId();
    UUID getRepartidorId();
    String getNombreRepartidor();
    String getZona();
    EstadoManifiesto getEstado();
    OffsetDateTime getFechaCreacion();
    OffsetDateTime getFechaSalida();
    Integer getTotalEnvios();
}