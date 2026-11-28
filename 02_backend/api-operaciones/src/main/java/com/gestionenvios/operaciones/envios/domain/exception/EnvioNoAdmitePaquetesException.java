package com.gestionenvios.operaciones.envios.domain.exception;

public class EnvioNoAdmitePaquetesException extends RuntimeException {

    public EnvioNoAdmitePaquetesException(String codigoSeguimiento) {
        super("El envío " + codigoSeguimiento + " no admite paquetes porque ya no está en estado INGRESADO");
    }
}