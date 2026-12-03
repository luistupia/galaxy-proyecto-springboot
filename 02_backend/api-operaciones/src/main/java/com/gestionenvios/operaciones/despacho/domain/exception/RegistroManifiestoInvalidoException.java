package com.gestionenvios.operaciones.despacho.domain.exception;

public class RegistroManifiestoInvalidoException extends RuntimeException {

    private RegistroManifiestoInvalidoException(String mensaje) {
        super(mensaje);
    }

    public static RegistroManifiestoInvalidoException repartidorNoValido() {
        return new RegistroManifiestoInvalidoException(
                "El empleado debe estar activo y tener rol REPARTIDOR");
    }

    public static RegistroManifiestoInvalidoException sinEnvios() {
        return new RegistroManifiestoInvalidoException(
                "El manifiesto debe incluir al menos un envío");
    }
}