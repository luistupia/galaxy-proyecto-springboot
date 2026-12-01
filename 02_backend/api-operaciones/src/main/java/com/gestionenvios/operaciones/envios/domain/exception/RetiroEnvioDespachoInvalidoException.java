package com.gestionenvios.operaciones.envios.domain.exception;

import java.util.UUID;

public class RetiroEnvioDespachoInvalidoException extends RuntimeException {

    public RetiroEnvioDespachoInvalidoException(String codigoSeguimiento) {
        super(
                "No se puede retirar el envío " + codigoSeguimiento
                        + " porque no está asignado a un repartidor");
    }

    public RetiroEnvioDespachoInvalidoException(
            String codigoSeguimiento,
            UUID manifiestoId) {

        super(
                "El envío " + codigoSeguimiento
                        + " no está asignado al manifiesto " + manifiestoId);
    }
}