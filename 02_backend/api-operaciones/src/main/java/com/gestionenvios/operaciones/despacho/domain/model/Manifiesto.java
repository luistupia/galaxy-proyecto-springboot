package com.gestionenvios.operaciones.despacho.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.gestionenvios.operaciones.despacho.domain.exception.InicioRepartoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.RetiroManifiestoInvalidoException;
import com.gestionenvios.operaciones.despacho.domain.exception.CierreManifiestoInvalidoException;

@Getter
@AllArgsConstructor
public class Manifiesto {

    private UUID id;
    private UUID repartidorId;
    private String zona;
    private EstadoManifiesto estado;
    private OffsetDateTime fechaCreacion;
    private OffsetDateTime fechaSalida;
    private int totalEnvios;

    public static Manifiesto crear(
            UUID repartidorId,
            String zona,
            int totalEnvios) {

        return new Manifiesto(
                null,
                repartidorId,
                zona,
                EstadoManifiesto.PREPARADO,
                OffsetDateTime.now(),
                null,
                totalEnvios);
    }

    public Manifiesto descontarEnvio() {

        if (this.estado != EstadoManifiesto.PREPARADO || this.totalEnvios <= 0) {
            throw new RetiroManifiestoInvalidoException();
        }

        return new Manifiesto(
                this.id,
                this.repartidorId,
                this.zona,
                this.estado,
                this.fechaCreacion,
                this.fechaSalida,
                this.totalEnvios - 1);
    }

    public Manifiesto iniciarReparto() {

        if (this.estado != EstadoManifiesto.PREPARADO) {
            throw new InicioRepartoInvalidoException(
                    "El manifiesto debe estar PREPARADO para iniciar reparto");
        }

        if (this.totalEnvios <= 0) {
            throw new InicioRepartoInvalidoException(
                    "El manifiesto debe tener al menos un envío");
        }

        return new Manifiesto(
                this.id,
                this.repartidorId,
                this.zona,
                EstadoManifiesto.EN_RUTA,
                this.fechaCreacion,
                OffsetDateTime.now(),
                this.totalEnvios);
    }

    public Manifiesto cerrar() {
        if (this.estado != EstadoManifiesto.EN_RUTA) {
            throw new CierreManifiestoInvalidoException(
                    "El manifiesto debe estar EN_RUTA para cerrarlo");
        }

        return new Manifiesto(
                this.id,
                this.repartidorId,
                this.zona,                
                EstadoManifiesto.CERRADO,
                this.fechaCreacion,
                this.fechaSalida,
                this.totalEnvios);
    }
}