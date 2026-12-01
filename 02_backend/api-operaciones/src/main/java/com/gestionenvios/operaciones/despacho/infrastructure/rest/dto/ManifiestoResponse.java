package com.gestionenvios.operaciones.despacho.infrastructure.rest.dto;

import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ManifiestoResponse(
        UUID id,
        UUID repartidorId,
        String zona,
        EstadoManifiesto estado,
        OffsetDateTime fechaCreacion,
        OffsetDateTime fechaSalida,
        int totalEnvios
) {}