package com.gestionenvios.operaciones.envios.domain.model;

public enum EstadoEnvio {
    INGRESADO("Ingresado"),
    ASIGNADO_A_REPARTIDOR("Asignado a repartidor"),
    EN_RUTA("En ruta"),
    ENTREGADO("Entregado"),
    NO_ENTREGADO("No entregado");

    private final String descripcion;

    EstadoEnvio(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
