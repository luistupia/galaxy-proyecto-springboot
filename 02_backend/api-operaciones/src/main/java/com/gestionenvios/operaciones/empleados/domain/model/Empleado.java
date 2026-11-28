package com.gestionenvios.operaciones.empleados.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class Empleado {

    private UUID id;
    private String nombreCompleto;
    private RolEmpleado rol;
    private boolean activo;

    public static Empleado registrar(
            String nombreCompleto,
            RolEmpleado rol) {
        return new Empleado(null, nombreCompleto, rol, true);
    }

    public Empleado conDatos(
            String nombreCompleto,
            RolEmpleado rol) {
        return new Empleado(this.id,nombreCompleto,rol,this.activo);
    }

    public Empleado conEstado(boolean activo) {
        return new Empleado(
                this.id,
                this.nombreCompleto,
                this.rol,
                activo
        );
    }
}