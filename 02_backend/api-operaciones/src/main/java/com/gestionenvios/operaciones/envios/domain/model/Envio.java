package com.gestionenvios.operaciones.envios.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.gestionenvios.operaciones.envios.domain.exception.EnvioNoDisponibleParaDespachoException;
import com.gestionenvios.operaciones.envios.domain.exception.RetiroEnvioDespachoInvalidoException;
import com.gestionenvios.operaciones.envios.domain.exception.EstadoEnvioInvalidoException;

@Getter
@AllArgsConstructor
public class Envio {

    private UUID id;
    private String codigoSeguimiento;
    private UUID clienteId;
    private String nombreRemitente;
    private String contenido;
    private String nombreDestinatario;
    private String telefonoDestinatario;
    private String direccionEntrega;
    private String referenciaEntrega;
    private String ciudadEntrega;
    private EstadoEnvio estado;
    private UUID registradoPor;
    private OffsetDateTime fechaRegistro;

    public static Envio registrar(
            UUID clienteId,
            String nombreRemitente,
            String contenido,
            String nombreDestinatario,
            String telefonoDestinatario,
            String direccionEntrega,
            String referenciaEntrega,
            String ciudadEntrega,
            UUID registradoPor) {

        return new Envio(
                null,
                null,
                clienteId,
                nombreRemitente,
                contenido,
                nombreDestinatario,
                telefonoDestinatario,
                direccionEntrega,
                referenciaEntrega,
                ciudadEntrega,
                EstadoEnvio.INGRESADO,
                registradoPor,
                OffsetDateTime.now());
    }

    public Envio conDatos(
            String nombreDestinatario,
            String telefonoDestinatario,
            String direccionEntrega,
            String ciudadEntrega,
            String referenciaEntrega) {

        return new Envio(
                this.id,
                this.codigoSeguimiento,
                this.clienteId,
                this.nombreRemitente,
                this.contenido,
                nombreDestinatario,
                telefonoDestinatario,
                direccionEntrega,
                ciudadEntrega,
                referenciaEntrega,
                this.estado,
                this.registradoPor,
                this.fechaRegistro);
    }

    public Envio asignarARepartidor() {
        if (this.estado != EstadoEnvio.INGRESADO) {
            throw new EnvioNoDisponibleParaDespachoException(this.codigoSeguimiento);
        }

        return new Envio(
                this.id,
                this.codigoSeguimiento,
                this.clienteId,
                this.nombreRemitente,
                this.contenido,
                this.nombreDestinatario,
                this.telefonoDestinatario,
                this.direccionEntrega,
                this.ciudadEntrega,
                this.referenciaEntrega,
                EstadoEnvio.ASIGNADO_A_REPARTIDOR,
                this.registradoPor,
                this.fechaRegistro);
    }

    public Envio retirarDelManifiestoDespacho() {
        if (this.estado != EstadoEnvio.ASIGNADO_A_REPARTIDOR) {
            throw new RetiroEnvioDespachoInvalidoException(this.codigoSeguimiento);
        }

        return new Envio(
                this.id,
                this.codigoSeguimiento,
                this.clienteId,
                this.nombreRemitente,
                this.contenido,
                this.nombreDestinatario,
                this.telefonoDestinatario,
                this.direccionEntrega,
                this.ciudadEntrega,
                this.referenciaEntrega,
                EstadoEnvio.INGRESADO,
                this.registradoPor,
                this.fechaRegistro);
    }

    public Envio registrarEntrega() {
        return registrarGestionDespacho(EstadoEnvio.ENTREGADO);
    }

    public Envio registrarNoEntrega() {
        return registrarGestionDespacho(EstadoEnvio.NO_ENTREGADO);
    }

    private Envio registrarGestionDespacho(EstadoEnvio nuevoEstado) {

        if (this.estado != EstadoEnvio.EN_RUTA) {
            throw new EstadoEnvioInvalidoException(
                    "El envío %s debe estar %s para registrarlo como %s."
                            .formatted(codigoSeguimiento,
                                    EstadoEnvio.EN_RUTA.getDescripcion(),
                                    nuevoEstado.getDescripcion()));
        }

        return new Envio(
                this.id,
                this.codigoSeguimiento,
                this.clienteId,
                this.nombreRemitente,
                this.contenido,
                this.nombreDestinatario,
                this.telefonoDestinatario,
                this.direccionEntrega,
                this.ciudadEntrega,
                this.referenciaEntrega,
                nuevoEstado,
                this.registradoPor,
                this.fechaRegistro);
    }
}