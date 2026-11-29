package com.gestionenvios.operaciones.envios.application.model;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.time.OffsetDateTime;
import java.util.UUID;

public record EnvioListado(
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