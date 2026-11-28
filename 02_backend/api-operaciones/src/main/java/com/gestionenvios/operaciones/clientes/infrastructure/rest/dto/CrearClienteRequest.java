package com.gestionenvios.operaciones.clientes.infrastructure.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar un cliente")
public record CrearClienteRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre admite hasta 150 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El documento es obligatorio")
        @Size(max = 20, message = "El documento admite hasta 20 caracteres")
        String numeroDocumento,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20, message = "El teléfono admite hasta 20 caracteres")
        String telefono,

        @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo admite hasta 150 caracteres")
        String correo
) {}