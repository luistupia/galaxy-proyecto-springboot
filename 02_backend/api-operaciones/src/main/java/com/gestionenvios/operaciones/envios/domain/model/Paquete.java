package com.gestionenvios.operaciones.envios.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Paquete {

    private UUID id;
    private UUID envioId;
    private String descripcion;
    private BigDecimal pesoKg;

    public static Paquete registrar(
            UUID envioId,
            String descripcion,
            BigDecimal pesoKg) {

        return new Paquete(
                null,
                envioId,
                descripcion,
                pesoKg);
    }
}