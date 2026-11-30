package com.gestionenvios.operaciones.despacho.infrastructure.rest.dto;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.util.UUID;

public record EnvioManifiestoResponse(
        UUID envioId,
        String codigoSeguimiento,
        UUID clienteId,
        String nombreCliente,
        String nombreRemitente,
        String nombreDestinatario,
        String telefonoDestinatario,
        String direccionEntrega,
        String ciudadEntrega,
        EstadoEnvio estado
) {}