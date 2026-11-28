package com.gestionenvios.operaciones.envios.domain.exception;

public class RegistroEnvioInvalidoException extends RuntimeException {

    private RegistroEnvioInvalidoException(String mensaje) {
        super(mensaje);
    }

    public static RegistroEnvioInvalidoException clienteNoDisponible() {
        return new RegistroEnvioInvalidoException(
                "El cliente no existe o está inactivo");
    }

    public static RegistroEnvioInvalidoException operadorNoValido() {
        return new RegistroEnvioInvalidoException(
                "El empleado debe existir, estar activo y tener rol OPERADOR");
    }
}