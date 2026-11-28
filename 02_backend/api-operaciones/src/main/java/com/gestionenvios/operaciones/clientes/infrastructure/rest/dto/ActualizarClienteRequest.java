package com.gestionenvios.operaciones.clientes.infrastructure.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarClienteRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        String nombreCompleto,

        @NotBlank(message = "El documento es obligatorio")
        @Size(max = 20)
        String numeroDocumento,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20)
        String telefono,

        @Email(message = "El correo no es válido")
        @Size(max = 150)
        String correo
) {}