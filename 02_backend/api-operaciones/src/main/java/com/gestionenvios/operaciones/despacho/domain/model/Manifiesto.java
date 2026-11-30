package com.gestionenvios.operaciones.despacho.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Manifiesto {

    private UUID id;
    private UUID repartidorId;
    private String zona;
    private EstadoManifiesto estado;
    private OffsetDateTime fechaCreacion;
    private OffsetDateTime fechaSalida;

    public static Manifiesto crear(UUID repartidorId, String zona) {
        return new Manifiesto(
                null,
                repartidorId,
                zona,
                EstadoManifiesto.PREPARADO,
                OffsetDateTime.now(),
                null);
    }
}