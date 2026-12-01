package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MovimientoEnvioResponse(
        UUID id,
        UUID manifiestoId,
        EstadoEnvio estado,
        UUID registradoPor,
        String recibidoPor,
        String observacion,
        OffsetDateTime fechaMovimiento) {
}