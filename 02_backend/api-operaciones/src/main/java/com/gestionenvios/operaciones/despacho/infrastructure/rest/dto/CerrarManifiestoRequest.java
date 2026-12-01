package com.gestionenvios.operaciones.despacho.infrastructure.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CerrarManifiestoRequest(

        @NotNull(message = "El repartidor es obligatorio") UUID repartidorId) {
}