package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EnvioListadoResponse(
        UUID id,
        String codigoSeguimiento,
        UUID clienteId,
        String nombreCliente,
        String nombreRemitente,
        String nombreDestinatario,
        String direccionEntrega,
        String ciudadEntrega,
        EstadoEnvio estado,
        OffsetDateTime fechaRegistro) {
}