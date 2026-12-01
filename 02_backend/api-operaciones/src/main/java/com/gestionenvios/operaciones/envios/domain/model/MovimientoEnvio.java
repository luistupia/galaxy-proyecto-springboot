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

    public static MovimientoEnvio registrarAsignacion(
            UUID envioId,
            UUID manifiestoId,
            UUID registradoPor) {

        return new MovimientoEnvio(
                null,
                envioId,
                manifiestoId,
                EstadoEnvio.ASIGNADO_A_REPARTIDOR,
                registradoPor,
                null,
                "Asignado a repartidor",
                OffsetDateTime.now());
    }

}