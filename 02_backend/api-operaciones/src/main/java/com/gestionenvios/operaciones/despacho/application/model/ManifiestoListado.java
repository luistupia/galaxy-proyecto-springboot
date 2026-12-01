package com.gestionenvios.operaciones.despacho.application.model;

import com.gestionenvios.operaciones.despacho.domain.model.EstadoManifiesto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ManifiestoListado(
        UUID id,
        UUID repartidorId,
        String nombreRepartidor,
        String zona,
        int totalEnvios,
        EstadoManifiesto estado,
        OffsetDateTime fechaCreacion,
        OffsetDateTime fechaSalida
) {}