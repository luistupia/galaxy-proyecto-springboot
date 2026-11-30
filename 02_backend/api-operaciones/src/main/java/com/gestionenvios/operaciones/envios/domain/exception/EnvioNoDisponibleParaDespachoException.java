package com.gestionenvios.operaciones.envios.domain.exception;

public class EnvioNoDisponibleParaDespachoException extends RuntimeException {

    public EnvioNoDisponibleParaDespachoException(String codigoSeguimiento) {
        super(
                "El envío " + codigoSeguimiento
                        + " debe estar INGRESADO para asignarlo a un manifiesto");
    }
}