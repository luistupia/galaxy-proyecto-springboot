package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record RegistrarEnvioRequest(

        @NotNull(message = "El cliente es obligatorio") 
        UUID clienteId,

        @NotBlank(message = "El nombre del remitente es obligatorio") 
        @Size(max = 150) 
        String nombreRemitente,

        @Size(max = 500) 
        String contenido,

        @NotBlank(message = "El nombre del destinatario es obligatorio") 
        @Size(max = 150) 
        String nombreDestinatario,

        @NotBlank(message = "El teléfono del destinatario es obligatorio")
        @Size(max = 20) 
        String telefonoDestinatario,

        @NotBlank(message = "La dirección de entrega es obligatoria") 
        @Size(max = 250) 
        String direccionEntrega,

        @Size(max = 250) String referenciaEntrega,

        @NotBlank(message = "La ciudad de entrega es obligatoria") 
        @Size(max = 100) 
        String ciudadEntrega,

        @NotNull(message = "El operador es obligatorio") 
        UUID registradoPor,

        @Valid 
        List<@NotNull RegistrarPaqueteRequest> paquetes) {
}