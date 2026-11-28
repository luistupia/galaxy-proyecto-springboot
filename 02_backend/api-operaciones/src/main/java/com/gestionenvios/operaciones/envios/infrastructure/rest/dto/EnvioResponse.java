package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gestionenvios.operaciones.envios.domain.model.EstadoEnvio;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record EnvioResponse(
        UUID id,
        String codigoSeguimiento,
        UUID clienteId,
        String nombreRemitente,
        String contenido,
        String nombreDestinatario,
        String telefonoDestinatario,
        String direccionEntrega,
        String referenciaEntrega,
        EstadoEnvio estado,
        UUID registradoPor,
        OffsetDateTime fechaRegistro,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<PaqueteResponse> paquetes) {
}