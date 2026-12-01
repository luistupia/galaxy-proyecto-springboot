package com.gestionenvios.operaciones.despacho.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegistrarNoEntregaRequest(
        @NotNull(message = "El repartidor es obligatorio") UUID repartidorId,
        @NotBlank(message = "El motivo de no entrega es obligatorio") @Size(max = 250) String observacion) {
}