package com.gestionenvios.operaciones.envios.domain.exception;

import java.util.UUID;

public class EnvioNoEncontradoException extends RuntimeException {

    private EnvioNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public static EnvioNoEncontradoException porId(UUID envioId) {
        return new EnvioNoEncontradoException(
                "No se encontró un envío con el ID: " + envioId);
    }

    public static EnvioNoEncontradoException porCodigoSeguimiento(
            String codigoSeguimiento) {

        return new EnvioNoEncontradoException(
                "No se encontró un envío con el código de seguimiento: "
                        + codigoSeguimiento);
    }
}