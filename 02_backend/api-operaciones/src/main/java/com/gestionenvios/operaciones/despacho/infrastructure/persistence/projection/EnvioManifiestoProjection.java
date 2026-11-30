package com.gestionenvios.operaciones.despacho.infrastructure.persistence.projection;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.util.UUID;

public interface EnvioManifiestoProjection {

    UUID getEnvioId();
    String getCodigoSeguimiento();
    UUID getClienteId();
    String getNombreCliente();
    String getNombreRemitente();
    String getNombreDestinatario();
    String getTelefonoDestinatario();
    String getDireccionEntrega();
    String getCiudadEntrega();
    EstadoEnvio getEstado();
}