package com.gestionenvios.operaciones.despacho.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CrearManifiestoRequest(

        @NotNull(message = "El repartidor es obligatorio")
        UUID repartidorId,

        @NotBlank(message = "La zona es obligatoria")
        @Size(max = 150)
        String zona,

        @NotNull(message = "El operador es obligatorio")
        UUID registradoPor,

        @NotEmpty(message = "Debe seleccionar al menos un envío")
        List<@NotBlank(message = "El código de seguimiento es obligatorio")
                String> codigosSeguimiento
) {}