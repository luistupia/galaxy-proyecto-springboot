package com.gestionenvios.operaciones.envios.infrastructure.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegistrarPaqueteRequest(

        @NotBlank(message = "La descripción es obligatoria") @Size(max = 250, message = "La descripción admite hasta 250 caracteres") String descripcion,

        @NotNull(message = "El peso es obligatorio") @DecimalMin(value = "0.01", message = "El peso mínimo es 0.01 kg") @Digits(integer = 8, fraction = 2, message = "El peso admite hasta 8 enteros y 2 decimales") BigDecimal pesoKg) {
}