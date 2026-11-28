package com.gestionenvios.operaciones.empleados.infrastructure.rest.dto;

import com.gestionenvios.operaciones.empleados.domain.model.RolEmpleado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarEmpleadoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre admite hasta 150 caracteres")
        String nombreCompleto,

        @NotNull(message = "El rol es obligatorio")
        RolEmpleado rol
) {}