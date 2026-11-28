package com.gestionenvios.operaciones.envios.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class MovimientoEnvio {

    private UUID id;
    private UUID envioId;
    private UUID manifiestoId;
    private EstadoEnvio estado;
    private UUID registradoPor;
    private String recibidoPor;
    private String observacion;
    private OffsetDateTime fechaMovimiento;

    public static MovimientoEnvio registrarIngreso(
            UUID envioId,
            UUID registradoPor) {

        return new MovimientoEnvio(
                null,
                envioId,
                null,
                EstadoEnvio.INGRESADO,
                registradoPor,
                null,
                null,
                OffsetDateTime.now());
    }
}