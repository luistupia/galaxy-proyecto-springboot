package com.gestionenvios.operaciones.envios.infrastructure.persistence.projection;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface EnvioListadoProjection {

    UUID getId();

    String getCodigoSeguimiento();

    UUID getClienteId();

    String getNombreCliente();

    String getNombreRemitente();

    String getNombreDestinatario();

    String getDireccionEntrega();

    String getCiudadEntrega();

    EstadoEnvio getEstado();

    OffsetDateTime getFechaRegistro();
}