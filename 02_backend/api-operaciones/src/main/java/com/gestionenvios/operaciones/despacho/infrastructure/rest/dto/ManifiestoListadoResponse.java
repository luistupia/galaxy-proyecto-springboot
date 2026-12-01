package com.gestionenvios.operaciones.despacho.infrastructure.rest.dto;

import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ManifiestoListadoResponse(
        UUID id,
        UUID repartidorId,
        String nombreRepartidor,
        String zona,
        int totalEnvios,
        EstadoManifiesto estado,
        OffsetDateTime fechaCreacion,
        OffsetDateTime fechaSalida
) {}