package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarDestinatarioRequest(
        @NotBlank @Size(max = 150) String nombreDestinatario,
        @NotBlank @Size(max = 20) String telefonoDestinatario,
        @NotBlank @Size(max = 250) String direccionEntrega,
        @NotBlank @Size(max = 100) String ciudadEntrega,
        @Size(max = 250) String referenciaEntrega) {
}
